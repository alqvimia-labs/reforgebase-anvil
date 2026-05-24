package com.alqvimialabs.anvil.security.authorization;

import com.alqvimialabs.anvil.models.BaseEntity;
import com.alqvimialabs.anvil.models.dto.UserAccessContext;
import com.alqvimialabs.anvil.security.enums.PermissionAction;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public interface EntityAccessPolicy<T extends BaseEntity> {

    Specification<T> createAccessSpecification(UserAccessContext context);

    boolean evaluate(UserAccessContext context, T entity, PermissionAction action);

    boolean evaluateById(UserAccessContext context, UUID entityId, PermissionAction action);

    Class<T> getEntityType();

    String getEntityTypeName();

    default boolean requiresEntityLoad(PermissionAction action) {
        return action != PermissionAction.CREATE;
    }
}
