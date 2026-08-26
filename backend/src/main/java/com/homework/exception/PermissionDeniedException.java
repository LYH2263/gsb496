package com.homework.exception;

public class PermissionDeniedException extends BusinessException {
    public PermissionDeniedException(String message) {
        super("PERMISSION_DENIED", message);
    }
}
