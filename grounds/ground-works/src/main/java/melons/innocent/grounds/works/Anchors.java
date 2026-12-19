package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * A groundwork worked out, in its building's own frame, whose level is the building's foot: its block, as wide and
 * deep as the building and from its foot down to the lowest solid ground under it; and the piers within it, one under
 * each place the building bears, each from the foot down to the solid layer under itself.
 */
public record Anchors(Bounds block, List<Bounds> piers) implements Scalar {

    public Anchors {
        piers = List.copyOf(piers);
    }
}
