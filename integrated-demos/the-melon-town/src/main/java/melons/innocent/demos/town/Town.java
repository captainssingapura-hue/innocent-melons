package melons.innocent.demos.town;

import com.example.fxsuite.building.Structure;
import melons.innocent.demos.village.Built;

import java.util.ArrayList;
import java.util.List;

/**
 * Melon town: a square kilometre of a high-rise town, unless another size is said, the first cell of the stress
 * world. Its roads, a grid of streets and an elevated road across its middle, and its housing, slab and point blocks
 * in rows on the land between the streets. Everything drawn is made from this one description, the same every
 * time for the same seed. Its middle is the world's.
 *
 * @param cell    how far across it is, in centimetres
 * @param roads   its roads
 * @param designs its housing's designs, each built once
 * @param housing its housing
 */
public record Town(double cell, Roads roads, List<Structure> designs, List<Housing.Block> housing) {

    /** How far across the town is unless said, a kilometre, and its seed. */
    private static final double KILOMETRE = 100_000;
    private static final long SEED = 1_964;

    /** Melon town, a kilometre across. */
    public Town() {
        this(KILOMETRE);
    }

    /** Melon town, so many centimetres across. */
    public Town(final double cell) {
        this(cell, new Roads(cell), new Designs().built());
    }

    private Town(final double cell, final Roads roads, final List<Structure> designs) {
        this(cell, roads, designs, new Housing(cell, roads, designs, new Designs().slabs(), SEED).blocks());
    }

    /** Its streets, and its elevated road's ramps and viaduct. */
    public List<Built> roadsBuilt() {
        final List<Built> built = new ArrayList<>(roads.streets());
        built.addAll(roads.elevatedRoad());
        return built;
    }
}
