package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * Where on a tower a trim is: along the top of a side, or up a corner at one end of a side that runs across the tower,
 * its near end or its far one. Its own frame is its side's: across from the side's near end, up from the ground.
 */
public record TrimAt(Part part, Side side, boolean far) implements Scalar {

    /** What a trim is of a tower. */
    public enum Part { TOP, CORNER }

    /** Every place a tower has a trim. */
    public List<TrimAt> every() {
        final List<TrimAt> every = new ArrayList<>();
        for (final Side each : Side.values()) {
            every.add(new TrimAt(Part.TOP, each, false));
            if (each.across()) {
                every.add(new TrimAt(Part.CORNER, each, false));
                every.add(new TrimAt(Part.CORNER, each, true));
            }
        }
        return every;
    }

    /** Where it lies in the tower of {@code skeleton}. */
    public Seat seat(final Skeleton skeleton) {
        return new Seat(side, side.across() ? -skeleton.wide() : -skeleton.deep(), 0,
                side.across() ? skeleton.deep() : skeleton.wide());
    }

    /** The place that {@code name} says. */
    public TrimAt named(final String name) {
        final String[] said = name.split(" ");
        return new TrimAt(Part.valueOf(said[0].toUpperCase()), Side.valueOf(said[1].toUpperCase()),
                said.length > 2 && said[2].equals("far"));
    }

    @Override
    public String toString() {
        return part.name().toLowerCase() + " " + side.name().toLowerCase() + (part == Part.TOP ? ""
                : far ? " far" : " near");
    }
}
