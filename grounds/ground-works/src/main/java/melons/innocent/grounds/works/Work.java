package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Pad;

import java.util.List;

/**
 * A groundwork as whoever asks about a spot has it, in the land's frame. It does two kinds of thing: it alters the
 * terrain, digging it out or banking it up, and it installs things of its own, piers and walls. To whoever asks, a spot
 * is dug out, or something of the groundwork's, or no business of it. It answers without asking the terrain.
 *
 * @param name    what it is called
 * @param cut     what it digs out: all that is over a floor and the sides about it
 * @param put     whatever it has there: the earth it banks up and the things it installs
 */
public record Work(String name, Pad cut, List<Bounds> put) implements Scalar {

    public Work {
        put = List.copyOf(put);
    }

    /** What it does at a spot: what it has there comes before what it digs out. */
    public Does at(final Spot spot) {
        for (final Bounds one : put) {
            if (within(one, spot)) {
                return Does.ADDS;
            }
        }
        return cut.holds(spot.across(), spot.along()) && spot.up() > cut.high(spot
                .across(), spot.along()) ? Does.REMOVES : Does.NOTHING;
    }

    private boolean within(final Bounds box, final Spot spot) {
        return spot.across() >= box.least().across() && spot.across() <= box.most().across() && spot.up() >= box.least()
                .up() && spot.up() <= box.most().up() && spot.along() >= box.least().along() && spot.along() <= box
                        .most().along();
    }
}
