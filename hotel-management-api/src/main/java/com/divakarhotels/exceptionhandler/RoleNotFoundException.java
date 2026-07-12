package com.divakarhotels.exceptionhandler;

/**
 * Raised when a requested role cannot be found.
 */
public class RoleNotFoundException extends RuntimeException {

    public RoleNotFoundException(Long roleId) {
        super("Role not found with id: " + roleId);
    }
}
