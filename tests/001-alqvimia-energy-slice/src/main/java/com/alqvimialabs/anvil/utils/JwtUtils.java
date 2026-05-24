package com.alqvimialabs.anvil.utils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * JWT decoding utilities. Decodes (does NOT verify — Spring Security
 * resource-server handles verification upstream) Auth0 access tokens to
 * extract custom claims used for authorization.
 */
@Component
@Slf4j
public class JwtUtils {

    @Value("${auth0.roles-claim:https://your-namespace/roles}")
    private String rolesClaim;

    public List<String> extractPermissions(String token) {
        if (token == null || token.isBlank()) {
            return Collections.emptyList();
        }
        try {
            DecodedJWT decoded = JWT.decode(token);
            Claim claim = decoded.getClaim("permissions");
            if (claim == null || claim.isNull()) {
                return Collections.emptyList();
            }
            List<String> permissions = claim.asList(String.class);
            return permissions != null ? permissions : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to extract permissions from JWT: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<String> extractRoles(String token) {
        if (token == null || token.isBlank()) {
            return Collections.emptyList();
        }
        try {
            DecodedJWT decoded = JWT.decode(token);
            Claim claim = decoded.getClaim(rolesClaim);
            if (claim == null || claim.isNull()) {
                return Collections.emptyList();
            }
            List<String> roles = claim.asList(String.class);
            return roles != null ? roles : Collections.emptyList();
        } catch (Exception e) {
            log.warn("Failed to extract roles from JWT: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
