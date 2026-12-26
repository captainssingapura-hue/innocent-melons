package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.DoubleBinaryOperator;

/**
 * A made-up land that rises and falls some metres every hundred or so: a wood over everything west of its middle line,
 * a tree to each ten metres a little off its square's middle, with a glade in it thirty metres each way; and to the
 * east of that grass with nothing on it.
 *
 * @param seed what the trees' chances come of
 * @param lift how much higher than usual it all is, in centimetres
 */
record Copse(long seed, double lift) implements Heights {

    private static final double APART = 1_000;

    Copse() {
        this(7, 0);
    }

    @Override
    public double high(final double across, final double along) {
        return 6_000 + lift + 600 * Math.sin(across / 3_100) * Math.cos(along / 2_700) + 0.05 * across;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return Ground.GRASS;
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return wooded(across, along) ? Ground.FOREST : Ground.GRASS;
    }

    private boolean wooded(final double across, final double along) {
        return across < 0 && !(across > -14_000 && across < -11_000 && along > 11_000 && along < 14_000);
    }

    @Override
    public boolean grows() {
        return true;
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return grown(0, 0, 100_000, high);
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        final List<Grown> near = new ArrayList<>();
        for (long column = square(across - reach); column <= square(across + reach); column++) {
            for (long row = square(along - reach); row <= square(along + reach); row++) {
                final Random chance = new Random(seed * 31 + column * 7_919 + row * 104_729);
                final double x = (column + 0.5) * APART + chance.nextDouble(-300, 300);
                final double z = (row + 0.5) * APART + chance.nextDouble(-300, 300);
                if (Math.max(Math.abs(x - across), Math.abs(z - along)) <= reach && Math.max(Math.abs(x), Math.abs(z))
                        < 100_000 && wooded((column + 0.5) * APART, (row + 0.5) * APART)) {
                    final double sort = chance.nextDouble();
                    near.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), chance.nextDouble(
                            360), chance.nextDouble(0.75, 1.3), sort < 0.2 ? Growing.CONIFER : sort < 0.5 ? Growing
                                    .PALE_BROADLEAF : Growing.BROADLEAF));
                }
            }
        }
        return near;
    }

    private long square(final double at) {
        return (long) Math.floor(at / APART);
    }
}
