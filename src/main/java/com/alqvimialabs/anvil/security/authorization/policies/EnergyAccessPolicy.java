package com.alqvimialabs.anvil.security.authorization.policies;

import com.alqvimialabs.anvil.models.Energy;
import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.models.enums.ResourceScope;
import com.alqvimialabs.anvil.security.authorization.EntityAccessPolicy;
import com.alqvimialabs.anvil.security.authorization.SpecificationBuilder;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Energy is reference data in this first slice — readable by anyone with
 * any non-NO_ACCESS scope, mutable only by admins or callers with explicit
 * energy:* permissions (already enforced by PolicyEvaluator's basic-permission
 * check; this policy refines the per-row visibility).
 */
@Component
public class EnergyAccessPolicy implements EntityAccessPolicy<Energy> {

    @Override
    public Specification<Energy> createAccessSpecification(UserAccessContext context) {
        if (context == null || context.getResourceScope() == null
                || context.getResourceScope() == ResourceScope.NO_ACCESS) {
            return SpecificationBuilder.none();
        }
        // Reference data: any non-NO_ACCESS scope sees every row.
        return SpecificationBuilder.all();
    }

    @Override
    public boolean evaluate(UserAccessContext context, Energy entity, PermissionAction action) {
        if (context == null) {
            return false;
        }
        if (context.hasSystemWideAccess()) {
            return action != PermissionAction.DELETE || context.isSuper();
        }
        // Non-admins: read allowed when in scope, mutations denied.
        if (action == PermissionAction.READ) {
            return context.getResourceScope() != null
                    && context.getResourceScope() != ResourceScope.NO_ACCESS;
        }
        return false;
    }

    @Override
    public boolean evaluateById(UserAccessContext context, UUID entityId, PermissionAction action) {
        if (context == null) {
            return false;
        }
        if (context.hasSystemWideAccess()) {
            return action != PermissionAction.DELETE || context.isSuper();
        }
        if (action == PermissionAction.READ) {
            return context.getResourceScope() != null
                    && context.getResourceScope() != ResourceScope.NO_ACCESS;
        }
        return false;
    }

    @Override
    public Class<Energy> getEntityType() {
        return Energy.class;
    }

    @Override
    public String getEntityTypeName() {
        return "Energy";
    }
}
