package com.example.fxsuite.vulkan.device;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The keys a window hears. */
class KeyTest {

    /** The desk numbers a letter's key as the letter itself is numbered. */
    @Test
    void everyLetterIsHeardByItsOwnName() {
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            assertEquals(letter, Key.valueOf(String.valueOf(letter)).one());
        }
    }
}
