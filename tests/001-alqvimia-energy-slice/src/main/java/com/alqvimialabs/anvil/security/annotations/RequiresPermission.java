package com.alqvimialabs.anvil.security.annotations;

import com.alqvimialabs.anvil.security.enums.PermissionAction;
import com.alqvimialabs.anvil.security.enums.PermissionResource;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {
    PermissionResource resource();
    PermissionAction action();
    String[] anyRole() default {};
}
