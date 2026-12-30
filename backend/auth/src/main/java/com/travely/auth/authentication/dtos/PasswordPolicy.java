package com.travely.auth.authentication.dtos;

public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72;
    public static final String PATTERN = "^(?=.*[A-Za-z])(?=.*\\d).+$";
    public static final String MESSAGE =
            "Password must be 8-72 characters long and contain at least one letter and one number";
    private PasswordPolicy() {
    }
}
