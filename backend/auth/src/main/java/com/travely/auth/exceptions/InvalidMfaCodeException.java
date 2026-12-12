package com.travely.auth.exceptions;

public class InvalidMfaCodeException extends RuntimeException {
    public InvalidMfaCodeException() {
        super("Invalid verification code");
    }
}
