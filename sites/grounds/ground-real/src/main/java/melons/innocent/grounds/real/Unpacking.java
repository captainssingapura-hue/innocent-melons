package melons.innocent.grounds.real;

/**
 * Bytes packed as a TIFF's LZW has them, being unpacked. Each code stands for a run of bytes that has been met before:
 * the run before it and one byte more, which lie one after the other in what is unpacked already; so a code is no more
 * than where its run begins there and how long it is. Codes grow from nine bits to twelve as there come to be more of
 * them, the highest bit first, and one code of its own begins them afresh.
 */
final class Unpacking {

    private static final int CLEAR = 256;
    private static final int END = 257;
    private static final int FIRST = 258;
    private static final int LEAST = 9;
    private static final int MOST = 12;

    private final byte[] packed;
    private final byte[] out;
    private final int[] begins = new int[1 << MOST];
    private final int[] sizes = new int[1 << MOST];
    private int read;
    private int held;
    private int holds;

    /** {@code packed}, which come to {@code size} bytes. */
    Unpacking(final byte[] packed, final int size) {
        this.packed = packed;
        this.out = new byte[size];
    }

    /** All of them; refused, where they come to fewer than they should or a code stands for nothing yet. */
    byte[] all() {
        int next = FIRST;
        int bits = LEAST;
        int at = 0;
        int last = 0;
        int size = 0;
        while (at < out.length) {
            final int code = code(bits);
            if (code == END) {
                throw new IllegalArgumentException("only " + at + " of " + out.length + " bytes are there");
            }
            if (code == CLEAR) {
                next = FIRST;
                bits = LEAST;
                size = 0;
                continue;
            }
            if (size > 0 && next < begins.length) {
                begins[next] = last;
                sizes[next++] = size + 1;
            }
            last = at;
            at = written(code, at, next);
            size = at - last;
            bits = next + 1 >= 1 << bits && bits < MOST ? bits + 1 : bits;
        }
        return out;
    }

    /** Writes what a code stands for from {@code at} on, and says where that ends. */
    private int written(final int code, final int at, final int next) {
        if (code < CLEAR) {
            out[at] = (byte) code;
            return at + 1;
        }
        if (code >= next) {
            throw new IllegalArgumentException("a code that stands for nothing: " + code);
        }
        // a byte at a time: a run may go on into what is just being written
        final int to = Math.min(out.length, at + sizes[code]);
        for (int byt = at; byt < to; byt++) {
            out[byt] = out[begins[code] + byt - at];
        }
        return to;
    }

    /** The next code, of so many bits; the end, where there are no more. */
    private int code(final int bits) {
        while (holds < bits) {
            if (read == packed.length) {
                return END;
            }
            held = held << 8 | packed[read++] & 0xff;
            holds += 8;
        }
        holds -= bits;
        return held >>> holds & (1 << bits) - 1;
    }
}
