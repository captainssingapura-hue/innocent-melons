package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * Something designed as a whole, its own stretch of road with it, put where it is: a real bridge as it stands. Roads
 * run to its gates, as they run to a junction's.
 *
 * @param name   what it is called, its own on its network
 * @param called which it is, by its name in the catalogue that keeps it
 * @param at     where its own road starts, and which way it heads
 */
public record Landmark(String name, String called, Pose at) implements Scalar {

    public Landmark {
        Measure.INSTANCE.named(name, "a landmark");
        Measure.INSTANCE.named(called, "a landmark in its catalogue");
        Objects.requireNonNull(at, "at");
    }
}
