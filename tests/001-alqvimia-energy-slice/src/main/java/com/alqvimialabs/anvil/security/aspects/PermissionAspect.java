package com.alqvimialabs.anvil.security.aspects;

import com.alqvimialabs.anvil.security.annotations.RequiresPermission;
import com.alqvimialabs.anvil.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticatedPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/**
 * Enforces @RequiresPermission annotations on controller / service methods.
 * Runs BEFORE the target method; throws AccessDeniedException when the
 * authenticated principal lacks the required role OR resource:action permission.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class PermissionAspect {

    private final JwtUtils jwtUtils;

    @Before("@annotation(requiresPermission)")
    public void checkPermission(RequiresPermission requiresPermission) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("No authentication present");
        }

        List<String> roles = extractRoles(authentication);
        List<String> permissions = extractPermissions(authentication);

        // Role-bypass first
        if (requiresPermission.anyRole().length > 0) {
            for (String role : requiresPermission.anyRole()) {
                if (roles.contains(role)) {
                    return;
                }
            }
        }

        String required = requiresPermission.resource().getValue()
                + ":" + requiresPermission.action().getValue();

        if (permissions.contains(required)) {
            return;
        }
        if (permissions.contains("*:*")
                || permissions.contains("*:" + requiresPermission.action().getValue())
                || permissions.contains(requiresPermission.resource().getValue() + ":*")) {
            return;
        }

        log.warn("AccessDenied required={} actual_permissions={} actual_roles={}",
                required, permissions, roles);
        throw new AccessDeniedException("Missing required permission: " + required);
    }

    private List<String> extractPermissions(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();
            return jwtUtils.extractPermissions(jwt.getTokenValue());
        }
        if (authentication.getPrincipal() instanceof OAuth2AuthenticatedPrincipal oauthPrincipal) {
            Object claim = oauthPrincipal.getAttribute("permissions");
            if (claim instanceof Collection<?> col) {
                return col.stream().map(Object::toString).toList();
            }
        }
        Object creds = authentication.getCredentials();
        if (creds instanceof OAuth2AccessToken token) {
            return jwtUtils.extractPermissions(token.getTokenValue());
        }
        if (creds instanceof String tokenString) {
            return jwtUtils.extractPermissions(tokenString);
        }
        return List.of();
    }

    private List<String> extractRoles(Authentication authentication) {
        if (authentication instanceof JwtAuthenticationToken jwtAuth) {
            List<String> roles = jwtUtils.extractRoles(jwtAuth.getToken().getTokenValue());
            if (!roles.isEmpty()) {
                return roles;
            }
        }
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(a -> a.startsWith("ROLE_") ? a.substring(5) : a)
                .toList();
    }
}
