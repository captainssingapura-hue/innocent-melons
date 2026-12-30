package melons.innocent.core.flying;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Fan;

/**
 * The work of an aircraft's rotors shared out among them, however many they are and wherever: of all the ways to lift
 * it and turn it just so, the one that asks least of them.
 *
 * @param fans the rotors, each from the aircraft's middle of mass
 * @param holds how hard the air holds one from turning, for each newton it lifts with, in newton metres
 */
record Shared(List<Fan> fans, double holds) {

    /** Lifting, and turning about each of three ways. */
    private static final int WANTS = 4;
    private static final double NOTHING = 1e-9;

    /** Refused, where they cannot turn it every way. */
    List<Share> shares() {
        final double[][] does = new double[WANTS][fans.size()];
        for (int k = 0; k < fans.size(); k++) {
            final Fan fan = fans.get(k);
            // the air holds the blades back, and their motor turns the aircraft the other way for it
            final Spot turns = fan.at().cross(fan.faces()).minus(fan.faces().times(fan.way() * holds));
            does[0][k] = fan.faces().up();
            does[1][k] = turns.across();
            does[2][k] = turns.up();
            does[3][k] = turns.along();
        }
        final double[][] back = undone(does);
        final List<Share> shares = new ArrayList<>();
        for (int k = 0; k < fans.size(); k++) {
            final double[] each = new double[WANTS];
            for (int want = 0; want < WANTS; want++) {
                for (int by = 0; by < WANTS; by++) {
                    each[want] += does[by][k] * back[by][want];
                }
            }
            shares.add(new Share(each[0], new Spot(each[1], each[2], each[3])));
        }
        return shares;
    }

    /** What undoes {@code does} and the same turned over, one after the other. */
    private double[][] undone(final double[][] does) {
        final double[][] all = new double[WANTS][2 * WANTS];
        for (int row = 0; row < WANTS; row++) {
            for (int column = 0; column < WANTS; column++) {
                for (int k = 0; k < fans.size(); k++) {
                    all[row][column] += does[row][k] * does[column][k];
                }
            }
            all[row][WANTS + row] = 1;
        }
        for (int on = 0; on < WANTS; on++) {
            cleared(all, on);
        }
        final double[][] back = new double[WANTS][WANTS];
        for (int row = 0; row < WANTS; row++) {
            System.arraycopy(all[row], WANTS, back[row], 0, WANTS);
        }
        return back;
    }

    /** Column {@code on} of {@code all} made nothing but one in the row of that number. */
    private void cleared(final double[][] all, final int on) {
        int most = on;
        for (int row = on; row < WANTS; row++) {
            most = Math.abs(all[row][on]) > Math.abs(all[most][on]) ? row : most;
        }
        if (Math.abs(all[most][on]) < NOTHING) {
            throw new IllegalArgumentException("so placed, its rotors do not turn it every way");
        }
        final double[] row = all[most];
        all[most] = all[on];
        all[on] = row;
        final double by = row[on];
        for (int k = 0; k < row.length; k++) {
            row[k] /= by;
        }
        for (int other = 0; other < WANTS; other++) {
            final double times = other == on ? 0 : all[other][on];
            for (int k = 0; k < row.length; k++) {
                all[other][k] -= times * row[k];
            }
        }
    }
}
