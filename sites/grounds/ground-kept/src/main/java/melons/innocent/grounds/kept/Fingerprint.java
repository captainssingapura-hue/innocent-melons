package melons.innocent.grounds.kept;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** What some bytes are known by: their SHA-256, written as 64 digits and small letters. */
record Fingerprint() {

    private static final int LENGTH = 64;

    String of(final byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (final NoSuchAlgorithmException never) {
            throw new IllegalStateException("every Java has SHA-256", never);
        }
    }

    /** Whether something is written as a fingerprint is, and so can be the name of a file and nothing else. */
    boolean isOne(final String said) {
        return said.length() == LENGTH && said.chars().allMatch(one -> one >= '0' && one <= '9' || one >= 'a'
                && one <= 'f');
    }
}
