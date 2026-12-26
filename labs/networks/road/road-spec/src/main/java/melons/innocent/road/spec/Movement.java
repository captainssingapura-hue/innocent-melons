package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * A way through a junction: from a lane coming into it to a lane going out.
 *
 * @param from the lane it comes in by
 * @param to   the lane it goes out by
 */
public record Movement(Place from, Place to) implements Scalar {

    /**
     * A lane where it meets a junction.
     *
     * @param mouth by which mouth of it, by name
     * @param lane  which lane there, by name
     */
    public record Place(String mouth, String lane) implements Scalar {

        public Place {
            Measure.INSTANCE.named(mouth, "a mouth");
            Measure.INSTANCE.named(lane, "a lane");
        }
    }

    public Movement {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
    }
}
