package melons.innocent.extended.running;

/** What makes a vehicle go, at a moment, with whatever it must remember of itself to go on from there. */
public interface Moment {

    /** How it goes, as anything that looks at it is told. */
    Going going();

    /** In how many of its engine's cylinders that one's own brake is on, a share of one. */
    default double braking() {
        return 0;
    }
}
