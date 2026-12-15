package melons.innocent.testkit.playground;

import java.util.ArrayList;
import java.util.List;

/**
 * The stations, each a few lanes side by side of one kind of difficulty graded in size, and each said once. They are
 * numbered as the scenarios put to the user were, planks and the spiral after them. To add one, lay its
 * lanes in a method of its own and add it to {@link #lanes}.
 */
public final class Stations {

    /** How far apart lanes are side by side, and stations one behind another. */
    private static final double APART = 500;
    private static final double BEHIND = 3_000;
    /** How long a lane's level ends are. */
    private static final double END = 500;
    /** How high what may be fallen from stands. */
    private static final double HIGH = 300;

    /** Every lane there is, station by station. */
    public List<Lane> lanes() {
        final List<Lane> lanes = new ArrayList<>();
        lanes.addAll(slopes(0));
        lanes.addAll(risers(BEHIND));
        lanes.addAll(stairs(2 * BEHIND));
        lanes.addAll(gaps(3 * BEHIND));
        lanes.addAll(kerbAndGap(4 * BEHIND));
        lanes.addAll(roofs(5 * BEHIND));
        lanes.addAll(elevated(6 * BEHIND));
        lanes.addAll(planks(8 * BEHIND));
        lanes.addAll(new Parapets(9 * BEHIND).lanes());
        lanes.addAll(new Spiral(11 * BEHIND + END).lanes());
        lanes.addAll(twins(13 * BEHIND));
        return lanes;
    }

    private double across(final int lane, final int lanes) {
        return (lane - (lanes - 1) / 2.0) * APART;
    }

    /** 1: slopes from gentle to too steep, up and down. */
    private List<Lane> slopes(final double along) {
        final double[] degrees = {5, 8, 15, 30, 40, 50};
        final List<Lane> up = new ArrayList<>();
        final List<Lane> down = new ArrayList<>();
        for (int lane = 0; lane < degrees.length; lane++) {
            final double steep = degrees[lane];
            final Lane one = new Laying("1 slope up " + (int) steep + " degrees",
                    across(lane, degrees.length), along, 0)
                    .level(END).slope(600, 600 * Math.tan(Math.toRadians(steep))).level(END)
                    .lane(figure -> figure.slope(steep));
            up.add(one);
            down.add(one.back("1 slope down " + (int) steep + " degrees", figure -> figure.slope(-steep)));
        }
        up.addAll(down);
        return up;
    }

    /** 4 and 5: one riser, from a kerb to a wall, up and down. */
    private List<Lane> risers(final double along) {
        final int[] highs = {5, 15, 30, 45, 120, 200, 300};
        final List<Lane> up = new ArrayList<>();
        final List<Lane> down = new ArrayList<>();
        for (int lane = 0; lane < highs.length; lane++) {
            final int high = highs[lane];
            final Lane one = new Laying("4 riser up " + high + " cm", across(lane, highs.length), along, 0)
                    .level(END).riser(high).level(END).lane(figure -> figure.riser(high));
            up.add(one);
            down.add(one.back("5 riser down " + high + " cm", figure -> figure.riser(-high)));
        }
        up.addAll(down);
        return up;
    }

    /** 6: stairs, as they are built, steep, and uneven, up and down. */
    private List<Lane> stairs(final double along) {
        final List<Lane> up = new ArrayList<>();
        final List<Lane> down = new ArrayList<>();
        final double[][] risers = {{17.5, 17.5, 17.5}, {22, 22, 22}, {12, 20, 16}};
        final double[][] goings = {{28, 28, 28}, {22, 22, 22}, {36, 24, 30}};
        final String[] kinds = {"ordinary", "steep", "uneven"};
        for (int lane = 0; lane < kinds.length; lane++) {
            final Laying laying = new Laying("6 stair up, " + kinds[lane], across(lane, kinds.length), along, 0)
                    .level(END);
            double most = 0;
            double high = 0;
            double far = 0;
            for (int tread = 0; tread < 12; tread++) {
                laying.riser(risers[lane][tread % 3]).level(goings[lane][tread % 3]);
                most = Math.max(most, risers[lane][tread % 3]);
                high += risers[lane][tread % 3];
                far += goings[lane][tread % 3];
            }
            final double highest = most;
            final double degrees = Math.toDegrees(Math.atan(high / far));
            final Lane one = laying.riser(risers[lane][0]).level(END).lane(figure -> figure.stair(highest, degrees));
            up.add(one);
            down.add(one.back("6 stair down, " + kinds[lane], figure -> figure.stair(-highest, degrees)));
        }
        up.addAll(down);
        return up;
    }

