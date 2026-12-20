package melons.innocent.grounds.works;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Plain;
import melons.innocent.grounds.core.Dug;

import java.util.List;
import java.util.Optional;

/**
 * A groundwork as whoever asks about a spot has it, in the land's frame. It does two kinds of thing: it alters the
 * terrain, digging it out or banking it up, and it installs things of its own, piers and walls. To whoever asks, a spot
 * is dug out, or something of the groundwork's, or no business of it. It answers without asking the terrain.
 *
 * @param name what it is called
 * @param cut  what it digs out; nothing, where it only stands on the land
 * @param put  whatever it has there, each a solid: the earth it banks up and the things it installs
 */
public record Work(String name, Optional<Dug> cut, List<Plain> put) implements Scalar {

    public Work {
        put = List.copyOf(put);
    }

    public Work(final String name, final Dug cut, final List<Plain> put) {
        this(name, Optional.of(cut), put);
    }

    /** What it does at a spot: what it has there comes before what it digs out. */
    public Does at(final Spot spot) {
        for (final Plain one : put) {
            if (one.form().orElseThrow().off(spot).far() <= 0) {
                return Does.ADDS;
            }
        }
        return cut.filter(one -> one.gone(spot)).isPresent() ? Does.REMOVES : Does.NOTHING;
    }
}
