package com.dravenchen.stocktap.auth;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PasswordHasherTest {

    @Test
    public void onlyTheRightPasswordMatches() {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash("warehouse1", salt);
        assertTrue(PasswordHasher.matches("warehouse1", salt, hash));
        assertFalse(PasswordHasher.matches("Warehouse1", salt, hash));
    }

    @Test
    public void samePasswordHashesDifferentlyForEachUser() {
        assertNotEquals(
                PasswordHasher.hash("warehouse1", PasswordHasher.newSalt()),
                PasswordHasher.hash("warehouse1", PasswordHasher.newSalt()));
    }
}
