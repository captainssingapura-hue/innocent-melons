package melons.innocent.maps.airfield;

import java.util.ArrayList;
import java.util.List;

/**
 * What is painted on a runway: a dashed line along its middle, a line along either edge, bars across each end, the
 * number that end is landed at, and two broad bars to aim for.
 *
 * @param far    how long the runway is, in metres
 * @param wide   how wide
 * @param number what is read at its near end; at its far end it is half round from that
 */
record Paint(double far, double wide, int number) {

    // in metres
    private static final double EDGE = 0.9;
    private static final double LINE = 0.9;
    private static final double DASH = 30;
    private static final double GAP = 20;
    private static final double BARS = 6;
    private static final double BAR = 30;
    private static final double THICK = 1.8;
    private static final double NUMBER = 48;
    private static final double AIMED = 300;
    private static final double AIM = 45;

    List<Mark> marks() {
        final double half = wide / 2;
        final List<Mark> marks = new ArrayList<>(List.of(new Mark(-half + 0.5, -half + 0.5 + EDGE, 0, far), new
                Mark(half - 0.5 - EDGE, half - 0.5, 0, far)));
        for (double left = 2; left + THICK < half - 2; left += 2 * THICK) {
            for (final double at : new double[] {BARS, far - BARS - BAR}) {
                marks.add(new Mark(left, left + THICK, at, at + BAR));
                marks.add(new Mark(-left - THICK, -left, at, at + BAR));
            }
        }
        for (final double at : new double[] {AIMED, far - AIMED - AIM}) {
            marks.add(new Mark(5, 11, at, at + AIM));
            marks.add(new Mark(-11, -5, at, at + AIM));
        }
        marks.addAll(new Digits().of(number, NUMBER, false));
        marks.addAll(new Digits().of((number + 17) % 36 + 1, far - NUMBER, true));
        final double begins = NUMBER + Digits.TALL + 12;
        final int dashes = (int) ((far - 2 * begins + GAP) / (DASH + GAP));
        final double first = (far - dashes * (DASH + GAP) + GAP) / 2;
        for (int k = 0; k < dashes; k++) {
            marks.add(new Mark(-LINE / 2, LINE / 2, first + k * (DASH + GAP), first + k * (DASH + GAP) + DASH));
        }
        return marks;
    }
}
