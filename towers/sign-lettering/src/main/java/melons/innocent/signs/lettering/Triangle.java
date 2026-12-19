package melons.innocent.signs.lettering;

/**
 * One flat triangle of a letter's face, its corners wound against the clock as a reader sees it.
 *
 * @param a its first corner
 * @param b its second
 * @param c its third
 */
public record Triangle(Flat a, Flat b, Flat c) {

    /** How much of the plane it covers, more than nothing where it is wound against the clock. */
    public double area() {
        return ((b.x() - a.x()) * (c.y() - a.y()) - (c.x() - a.x()) * (b.y() - a.y())) / 2;
    }
}
