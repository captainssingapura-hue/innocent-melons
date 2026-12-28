package melons.innocent.core.collision;

import java.util.List;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

/**
 * What a thing that goes about fills, as whatever it runs into finds it: a few boxes in its own frame, a car's lower
 * body and its cabin. In centimetres.
 *
 * @param boxes the boxes, one at least
 */
public record Body(List<Bounds> boxes) {

    public Body {
        boxes = List.copyOf(boxes);
        if (boxes.isEmpty()) {
            throw new IllegalArgumentException("a body fills some room");
        }
    }

    /** The one box round all of it. */
    public Bounds round() {
        return boxes.stream().reduce(Bounds::and).orElseThrow();
    }

    /** How far the furthest of it is from its frame's middle. */
    double reaches() {
        final Bounds round = round();
        return new Spot(Math.max(-round.least().across(), round.most().across()), Math.max(-round.least().up(), round
                .most().up()), Math.max(-round.least().along(), round.most().along())).length();
    }
}
