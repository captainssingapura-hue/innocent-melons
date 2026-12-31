package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.LandLeaves;

/**
 * An oblong of the Earth: its name, its middle's latitude and longitude in degrees north and east, how far it reaches
 * east to west and north to south, in metres, and what covers it. Across is east and along is north, as everywhere in
 * the world.
 */
public record Place(String name, double north, double east, double wide, double deep, Covering covering) {

    /**
     * The place asked for: {@code -Dreal.place=everest} (unless said) or {@code aotai}; and any of
     * {@code -Dreal.north=}, {@code real.east=} (degrees), {@code real.wide=}, {@code real.deep=} (kilometres) and
     * {@code real.name=} to say another.
     */
    public Place() {
        this(new Place("everest").said());
    }

    /** The one whose leaves those are. */
    Place(final LandLeaves leaves) {
        this(leaves.extent().name(), leaves.location().north(), leaves.location().east(), leaves.extent().wide(), leaves
                .extent().deep(), new Covering(leaves.character()));
    }

    private Place(final Place said) {
        this(said.name, said.north, said.east, said.wide, said.deep, said.covering);
    }

    /** A place known by name: Mount Everest and 32 km round it, or the Ao-Tai ridge of the Qinling, 64 km by 32:
     * whole doublings of a kilometre, so the land nests in blocks up to its whole. */
    public Place(final String known) {
        this(known.startsWith("a") ? "The Ao-Tai ridge" : "Mount Everest", known.startsWith("a") ? 33.97 : 27.9881,
                known.startsWith("a") ? 107.55 : 86.9250, known.startsWith("a") ? 64_000 : 32_000,
                known.startsWith("a") ? 32_000 : 32_000, known.startsWith("a") ? new Covering(9_999, 3_500, 3_300)
                        : new Covering(5_600, 4_900, 3_900));
    }

    private Place said() {
        final Place known = new Place(System.getProperty("real.place", "everest"));
        return new Place(System.getProperty("real.name", known.name), number("real.north", known.north),
                number("real.east", known.east), 1_000 * number("real.wide", known.wide / 1_000),
                1_000 * number("real.deep", known.deep / 1_000), known.covering);
    }

    private double number(final String option, final double otherwise) {
        return Double.parseDouble(System.getProperty(option, Double.toString(otherwise)));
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
        return (int) Math.floor(north(-deep / 2 - 100));
    }

    int northmost() {
        return (int) Math.ceil(north(deep / 2 + 100)) - 1;
    }

    int westmost() {
        return (int) Math.floor(east(-wide / 2 - 100));
    }

    int eastmost() {
        return (int) Math.floor(east(wide / 2 + 100));
    }
}
