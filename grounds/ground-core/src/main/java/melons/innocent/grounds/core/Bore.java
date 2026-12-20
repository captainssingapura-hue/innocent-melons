package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.List;

/**
 * A round void along a line, with the land over it left as it is. It goes on past either end of the line, rounded, into
 * whatever is next to it there. It has no end of its own: what is near one would be taken to be near a wall, and nobody
 * could go through from the one void into the other.
 *
 * @param line its middle, straight from each spot to the next
 * @param wide how far round that it goes
 */
public record Bore(List<Spot> line, double wide) implements Dug {

    private static final double NONE = 1e-9;

    public Bore {
        line = List.copyOf(line);
        if (line.size() < 2 || !(wide > 0)) {
            throw new IllegalArgumentException("a bore is some way long and some way round: " + line + ", " + wide);
        }
    }

    @Override
    public double high(final double across, final double along) {
        return Double.POSITIVE_INFINITY;
    }

    @Override
    public boolean holds(final double across, final double along) {
        final Bounds box = round();
        return across >= box.least().across() && across <= box.most().across() && along >= box.least().along() && along
                <= box.most().along();
    }

    @Override
    public Spot facing(final double across, final double along) {
        return new Spot(0, 1, 0);
    }

    @Override
    public List<Flat> flats() {
        return List.of();
    }

    @Override
    public Bounds round() {
        final Spot all = new Spot(wide, wide, wide);
        return line.stream().map(spot -> new Bounds(spot.minus(all), spot.plus(all))).reduce(Bounds::and).orElseThrow();
    }

    /** More than nothing in it, as far as its side is, and the way there is in from that. */
    @Override
    public Form.Off off(final Spot spot) {
        Spot nearest = line.getFirst();
        for (int k = 0; k + 1 < line.size(); k++) {
            final Spot way = line.get(k + 1).minus(line.get(k));
            final double share = Math.clamp(spot.minus(line.get(k)).dot(way) / way.dot(way), 0, 1);
            final Spot there = line.get(k).plus(way.times(share));
            nearest = there.minus(spot).length() < nearest.minus(spot).length() ? there : nearest;
        }
        final Spot in = nearest.minus(spot);
        return new Form.Off(wide - in.length(), in.length() < NONE ? new Spot(0, 1, 0) : in.unit());
    }

    @Override
    public Bore from(final Spot corner) {
        return new Bore(line.stream().map(spot -> spot.minus(corner)).toList(), wide);
    }
}
