package melons.innocent.earth.heights;

import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * A file's bytes, wherever in it they are, its numbers written with their least byte first.
 *
 * @param all them
 */
record Bytes(MemorySegment all) {

    private static final ValueLayout.OfShort TWO = ValueLayout.JAVA_SHORT_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN);
    private static final ValueLayout.OfInt FOUR = ValueLayout.JAVA_INT_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN);
    private static final ValueLayout.OfLong EIGHT = ValueLayout.JAVA_LONG_UNALIGNED.withOrder(ByteOrder.LITTLE_ENDIAN);

    int one(final long at) {
        return all.get(ValueLayout.JAVA_BYTE, at) & 0xff;
    }

    int two(final long at) {
        return all.get(TWO, at) & 0xffff;
    }

    int four(final long at) {
        return all.get(FOUR, at);
    }

    long eight(final long at) {
        return all.get(EIGHT, at);
    }

    /** A number of 1, 2, 4 or 8 bytes. */
    long number(final long at, final int bytes) {
        return switch (bytes) {
            case 1 -> one(at);
            case 2 -> two(at);
            case 4 -> four(at) & 0xffffffffL;
            case 8 -> eight(at);
            default -> throw new IllegalStateException("no number is of " + bytes + " bytes");
        };
    }

    String words(final long at, final int bytes) {
        return new String(some(at, bytes), StandardCharsets.UTF_8);
    }

    byte[] some(final long at, final int many) {
        return all.asSlice(at, many).toArray(ValueLayout.JAVA_BYTE);
    }

    /** That there is so said at a place, or else the file is none of the kind that is read here. */
    void expect(final long at, final String said) {
        if (!said.equals(words(at, said.length()))) {
            throw new IllegalStateException("not a file as they are read here: no " + said + " at " + at);
        }
    }
}
