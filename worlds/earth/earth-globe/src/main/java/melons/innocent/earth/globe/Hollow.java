package melons.innocent.earth.globe;

/**
 * Land lower than the sea that the sea does not reach, between two parallels and two meridians.
 *
 * @param name  what it is called
 * @param south how far north its southern edge is
 * @param west  how far east its western edge is
 * @param north how far north its northern edge is
 * @param east  how far east its eastern edge is
 * @param level how high the water in it stands, in metres over the sea; under all of its floor where it is dry
 */
record Hollow(String name, double south, double west, double north, double east, double level) {

    /** The level of a dry one. */
    static final double DRY = -10_000;

    /** Whether a spot is in it. */
    boolean covers(final double north, final double east) {
        return north >= south && north <= this.north && east >= west && east <= this.east;
    }
}
