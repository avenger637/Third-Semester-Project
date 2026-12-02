package com.eventsphere.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordHasherTest {
    @Test
    void passwordHashIsSaltedAndVerifiesOnlyCorrectPassword() {
        PasswordHasher hasher = new PasswordHasher();
        String first = hasher.hash("eventSphere!2026");
        String second = hasher.hash("eventSphere!2026");

        assertNotEquals(first, second);
        assertTrue(hasher.verify("eventSphere!2026", first));
        assertFalse(hasher.verify("wrong-password", first));
    }

    @Test
    void rejectsWeakPasswords() {
        assertThrows(IllegalArgumentException.class, () -> new PasswordHasher().hash("weak"));
    }
}
