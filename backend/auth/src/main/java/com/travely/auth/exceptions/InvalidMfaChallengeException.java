package com.travely.auth.exceptions;

public class InvalidMfaChallengeException extends RuntimeException {
    public InvalidMfaChallengeException() {
        super("Verification session expired, please log in again");
    }
}
