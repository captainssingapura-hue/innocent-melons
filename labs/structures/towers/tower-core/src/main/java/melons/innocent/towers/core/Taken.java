package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * Which of a building's units a tenant fits out: the building leaves whatever it has in each one's front out, for the
 * tenant's own. Every other unit keeps what the building has there, whether nothing is let in it or what is let there
 * does nothing to it. None, unless said.
 *
 * @param units the units, each by its division and storey
 */
public record Taken(List<At> units) implements Scalar {

    public Taken {
        units = List.copyOf(units);
    }

    /** None. */
    public Taken() {
        this(List.of());
    }

    /** A unit: its division of its storey, and its storey, the ground's nothing. */
    public record At(int division, int storey) implements Scalar {
    }

    /** Whether the unit of {@code division} and {@code storey} is among them. */
    public boolean takes(final int division, final int storey) {
        return units.contains(new At(division, storey));
    }
}
