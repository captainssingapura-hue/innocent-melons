package melons.innocent.grounds.real;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

/** Bytes being packed by the plainest LZW there is, the highest bit of each code first: for tests to unpack. */
final class Packing {

    private final ByteArrayOutputStream out = new ByteArrayOutputStream();
    private int held;
    private int holds;

    void code(final int code, final int bits) {
        held = held << bits | code;
        holds += bits;
        while (holds >= 8) {
            holds -= 8;
            out.write(held >>> holds);
            held &= (1 << holds) - 1;
        }
    }

    byte[] packed(final byte[] bytes) {
        Map<String, Integer> codes = new HashMap<>();
        int bits = 9;
        code(256, bits);
        String run = "";
        for (final byte one : bytes) {
            final char next = (char) (one & 0xff);
            if (run.isEmpty() || codes.containsKey(run + next)) {
                run += next;
                continue;
            }
            code(run.length() == 1 ? run.charAt(0) : codes.get(run), bits);
            codes.put(run + next, 258 + codes.size());
            final int last = 257 + codes.size();
            run = "" + next;
            if (last == 4_094) {
                code(256, bits);
                codes = new HashMap<>();
                bits = 9;
            } else if (last + 1 == 1 << bits) {
                bits++;
            }
        }
        code(run.length() == 1 ? run.charAt(0) : codes.get(run), bits);
        code(257, bits);
        code(0, 7);
        return bytes();
    }

    /** What is packed so far, as many bytes as are full. */
    byte[] bytes() {
        return out.toByteArray();
    }
}
