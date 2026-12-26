package melons.innocent.demos.town;

import melons.innocent.demos.village.Built;

import java.util.List;
import java.util.stream.Stream;

/**
 * Melon town: a kilometre and more of a high-rise town, the first cell of the stress world. City streets in an even
 * grid, every building there is, once, each on a block of its own or a few small ones together, blocks of flats where
 * there is room, and a park with the spiral ramps in its middle ({@link Everything}); or, as it was first, flats
 * alone between a few long streets ({@link Flats}). All that is drawn is made from this one description, the same
 * every time for the same seed. Its middle is the world's.
 *
 * @param roads   its roads
 * @param designs each design of its buildings, built once
 * @param housing its buildings
 * @param paving  what else its ground is laid with
 */
public record Town(Network roads, List<Design> designs, List<Housing.Block> housing, List<Paving.Laid> paving) {

    /** Melon town with every building there is. */
    public Town() {
        this(new Everything());
    }

    /** The town {@code estate} is laid out as. */
    Town(final Estate estate) {
        this(estate.town());
    }

    private Town(final Town town) {
        this(town.roads, town.designs, town.housing, town.paving);
    }

    /** How far across it is, in centimetres. */
    public double cell() {
        return roads.cell();
    }

    /** Every road of it and all else that is laid on its ground, as built. */
    public List<Built> laidOut() {
        return Stream.concat(roads.ways().stream().map(Roads.Way::built), paving.stream().map(Paving.Laid::built))
                .toList();
    }
}
