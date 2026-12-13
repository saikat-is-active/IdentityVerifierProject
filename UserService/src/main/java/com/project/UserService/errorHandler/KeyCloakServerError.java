package com.project.UserService.errorHandler;

public class KeyCloakServerError extends RuntimeException {
    public KeyCloakServerError(String message) {
        super(message);
    }
}
