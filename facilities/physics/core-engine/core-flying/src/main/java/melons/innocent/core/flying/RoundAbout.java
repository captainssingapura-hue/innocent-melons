package melons.innocent.core.flying;

/** What is made of how an aircraft is asked to turn about: one way of helping whoever flies it. */
public interface RoundAbout {

    /** How fast it is to go round to its right for that, in radians a second. */
    double turns(Moment now, Asked asked);

    /** What of all that is kept in mind it keeps. */
    Kept keeps(Moment now, Asked asked);
}
