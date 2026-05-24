package com.alqvimialabs.anvil.services.impl;

import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.models.enums.ResourceScope;
import com.alqvimialabs.anvil.services.ResourceAccessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Builds the per-request UserAccessContext from the OIDC principal.
 * Maps Auth0 roles → ResourceScope and stubs out accessible-org / realm
 * sets — real implementations will replace these with DB lookups once
 * User / Org / Realm entities exist.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ResourceAccessServiceImpl implements ResourceAccessService {

    @Value("${auth0.roles-claim:https://your-namespace/roles}")
    private String rolesClaim;

    @Value("${auth0.permissions-claim:permissions}")
    private String permissionsClaim;

    @Override
    public UserAccessContext getUserAccessContext(OidcUser principal) {
        if (principal == null) {
            return null;
        }
        List<String> roles = stringList(principal.getClaim(rolesClaim));
        List<String> permissions = stringList(principal.getClaim(permissionsClaim));

        boolean isAdmin = roles.contains("admin");
        boolean isSuper = roles.contains("super");
        boolean isOrgAdmin = roles.contains("org-admin");
        boolean isRealmAdmin = roles.contains("realm-admin");
        boolean isUser = roles.contains("user");

        ResourceScope scope;
        if (isAdmin || isSuper) {
            scope = ResourceScope.SYSTEM_WIDE;
        } else if (isOrgAdmin) {
            scope = ResourceScope.ORG_LEVEL;
        } else if (isRealmAdmin) {
            scope = ResourceScope.REALM_LEVEL;
        } else if (isUser) {
            scope = ResourceScope.USER_LEVEL;
        } else {
            scope = ResourceScope.NO_ACCESS;
        }

        return UserAccessContext.builder()
                .user(null)
                .tokenValue(principal.getIdToken() != null ? principal.getIdToken().getTokenValue() : null)
                .roles(roles)
                .permissions(permissions)
                .resourceScope(scope)
                .accessibleOrgIds(Collections.emptySet())
                .accessibleRealmIds(Collections.emptySet())
                .isAdmin(isAdmin)
                .isSuper(isSuper)
                .isOrgAdmin(isOrgAdmin)
                .isRealmAdmin(isRealmAdmin)
                .isUser(isUser)
                .build();
    }

    @Override
    public boolean canAccessOrg(UserAccessContext context, UUID orgId) {
        return context != null && context.canAccessOrg(orgId);
    }

    @Override
    public boolean canAccessRealm(UserAccessContext context, UUID realmId) {
        return context != null && context.canAccessRealm(realmId);
    }

    @SuppressWarnings("unchecked")
    private List<String> stringList(Object claim) {
        if (claim instanceof Collection<?> col) {
            return col.stream().map(Object::toString).toList();
        }
        return Collections.emptyList();
    }
}
