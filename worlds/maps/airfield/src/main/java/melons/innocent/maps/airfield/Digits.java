package melons.innocent.maps.airfield;

import java.util.ArrayList;
import java.util.List;

/** The number at a runway's end, painted in straight strokes to be read by whoever comes in over them. */
record Digits() {

    // in metres
    static final double TALL = 9;
    private static final double WIDE = 5;
    private static final double STROKE = 1;
    private static final double APART = 2;

    /** Which strokes a digit has: along its top, down its right above and below, its foot, its left below and above. */
    private String strokes(final int digit) {
        return switch (digit) {
            case 0 -> "abcdef";
            case 1 -> "bc";
            case 2 -> "abged";
            case 3 -> "abgcd";
            case 4 -> "fgbc";
            case 5 -> "afgcd";
            case 6 -> "afgecd";
            case 7 -> "abc";
            case 8 -> "abcdefg";
            default -> "abgfcd";
        };
    }

    /** {@code number} of two digits about the middle line, its foot so far on; read the other way, from the far end. */
    List<Mark> of(final int number, final double on, final boolean turned) {
        final List<Mark> marks = new ArrayList<>();
        for (int k = 0; k < 2; k++) {
            final double left = (k == 0 ? -1 : 0) * (WIDE + APART) + APART / 2;
            for (final char stroke : strokes(k == 0 ? number / 10 : number % 10).toCharArray()) {
                final Mark mark = stroke(stroke, left);
                marks.add(turned ? new Mark(-mark.right(), -mark.left(), on - mark.far(), on - mark.near()) : new Mark(
                        mark.left(), mark.right(), on + mark.near(), on + mark.far()));
            }
        }
        return marks;
    }

    private Mark stroke(final char which, final double left) {
        final double right = left + WIDE;
        final double half = TALL / 2;
        return switch (which) {
            case 'a' -> new Mark(left, right, TALL - STROKE, TALL);
            case 'b' -> new Mark(right - STROKE, right, half, TALL);
            case 'c' -> new Mark(right - STROKE, right, 0, half);
            case 'd' -> new Mark(left, right, 0, STROKE);
            case 'e' -> new Mark(left, left + STROKE, 0, half);
            case 'f' -> new Mark(left, left + STROKE, half, TALL);
            default -> new Mark(left, right, half - STROKE / 2, half + STROKE / 2);
        };
    }
}
