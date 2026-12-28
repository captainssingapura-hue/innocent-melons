package melons.innocent.frame.pickup.model;

import melons.innocent.frame.pickup.spec.ArmBracket;

import java.util.ArrayList;
import java.util.List;

/**
 * The outline of one cheek of a wishbone's bracket, from its back out to its tip: how low and how high it is at each
 * place out. In the frame's own centimetres.
 *
 * @param of     the bracket's figures
 * @param beside how far out it is clear of the rail's outer side
 * @param seat   how high it is clear of the rail: over its top, or under its bottom
 */
record Cheek(ArmBracket of, double beside, double seat) {

    /** How far out from the rail its ear reaches. */
    private static final double EAR_OUT = 2.5;
    /** How far under the rail's bottom a lower one is still deep, at the ear. */
    private static final double DEEP = 1;
    /** Where the round about the bolt turns into the straight edge toward the ear. */
    private static final double TURN = Math.PI / 4;
    private static final int STEPS = 3;
    /** How far round to its tip an upper one is drawn, short of coming to a point. */
    private static final double TIP = Math.PI / 2 * 0.94;

    /** How low and how high it is, {@code out} from the frame's middle. */
    record Reach(double out, double low, double high) {
    }

    /** One standing on the rail, its bolt over it: from {@code from} out. */
    List<Reach> standing(final double from) {
        final double top = of.up() + of.round();
        final double foot = seat - of.ear();
        final double knee = beside + EAR_OUT / 2;
        final List<Reach> all = new ArrayList<>(List.of(new Reach(from, seat, top), new Reach(beside, seat, top),
                new Reach(beside, foot, top), new Reach(knee, foot, top)));
        final double end = of.out() + of.round() * Math.sin(TURN);
        final double rise = of.up() - of.round() * Math.cos(TURN);
        for (int k = 0; k <= 2 * STEPS; k++) {
            final double turn = k <= STEPS ? TURN * k / STEPS : TURN + (TIP - TURN) * (k - STEPS) / STEPS;
            final double out = of.out() + of.round() * Math.sin(turn);
            final double round = of.round() * Math.cos(turn);
            final double low = k < STEPS ? foot + (rise - foot) * (out - knee) / (end - knee) : of.up() - round;
            all.add(new Reach(out, low, of.up() + round));
        }
        return all;
    }

    /** One hanging under the rail, its bolt under it: from {@code from} out. */
    List<Reach> hanging(final double from) {
        final List<Reach> all = new ArrayList<>(List.of(new Reach(from, of.up() - of.round(), seat)));
        for (int k = 0; k <= STEPS; k++) {
            final double turn = TURN * k / STEPS;
            all.add(new Reach(of.out() + of.round() * Math.sin(turn), of.up() - of.round() * Math.cos(turn), seat));
        }
        final Reach last = all.getLast();
        final double end = beside + EAR_OUT;
        final double low = last.low() + (seat - DEEP - last.low()) * (beside - last.out()) / (end - last.out());
        all.add(new Reach(beside, low, seat));
        all.add(new Reach(beside, low, seat + of.ear()));
        all.add(new Reach(end, seat - DEEP, seat + of.ear()));
        return all;
    }
}
