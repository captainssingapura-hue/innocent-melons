package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.List;
import java.util.OptionalDouble;

/**
 * A bed dug in a land and the still water that fills it: the bed as it is, and how high the water stands in it. To
 * the land it is the bed alone, so whoever walks goes down into it as into any hollow; what is drawn of the water is
 * worked out from the two ({@link Still}).
 *
 * @param bed   what is dug
 * @param level how high the water's top is, from the land's height of nothing, in centimetres
 */
public record Pool(Dug bed, double level) implements Dug {

    @Override
    public OptionalDouble stands() {
        return OptionalDouble.of(level);
    }

    @Override
    public double high(final double across, final double along) {
        return bed.high(across, along);
    }

    @Override
    public Spot facing(final double across, final double along) {
        return bed.facing(across, along);
    }

    @Override
    public List<Flat> flats() {
        return bed.flats();
    }

    @Override
    public Bounds round() {
        return bed.round();
    }

    @Override
    public Form.Off off(final Spot spot) {
        return bed.off(spot);
    }

    @Override
    public Dug from(final Spot corner) {
        return new Pool(bed.from(corner), level - corner.up());
    }
}
