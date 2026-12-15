package melons.innocent.testkit.playground;

/**
 * What a figure should manage, by its own measures: how a riser, a gap, a slope or a plank should come out for it.
 * They are the plan for surface moves' own figures, which are to be set by eye; what that plan leaves open is open
 * here. In centimetres, and degrees.
 *
 * @param step   how high a rise it steps up or down
 * @param climb  the highest it climbs: nothing, for one that climbs nothing
 * @param gap    the widest gap it surely goes over
 * @param most   the widest it might
 * @param steep  the steepest slope it goes up
 * @param foot   how wide a foot is
 * @param reach  how far out from the middle one reaches
 * @param wide   how wide its body is
 * @param leaves whether it goes off an edge, and falls, or stands at it
 */
public record Measures(double step, double climb, double gap, double most, double steep, double foot, double reach,
                       double wide, boolean leaves) {

    private Outcome edge() {
        return leaves ? Outcome.FELL : Outcome.STOPPED;
    }

    /** The surface going up by {@code high} at once, or down where that is under nothing. */
    public Outcome riser(final double high) {
        if (Math.abs(high) <= step) {
            return Outcome.WALKED;
        }
        if (high < 0) {
            return edge();
        }
        return high <= climb ? Outcome.CLIMBED : Outcome.STOPPED;
    }

    /** No surface for {@code across}, the far side higher by {@code high}. */
    public Outcome gap(final double across, final double high) {
        if (across > most) {
            return edge();
        }
        return across > gap ? Outcome.OPEN : riser(high);
    }

    /** A slope up or down of {@code degrees}. */
    public Outcome slope(final double degrees) {
        if (Math.abs(degrees) <= steep) {
            return Outcome.WALKED;
        }
        return degrees > 0 ? Outcome.STOPPED : Outcome.OPEN;
    }

    /** A stair rising or falling so many {@code degrees} as a whole, its highest riser {@code most}. */
    public Outcome stair(final double most, final double degrees) {
        return degrees > steep + 0.01 ? Outcome.STOPPED : riser(most);
    }

    /** A plank so {@code broad}: walked where both feet go on it side by side, not gone onto where it takes balance. */
    public Outcome plank(final double broad) {
        return broad >= 2 * foot ? Outcome.WALKED : Outcome.STOPPED;
    }

    /**
     * Two planks side by side, each so {@code broad} and the one so far from the other, the right one higher by
     * {@code high}: walked with a foot on each, where both are in reach of a foot and within a step of each other.
     */
    public Outcome twin(final double broad, final double apart, final double high) {
        if (broad >= foot && apart / 2 + foot <= reach && high <= step) {
            return Outcome.WALKED;
        }
        return apart > wide ? edge() : Outcome.STOPPED;
    }

    /** Set down across the top of a thin wall and going off it: nothing is said of a body too long to stand there. */
    public Outcome off(final Outcome falls) {
        return leaves ? falls : Outcome.OPEN;
    }

    /** One thing and then another: open where either is, else what comes of the second unless it is simply walked. */
    public Outcome both(final Outcome first, final Outcome then) {
        if (first == Outcome.OPEN || then == Outcome.OPEN) {
            return Outcome.OPEN;
        }
        return then == Outcome.WALKED ? first : then;
    }
}
