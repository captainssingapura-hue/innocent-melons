package melons.innocent.earth.globe;

/** How high the Earth is, land and the bed of the sea alike. */
public interface Relief {

    /**
     * How high it is at a spot, in metres over the sea, less than nothing under it.
     *
     * @param north degrees north
     * @param east  degrees east
     * @param apart how many degrees apart it is being asked for, so that what is finer than that can be evened out
     */
    double metres(double north, double east, double apart);

    /** Whether anything is known of it: where not, it is told as level everywhere. */
    boolean known();

    /** The finest tiles there is anything to put on. */
    int finest();
}
