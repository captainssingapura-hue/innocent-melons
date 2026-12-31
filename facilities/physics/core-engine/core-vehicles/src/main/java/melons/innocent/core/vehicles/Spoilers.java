package melons.innocent.core.vehicles;

/**
 * Plates lying on the upper side of a wing, hinged along their front edge: opened, they spoil how the air goes over it
 * there, and it lifts less and is held back more.
 *
 * @param from   how far out they begin, as a share of the way from the wing's root to its tip
 * @param to     and end
 * @param starts how far back on the wing their front edge is, as a share of its depth
 * @param deep   how deep they are, as a share of that too
 * @param opens  how far they are turned up, all the way open, in radians
 */
public record Spoilers(double from, double to, double starts, double deep, double opens) {

    public Spoilers {
        if (!(from >= 0 && to > from && to <= 1 && starts > 0 && deep > 0 && starts + deep <= 1 && opens > 0)) {
            throw new IllegalArgumentException("they lie somewhere on a wing: " + from + " to " + to + ", " + starts
                    + ", " + deep);
        }
    }

    /** How they are hinged, as what else is hinged to a wing is: opened, it lifts less. */
    Hinge hinge() {
        return new Hinge(Hinge.By.SPOILS, from, to, deep, 0, opens);
    }

    /** Whether they are on what is so far out. */
    public boolean over(final double share) {
        return share > from && share < to;
    }
}
