package com.medisync.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Restricts a controller handler method to users holding one of the specified roles.
 * Mirrors {@code authorizeRoles(...roles)} in {@code backend/middleware/roleMiddleware.js}.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRoles {
    String[] value();
}
