package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

/** How a turn is told: by how far round it goes, right as it is more, in degrees; and which exit is which. */
record Turns() implements StatelessFunctionalObject {

    private static final double STRAIGHT = 20;
    private static final double BEAR = 45;
    private static final double TURN = 135;
    private static final double SHARP = 170;
    private static final int TENS = 10;
    private static final int HUNDREDS = 100;
    private static final int ELEVEN = 11;
    private static final int THIRTEEN = 13;

    /** Which way to go, turning so far round. */
    String turn(final double round) {
        final String side = round > 0 ? "right" : "left";
        final double far = Math.abs(round);
        if (straight(round)) {
            return "Go straight on";
        } else if (far < BEAR) {
            return "Bear " + side;
        } else if (far < TURN) {
            return "Turn " + side;
        } else if (far < SHARP) {
            return "Turn sharp " + side;
        }
        return "Turn back";
    }

    /** Whether so far round is no turn at all, but straight on. */
    boolean straight(final double round) {
        return Math.abs(round) < STRAIGHT;
    }

    /** One, two, three... as first, second, third. */
    String ordinal(final int n) {
        final int last = n % TENS;
        final boolean teen = n % HUNDREDS >= ELEVEN && n % HUNDREDS <= THIRTEEN;
        final String end = teen || last > 3 || last == 0 ? "th" : last == 1 ? "st" : last == 2 ? "nd" : "rd";
        return n + end;
    }
}
