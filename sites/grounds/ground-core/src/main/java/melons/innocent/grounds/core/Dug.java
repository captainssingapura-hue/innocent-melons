package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.List;
import java.util.OptionalDouble;

/**
 * A void in a land, as whoever makes it has stated it: dug, so that all that is over some flat pieces is gone as far as
 * those go; or bored, so that the land's top is as it was. Where the land is lower already it is as it was. It is the
 * same shape whoever asks, and knows nothing of the land.
 */
public interface Dug extends Scalar {

    /** How high still water stands in it, where it holds any: none, unless it says so. */
    default OptionalDouble stands() {
        return OptionalDouble.empty();
    }

    /** Whether a spot is in it. */
    default boolean gone(final Spot spot) {
        return holds(spot.across(), spot.along()) && off(spot).far() > 0;
    }

    /** How high nothing is left over at a spot; no end of height, beyond it, or where the land's top is as it was. */
    double high(double across, double along);

    /** Which way what is left faces at a spot of it. */
    Spot facing(double across, double along);

    /** What is left of the land's top, as flat pieces beside each other, none over another. */
    List<Flat> flats();

    /** The box round them. */
    Bounds round();

    /** How far off what is left a spot is that is over or under it; less than nothing, under. */
    Form.Off off(Spot spot);

    /** It as far as what is over or under {@code box} goes, for whoever asks it much of one place. */
    default Dug within(final Bounds box) {
        return this;
    }

    /** The same from {@code corner}. */
    Dug from(Spot corner);

    /** Whether a spot is over or under any of it. */
    default boolean holds(final double across, final double along) {
        return high(across, along) < Double.POSITIVE_INFINITY;
    }

    /** Whether any of it is over or under {@code box}. */
    default boolean over(final Bounds box) {
        final Bounds round = round();
        return box.least().across() <= round.most().across() && box.most().across() >= round.least().across() && box
                .least().along() <= round.most().along() && box.most().along() >= round.least().along();
    }
}
