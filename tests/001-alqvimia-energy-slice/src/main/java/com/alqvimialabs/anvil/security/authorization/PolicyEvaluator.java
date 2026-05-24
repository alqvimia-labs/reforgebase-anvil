package com.alqvimialabs.anvil.security.authorization;

import com.alqvimialabs.anvil.models.BaseEntity;
import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import com.alqvimialabs.anvil.security.enums.PermissionResource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Final access-decision point for already-loaded (or about-to-be-loaded)
 * entities. Centralises the "system-wide vs policy vs default" branching
 * so services only need a one-line evaluator.evaluate(...) call.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PolicyEvaluator implements SmartInitializingSingleton {

    private final ApplicationContext applicationContext;
    private final AuthorizationLogger authorizationLogger;

    @SuppressWarnings("rawtypes")
    private final Map<Class<?>, EntityAccessPolicy> policies = new HashMap<>();
    private final Map<String, PermissionResource> resourceMapping = new HashMap<>();

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void afterSingletonsInstantiated() {
        Map<String, EntityAccessPolicy> beans = applicationContext.getBeansOfType(EntityAccessPolicy.class);
        for (EntityAccessPolicy policy : beans.values()) {
            policies.put(policy.getEntityType(), policy);
        }
        for (PermissionResource resource : PermissionResource.values()) {
            resourceMapping.put(resource.name(), resource);
            resourceMapping.put(resource.getValue(), resource);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends BaseEntity> boolean evaluate(UserAccessContext context, T entity, PermissionAction action, Class<T> entityClass) {
        if (context == null) {
            throw new AccessDeniedException("No authentication context");
        }

        UUID entityId = entity != null ? entity.getId() : null;
        String entityName = entityClass.getSimpleName();

        if (!hasBasicPermission(context, entityName, action)) {
            authorizationLogger.logAccessDenied(context, entityName, entityId, action, "no basic permission");
            return false;
        }

        if (context.hasSystemWideAccess()) {
            if (action == PermissionAction.DELETE && context.isAdmin() && !context.isSuper()) {
                authorizationLogger.logAccessDenied(context, entityName, entityId, action, "admin cannot delete");
                return false;
            }
            authorizationLogger.logSystemWideAccess(context, entityName);
            return true;
        }

        EntityAccessPolicy policy = policies.get(entityClass);
        if (policy != null) {
            boolean result = policy.evaluate(context, entity, action);
            authorizationLogger.logPolicyEvaluation(context, entityName, entityId, action, result);
            return result;
        }

        return evaluateDefaultPolicy(context, entityName, action);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public <T extends BaseEntity> boolean evaluateById(UserAccessContext context, UUID entityId, PermissionAction action, Class<T> entityClass) {
        if (context == null) {
            throw new AccessDeniedException("No authentication context");
        }
        String entityName = entityClass.getSimpleName();

        if (!hasBasicPermission(context, entityName, action)) {
            authorizationLogger.logAccessDenied(context, entityName, entityId, action, "no basic permission");
            return false;
        }

        if (context.hasSystemWideAccess()) {
            authorizationLogger.logSystemWideAccess(context, entityName);
            return true;
        }

        EntityAccessPolicy policy = policies.get(entityClass);
        if (policy != null) {
            boolean result = policy.evaluateById(context, entityId, action);
            authorizationLogger.logPolicyEvaluation(context, entityName, entityId, action, result);
            return result;
        }

        return evaluateDefaultPolicy(context, entityName, action);
    }

    private boolean hasBasicPermission(UserAccessContext context, String entityName, PermissionAction action) {
        PermissionResource resource = resourceMapping.get(entityName);
        if (resource != null) {
            if (context.hasResourcePermission(resource.getValue(), action.getValue())) {
                return true;
            }
        }
        // Wildcard
        if (context.hasPermission("*:*") || context.hasPermission("*:" + action.getValue())) {
            return true;
        }
        // Role-based implicit permission: any system-wide role is enough for read/update.
        if (context.hasSystemWideAccess()) {
            return true;
        }
        return false;
    }

    private boolean evaluateDefaultPolicy(UserAccessContext context, String entityName, PermissionAction action) {
        if (context.getResourceScope() == null) {
            authorizationLogger.logDefaultDeny(context, entityName);
            return false;
        }
        switch (context.getResourceScope()) {
            case SYSTEM_WIDE:
                return true;
            case ORG_LEVEL:
            case REALM_LEVEL:
            case USER_LEVEL:
                return action != PermissionAction.DELETE;
            case NO_ACCESS:
            default:
                authorizationLogger.logDefaultDeny(context, entityName);
                return false;
        }
    }
}
