package com.alqvimialabs.anvil.utils;

import java.lang.reflect.Field;

/**
 * Reflection-based utility for updating entity fields from DTOs.
 * Copies all non-null fields from source to target where field names match.
 * Used in service update methods: EntityUpdater.updateFields(dto, entity);
 */
public class EntityUpdater {

    /**
     * Updates target fields from source where source field is non-null.
     * Skips fields that don't exist in target or have incompatible types.
     *
     * @param source the DTO with update values
     * @param target the entity to update
     */
    public static void updateFields(Object source, Object target) {
        Class<?> sourceClass = source.getClass();
        for (Field sourceField : sourceClass.getDeclaredFields()) {
            sourceField.setAccessible(true);
            try {
                Object value = sourceField.get(source);
                if (value != null) {
                    Field targetField = target.getClass()
                            .getDeclaredField(sourceField.getName());
                    targetField.setAccessible(true);
                    if (targetField.getType().isAssignableFrom(sourceField.getType())) {
                        targetField.set(target, value);
                    }
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                // Skip fields that don't exist in target
            }
        }
    }
}
