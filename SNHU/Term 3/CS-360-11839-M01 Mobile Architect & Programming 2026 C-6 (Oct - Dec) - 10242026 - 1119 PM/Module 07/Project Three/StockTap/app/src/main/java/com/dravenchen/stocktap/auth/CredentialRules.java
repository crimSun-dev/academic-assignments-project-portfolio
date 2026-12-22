package com.dravenchen.stocktap.auth;

/** What a new username and password must look like. */
public final class CredentialRules {

    private static final int MIN_USERNAME = 3;
    private static final int MAX_USERNAME = 30;
    private static final int MIN_PASSWORD = 8;

    private CredentialRules() {}

    public static boolean isUsernameAllowed(String username) {
        int length = username.trim().length();
        return length >= MIN_USERNAME && length <= MAX_USERNAME;
    }

    public static boolean isPasswordAllowed(String password) {
        return password.length() >= MIN_PASSWORD;
    }
}
