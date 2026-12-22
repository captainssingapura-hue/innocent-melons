package com.example.fxsuite.vulkan.layout;

/**
 * A name as it is written into a shader's source: whether it is a word the shader's language takes, a letter and then
 * letters and digits. Told by going through its letters, since a name is checked each time a field or a layout is
 * made, and a pattern worked out afresh each time was a third of the processor's time in a picture.
 */
record Worded(String name) {

    /** Whether it is such a word, beginning with a capital letter where {@code capitalised} and a small one else. */
    boolean is(final boolean capitalised) {
        if (name.isEmpty()) {
            return false;
        }
        final char first = name.charAt(0);
        if (capitalised ? first < 'A' || first > 'Z' : first < 'a' || first > 'z') {
            return false;
        }
        for (int k = 1; k < name.length(); k++) {
            final char one = name.charAt(k);
            if (!(one >= 'a' && one <= 'z' || one >= 'A' && one <= 'Z' || one >= '0' && one <= '9')) {
                return false;
            }
        }
        return true;
    }
}
