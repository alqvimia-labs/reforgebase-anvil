package com.alqvimialabs.anvil.models.dto;

import com.alqvimialabs.anvil.models.enums.ResourceScope;
import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class UserAccessContext {
    private Object user;
    private String tokenValue;
    private List<String> roles;
    private List<String> permissions;
    private ResourceScope resourceScope;
    private Set<UUID> accessibleOrgIds;
    private Set<UUID> accessibleRealmIds;

    // Role flags
    private boolean isAdmin;
    private boolean isSuper;
    private boolean isOrgAdmin;
    private boolean isRealmAdmin;
    private boolean isUser;

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean hasPermission(String p) {
        return permissions != null && permissions.contains(p);
    }

    public boolean hasResourcePermission(String resource, String action) {
        return hasPermission(resource + ":" + action);
    }

    public boolean hasSystemWideAccess() {
        return isAdmin || isSuper;
    }

    public boolean canAccessOrg(UUID orgId) {
        return hasSystemWideAccess() || (accessibleOrgIds != null && accessibleOrgIds.contains(orgId));
    }

    public boolean canAccessRealm(UUID realmId) {
        return hasSystemWideAccess() || (accessibleRealmIds != null && accessibleRealmIds.contains(realmId));
    }
}
