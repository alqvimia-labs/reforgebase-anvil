package com.alqvimialabs.anvil.security.authorization;

import com.alqvimialabs.anvil.models.enums.State;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Path;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Static factory of common JPA Specifications used by authorization filtering.
 * Each org/realm helper tries multiple relationship-path conventions and
 * silently falls back when the path doesn't exist on the entity — this lets
 * the same builder serve heterogeneous entities without per-entity branching.
 */
public final class SpecificationBuilder {

    private SpecificationBuilder() {}

    public static <T> Specification<T> excludeDisabled() {
        return (root, query, cb) -> cb.notEqual(root.get("state"), State.DISABLED);
    }

    public static <T> Specification<T> onlyActive() {
        return (root, query, cb) -> cb.equal(root.get("state"), State.ACTIVE);
    }

    public static <T> Specification<T> fieldEquals(String fieldName, Object value) {
        return (root, query, cb) -> cb.equal(root.get(fieldName), value);
    }

    public static <T> Specification<T> fieldIn(String fieldName, Collection<?> values) {
        return (root, query, cb) -> {
            if (values == null || values.isEmpty()) {
                return cb.disjunction();
            }
            return root.get(fieldName).in(values);
        };
    }

    public static <T> Specification<T> ownedByUser(UUID userId) {
        return (root, query, cb) -> {
            if (userId == null) {
                return cb.disjunction();
            }
            // Try the common ownership field paths in order.
            for (String path : List.of("ownerId", "userId", "createdBy")) {
                try {
                    return cb.equal(root.get(path), userId);
                } catch (IllegalArgumentException ignored) {
                    // try next
                }
            }
            try {
                Join<Object, Object> ownerJoin = root.join("owner");
                return cb.equal(ownerJoin.get("id"), userId);
            } catch (IllegalArgumentException ignored) {
                // no owner association
            }
            return cb.disjunction();
        };
    }

    public static <T> Specification<T> inOrganizations(Collection<UUID> orgIds) {
        return (root, query, cb) -> {
            if (orgIds == null || orgIds.isEmpty()) {
                return cb.disjunction();
            }
            // Direct foreign-key paths first.
            for (String path : List.of("orgId", "organizationId")) {
                try {
                    return root.get(path).in(orgIds);
                } catch (IllegalArgumentException ignored) {
                    // try next
                }
            }
            // Then association-based paths.
            for (String assoc : List.of("org", "organization")) {
                try {
                    Join<Object, Object> orgJoin = root.join(assoc);
                    return orgJoin.get("id").in(orgIds);
                } catch (IllegalArgumentException ignored) {
                    // try next
                }
            }
            // Nested via realm.org
            try {
                Join<Object, Object> realmJoin = root.join("realm");
                Join<Object, Object> orgJoin = realmJoin.join("org");
                return orgJoin.get("id").in(orgIds);
            } catch (IllegalArgumentException ignored) {
                // none
            }
            // Nested via project.org
            try {
                Join<Object, Object> projectJoin = root.join("project");
                Join<Object, Object> orgJoin = projectJoin.join("org");
                return orgJoin.get("id").in(orgIds);
            } catch (IllegalArgumentException ignored) {
                // none
            }
            return cb.disjunction();
        };
    }

    public static <T> Specification<T> inRealms(Collection<UUID> realmIds) {
        return (root, query, cb) -> {
            if (realmIds == null || realmIds.isEmpty()) {
                return cb.disjunction();
            }
            for (String path : List.of("realmId")) {
                try {
                    return root.get(path).in(realmIds);
                } catch (IllegalArgumentException ignored) {
                    // try next
                }
            }
            try {
                Join<Object, Object> realmJoin = root.join("realm");
                return realmJoin.get("id").in(realmIds);
            } catch (IllegalArgumentException ignored) {
                // none
            }
            try {
                Join<Object, Object> projectJoin = root.join("project");
                Join<Object, Object> realmJoin = projectJoin.join("realm");
                return realmJoin.get("id").in(realmIds);
            } catch (IllegalArgumentException ignored) {
                // none
            }
            return cb.disjunction();
        };
    }

    public static <T> Specification<T> userIsAdmin(UUID userId, String adminField) {
        return (root, query, cb) -> {
            if (userId == null || adminField == null) {
                return cb.disjunction();
            }
            try {
                Path<Object> field = root.get(adminField);
                return cb.equal(field, userId);
            } catch (IllegalArgumentException ignored) {
                try {
                    Join<Object, Object> join = root.join(adminField);
                    return cb.equal(join.get("id"), userId);
                } catch (IllegalArgumentException ignored2) {
                    return cb.disjunction();
                }
            }
        };
    }

    public static <T> Specification<T> all() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static <T> Specification<T> none() {
        return (root, query, cb) -> cb.disjunction();
    }

    @SafeVarargs
    public static <T> Specification<T> and(Specification<T>... specs) {
        Specification<T> result = all();
        for (Specification<T> s : specs) {
            if (s != null) {
                result = result.and(s);
            }
        }
        return result;
    }

    @SafeVarargs
    public static <T> Specification<T> or(Specification<T>... specs) {
        Specification<T> result = none();
        for (Specification<T> s : specs) {
            if (s != null) {
                result = result.or(s);
            }
        }
        return result;
    }
}
