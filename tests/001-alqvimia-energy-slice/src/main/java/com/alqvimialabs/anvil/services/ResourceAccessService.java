package com.alqvimialabs.anvil.services;

import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import java.util.UUID;

public interface ResourceAccessService {

    UserAccessContext getUserAccessContext(OidcUser principal);

    boolean canAccessOrg(UserAccessContext context, UUID orgId);

    boolean canAccessRealm(UserAccessContext context, UUID realmId);
}
