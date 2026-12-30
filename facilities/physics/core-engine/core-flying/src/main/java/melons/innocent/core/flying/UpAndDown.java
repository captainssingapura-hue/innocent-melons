package melons.innocent.core.flying;

/** What is made of how an aircraft is asked to go up and down: one way of helping whoever flies it. */
public interface UpAndDown {

    /** How it is to rise faster for that, in metres a second each second; less than nothing, slower. */
    double hurries(Moment now, Asked asked);

    /** What of all that is kept in mind it keeps. */
    Kept keeps(Moment now, Asked asked);
}
