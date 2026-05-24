package com.alqvimialabs.anvil.security.authorization;

import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Structured logging for authorization decisions. Keeps audit trail of
 * grants / denies / policy evaluations without flooding INFO logs.
 */
@Component
@Slf4j
public class AuthorizationLogger {

    public void logAccessGranted(UserAccessContext context, String entityType, UUID entityId, PermissionAction action) {
        log.debug("ACCESS GRANTED entity={} id={} action={} scope={}",
                entityType, entityId, action, scopeOf(context));
    }

    public void logAccessDenied(UserAccessContext context, String entityType, UUID entityId, PermissionAction action, String reason) {
        log.warn("ACCESS DENIED entity={} id={} action={} scope={} reason={}",
                entityType, entityId, action, scopeOf(context), reason);
    }

    public void logUnauthorizedAccess(String username, String entityType, UUID entityId, String reason) {
        log.error("UNAUTHORIZED user={} entity={} id={} reason={}",
                username, entityType, entityId, reason);
    }

    public void logSystemWideAccess(UserAccessContext context, String entityType) {
        log.debug("SYSTEM_WIDE entity={} scope={}", entityType, scopeOf(context));
    }

    public void logPolicyBasedAccess(UserAccessContext context, String entityType) {
        log.debug("POLICY_BASED entity={} scope={}", entityType, scopeOf(context));
    }

    public void logDefaultScopeAccess(UserAccessContext context, String entityType, Object scope) {
        log.debug("DEFAULT_SCOPE entity={} resolved_scope={}", entityType, scope);
    }

    public void logNoAccess(UserAccessContext context, String entityType) {
        log.warn("NO_ACCESS entity={} scope={}", entityType, scopeOf(context));
    }

    public void logDefaultDeny(UserAccessContext context, String entityType) {
        log.warn("DEFAULT_DENY entity={} scope={}", entityType, scopeOf(context));
    }

    public void logPolicyEvaluation(UserAccessContext context, String entityType, UUID entityId, PermissionAction action, boolean result) {
        if (result) {
            log.debug("POLICY_EVAL entity={} id={} action={} result=GRANT", entityType, entityId, action);
        } else {
            log.warn("POLICY_EVAL entity={} id={} action={} result=DENY", entityType, entityId, action);
        }
    }

    public void logHierarchyAccess(UserAccessContext context, String entityType, String hierarchy) {
        log.debug("HIERARCHY entity={} via={}", entityType, hierarchy);
    }

    public void logOwnershipAccess(UserAccessContext context, String entityType, UUID entityId) {
        log.debug("OWNERSHIP entity={} id={}", entityType, entityId);
    }

    public void logAdminAccess(UserAccessContext context, String entityType, UUID entityId, String adminType) {
        log.debug("ADMIN_ACCESS entity={} id={} type={}", entityType, entityId, adminType);
    }

    public void logPerformanceMetric(String operation, long durationMs) {
        log.debug("PERF op={} duration_ms={}", operation, durationMs);
    }

    private Object scopeOf(UserAccessContext context) {
        return context == null ? "null" : context.getResourceScope();
    }
}
