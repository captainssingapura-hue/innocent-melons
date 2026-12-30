package melons.innocent.core.free;

import java.util.List;

import melons.innocent.core.collision.Body;
import melons.innocent.core.motion.Spot;

/**
 * What of a thing comes to others.
 *
 * @param fills   its boxes as the core's collision engine has them, about its middle of mass, in centimetres
 * @param feelers the spots of it that feel the land, from its middle of mass, in metres
 */
public record Bulk(Body fills, List<Spot> feelers) {

    public Bulk {
        feelers = List.copyOf(feelers);
    }
}
