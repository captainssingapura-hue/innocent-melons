package melons.innocent.earth.globe;

/** The water that stands on the land, in lakes. */
public interface Water {

    /** What is said of the bed of a lake that is dry in most years. */
    double DRY = -1;

    /**
     * How many metres of water there are over a spot, more than nothing in any lake; {@link #DRY} where the lake is dry
     * in most years, and nothing where there is no lake.
     *
     * @param north  degrees north
     * @param east   degrees east
     * @param metres how high the ground is said to be there, which for most lakes is the water itself
     * @param apart  how many degrees apart it is being asked for: a lake too small to be seen so is left out
     */
    double depth(double north, double east, double metres, double apart);
}