    /** 8: gaps between two level tops, from a crack to a leap. */
    private List<Lane> gaps(final double along) {
        final int[] wides = {10, 30, 60, 100, 200};
        final List<Lane> lanes = new ArrayList<>();
        for (int lane = 0; lane < wides.length; lane++) {
            final int wide = wides[lane];
            lanes.add(new Laying("8 gap " + wide + " cm", across(lane, wides.length), along, HIGH)
                    .level(END).gap(wide).level(END).lane(figure -> figure.gap(wide, 0)));
        }
        return lanes;
    }

    /** 11: a kerb and then a gap, and a gap and then a kerb, each within a pace of the other. */
    private List<Lane> kerbAndGap(final double along) {
        return List.of(new Laying("11 kerb then gap", across(0, 2), along, HIGH).level(END).riser(15).level(40)
                        .gap(30).level(END).lane(figure -> figure.both(figure.riser(15), figure.gap(30, 0))),
                new Laying("11 gap then kerb", across(1, 2), along, HIGH).level(END).gap(30).level(40).riser(15)
                        .level(END).lane(figure -> figure.both(figure.gap(30, 0), figure.riser(15))));
    }

    /** 17: two roofs with a small gap between, the second level with the first, higher, much higher, or lower. */
    private List<Lane> roofs(final double along) {
        final int[] highs = {0, 20, 120, 300, -20, -200};
        final List<Lane> lanes = new ArrayList<>();
        for (int lane = 0; lane < highs.length; lane++) {
            final int high = highs[lane];
            lanes.add(new Laying("17 roof to roof, " + (high == 0 ? "level" : Math.abs(high) + " cm "
                    + (high > 0 ? "higher" : "lower")), across(lane, highs.length), along, 2 * HIGH)
                    .level(END).gap(30).riser(high).level(END).lane(figure -> figure.gap(30, high)));
        }
        return lanes;
    }

    /** 20: single planks from one roof to another, from broad to narrow, and one that climbs. */
    private List<Lane> planks(final double along) {
        final int[] wides = {100, 60, 45, 30, 20};
        final List<Lane> lanes = new ArrayList<>();
        for (int lane = 0; lane < wides.length; lane++) {
            final int wide = wides[lane];
            lanes.add(new Laying("20 plank " + wide + " cm wide", across(lane, wides.length + 1), along, HIGH)
                    .level(END).plank(END, wide, 0).level(END).lane(figure -> figure.plank(wide)));
        }
        final Lane climbing = new Laying("20 plank 30 cm wide, climbing", across(wides.length, wides.length + 1), along,
                HIGH).level(END).plank(END, 30, 100).level(END).lane(figure -> figure.plank(30));
        lanes.add(climbing);
        lanes.add(climbing.back("20 plank 30 cm wide, going down", figure -> figure.plank(30)));
        return lanes;
    }

    /** 22: two planks side by side from one roof to another: closer and further apart, narrower, and not level. */
    private List<Lane> twins(final double along) {
        // how wide each is, how far apart they are, and how much higher the right one is
        final int[][] twins = {{20, 10, 0}, {20, 20, 0}, {20, 34, 0}, {20, 50, 0}, {20, 90, 0}, {14, 20, 0},
                {20, 20, 15}};
        final List<Lane> lanes = new ArrayList<>();
        for (int lane = 0; lane < twins.length; lane++) {
            final int[] twin = twins[lane];
            lanes.add(new Laying("22 twin planks " + twin[0] + " cm wide, " + twin[1] + " cm apart"
                    + (twin[2] > 0 ? ", one " + twin[2] + " cm higher" : ""), across(lane, twins.length), along, HIGH)
                    .level(END).twin(END, twin[0], twin[1], twin[2]).level(END)
                    .lane(figure -> figure.twin(twin[0], twin[1], twin[2])));
        }
        return lanes;
    }

    /** 15: the ground, a street, a ramp and a deck in one run, out and back. */
    private List<Lane> elevated(final double along) {
        final Lane out = new Laying("15 street, ramp and deck", 0, along, 0).level(END).riser(15).level(END)
                .slope(2_000, 160).level(2 * END).lane(figure -> figure.riser(15));
        return List.of(out, out.back("15 deck, ramp and street", figure -> figure.riser(-15)));
    }
}
