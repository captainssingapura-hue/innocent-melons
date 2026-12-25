package melons.innocent.grounds.pictures;

/**
 * Where a picture lies on the ground: north up, the place's middle at one of its points, and so many metres to a
 * point across and down.
 *
 * @param across       the point the place's middle is at, across
 * @param down         and down
 * @param metresAcross how many metres a point is across
 * @param metresDown   how many down
 */
public record Pin(double across, double down, double metresAcross, double metresDown) {

    /** How far across the picture a spot so far east is. */
    public double across(final double east) {
        return across + east / metresAcross;
    }

    /** How far down the picture a spot so far north is. */
    public double down(final double north) {
        return down - north / metresDown;
    }

    /** How far east the point so far across is. */
    public double east(final double across) {
        return (across - this.across) * metresAcross;
    }

    /** How far north the point so far down is. */
    public double north(final double down) {
        return (this.down - down) * metresDown;
    }
}
