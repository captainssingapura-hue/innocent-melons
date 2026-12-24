package melons.innocent.rack.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * The rack's bed, as figures, in centimetres: an iron floor with slots all along it, as many on each side of its middle
 * and all as far apart, which what stands on it is bolted into.
 *
 * @param wide    how wide it is
 * @param length  how long
 * @param high    how high its top is over the floor
 * @param slots   how many slots each side has
 * @param between how far apart they are; the first is as far from the middle
 */
public record Bed(double wide, double length, double high, int slots, double between) {

    /** How far a slot must be inside whatever is bolted down on it, and inside the bed. */
    private static final double EDGE = 4;

    public Bed {
        if (!(length > 0 && high > 0 && slots >= 2 && between > 0 && slots * between + EDGE <= wide / 2)) {
            throw new IllegalArgumentException("a bed as wide as its slots need: " + wide + " for " + slots + " of "
                    + between + " each side");
        }
    }

    /** How far out each slot on the right is, the nearest the middle first. */
    public List<Double> slotsOut() {
        final List<Double> out = new ArrayList<>();
        for (int k = 1; k <= slots; k++) {
            out.add(k * between);
        }
        return out;
    }

    /** The slots on the right that something {@code across} wide can be bolted into, its middle {@code out}. */
    public List<Double> under(final double out, final double across) {
        return slotsOut().stream().filter(s -> Math.abs(s - out) <= across / 2 - EDGE).toList();
    }
}
