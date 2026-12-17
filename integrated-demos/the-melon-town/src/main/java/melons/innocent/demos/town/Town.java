package melons.innocent.demos.town;

import melons.innocent.demos.village.Built;

import java.util.List;

/**
 * Melon town: a square kilometre of a high-rise town, unless another size is said, the first cell of the stress
 * world. Its roads, a grid of streets and an elevated road across its middle, and its buildings on the land between the
 * streets: every building there is, once, with blocks of flats among them ({@link Everything}); or flats alone. All that
 * is drawn is made from this one description, the same every time for the same seed. Its middle is the world's.
 *
 * @param cell    how far across it is, in centimetres
 * @param roads   its roads
 * @param designs each design of its buildings, built once
 * @param housing its buildings
 */
public record Town(double cell, Roads roads, List<Design> designs, List<Housing.Block> housing) {

    /** How far across the town is unless said, a kilometre. */
    private static final double KILOMETRE = 100_000;

    /** Melon town, a kilometre across. */
    public Town() {
        this(KILOMETRE);
    }

    /** Melon town, so many centimetres across. */
    public Town(final double cell) {
        this(cell, new Everything());
    }

    /** A town a kilometre across in which {@code estate} stands. */
    Town(final Estate estate) {
        this(KILOMETRE, estate);
    }

    private Town(final double cell, final Estate estate) {
        this(cell, new Roads(cell), estate.designs(), estate.blocks(cell, new Roads(cell)));
    }

    /** Every road of it as built: its streets, its elevated road, its spiral ramps. */
    public List<Built> roadsBuilt() {
        return roads.ways().stream().map(Roads.Way::built).toList();
    }
}
