package com.alqvimialabs.anvil.security.authorization;

import com.alqvimialabs.anvil.models.BaseEntity;
import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.models.enums.ResourceScope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Builds a JPA Specification that filters a query down to the rows the
 * caller is allowed to see. Delegates to per-entity EntityAccessPolicy
 * beans when one is registered; otherwise falls back to the user's
 * resource-scope default.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthorizationSpecificationFactory implements SmartInitializingSingleton {

    private final ApplicationContext applicationContext;
    private final AuthorizationLogger authorizationLogger;

    @SuppressWarnings("rawtypes")
    private final Map<Class<?>, EntityAccessPolicy> policies = new HashMap<>();

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void afterSingletonsInstantiated() {
        Map<String, EntityAccessPolicy> beans = applicationContext.getBeansOfType(EntityAccessPolicy.class);
        for (EntityAccessPolicy policy : beans.values()) {
            policies.put(policy.getEntityType(), policy);
            log.info("Registered EntityAccessPolicy for {}", policy.getEntityTypeName());
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends BaseEntity> Specification<T> createSpecification(Class<T> entityClass, UserAccessContext context) {
        if (context == null) {
            authorizationLogger.logNoAccess(null, entityClass.getSimpleName());
            return SpecificationBuilder.none();
        }

        if (context.hasSystemWideAccess()) {
            authorizationLogger.logSystemWideAccess(context, entityClass.getSimpleName());
            return SpecificationBuilder.excludeDisabled();
        }

        EntityAccessPolicy policy = policies.get(entityClass);
        if (policy != null) {
            authorizationLogger.logPolicyBasedAccess(context, entityClass.getSimpleName());
            Specification<T> policySpec = policy.createAccessSpecification(context);
            return SpecificationBuilder.<T>and(SpecificationBuilder.excludeDisabled(), policySpec);
        }

        ResourceScope scope = context.getResourceScope();
        authorizationLogger.logDefaultScopeAccess(context, entityClass.getSimpleName(), scope);

        if (scope == null || scope == ResourceScope.NO_ACCESS) {
            return SpecificationBuilder.none();
        }

        Specification<T> scoped = switch (scope) {
            case SYSTEM_WIDE -> SpecificationBuilder.all();
            case ORG_LEVEL -> SpecificationBuilder.inOrganizations(context.getAccessibleOrgIds());
            case REALM_LEVEL -> SpecificationBuilder.inRealms(context.getAccessibleRealmIds());
            case USER_LEVEL -> {
                Object user = context.getUser();
                if (user == null) {
                    yield SpecificationBuilder.none();
                }
                yield SpecificationBuilder.ownedByUser(extractUserId(user));
            }
            case NO_ACCESS -> SpecificationBuilder.none();
        };

        return SpecificationBuilder.<T>and(SpecificationBuilder.excludeDisabled(), scoped);
    }

    private java.util.UUID extractUserId(Object user) {
        if (user instanceof BaseEntity be) {
            return be.getId();
        }
        return null;
    }
}
