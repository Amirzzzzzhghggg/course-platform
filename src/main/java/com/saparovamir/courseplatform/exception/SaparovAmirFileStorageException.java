package com.saparovamir.courseplatform.exception;

public class SaparovAmirFileStorageException extends RuntimeException {
    public SaparovAmirFileStorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public SaparovAmirFileStorageException(String message) {
        super(message);
    }
}

