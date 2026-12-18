package melons.innocent.grounds.real;

/**
 * A square of the Earth: its middle's latitude and longitude in degrees north and east, and how far it reaches from
 * edge to edge, in metres. Across is east and along is north, as everywhere in the world.
 */
public record Place(String name, double north, double east, double side) {

    /** Mount Everest's summit, and 30 km round it unless {@code -Dreal.side=} says another, in kilometres. */
    public Place() {
        this("Mount Everest", 27.9881, 86.9250, 1_000 * Double.parseDouble(System.getProperty("real.side", "30")));
    }

    /** How many metres a degree of latitude is there. */
    public double northward() {
        final double at = Math.toRadians(north);
        return 111_132.92 - 559.82 * Math.cos(2 * at) + 1.175 * Math.cos(4 * at);
    }

    /** How many metres a degree of longitude is there. */
    public double eastward() {
        final double at = Math.toRadians(north);
        return 111_412.84 * Math.cos(at) - 93.5 * Math.cos(3 * at);
    }

    /** The latitude so many metres north of its middle. */
    public double north(final double metres) {
        return north + metres / northward();
    }

    /** The longitude so many metres east of its middle. */
    public double east(final double metres) {
        return east + metres / eastward();
    }

    /** The whole degrees it reaches to, with a little to spare for the points round its edge. */
    int southmost() {
        return (int) Math.floor(north(-side / 2 - 100));
    }

    int northmost() {
        return (int) Math.ceil(north(side / 2 + 100)) - 1;
    }

    int westmost() {
        return (int) Math.floor(east(-side / 2 - 100));
    }

    int eastmost() {
        return (int) Math.floor(east(side / 2 + 100));
    }
}
