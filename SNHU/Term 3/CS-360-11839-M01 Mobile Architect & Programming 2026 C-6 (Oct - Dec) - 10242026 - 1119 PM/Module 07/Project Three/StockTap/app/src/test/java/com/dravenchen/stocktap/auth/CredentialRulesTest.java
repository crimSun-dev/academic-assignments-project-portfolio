package com.dravenchen.stocktap.auth;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CredentialRulesTest {

    @Test
    public void usernameMustBe3To30Characters() {
        assertFalse(CredentialRules.isUsernameAllowed("ab"));
        assertTrue(CredentialRules.isUsernameAllowed("abc"));
        assertTrue(CredentialRules.isUsernameAllowed("a".repeat(30)));
        assertFalse(CredentialRules.isUsernameAllowed("a".repeat(31)));
    }

    @Test
    public void spacesAroundAUsernameDoNotCount() {
        assertFalse(CredentialRules.isUsernameAllowed("  ab  "));
    }

    @Test
    public void passwordMustBeAtLeast8Characters() {
        assertFalse(CredentialRules.isPasswordAllowed("1234567"));
        assertTrue(CredentialRules.isPasswordAllowed("12345678"));
    }
}
