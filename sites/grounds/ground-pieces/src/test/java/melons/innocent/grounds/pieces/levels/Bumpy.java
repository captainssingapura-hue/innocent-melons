package melons.innocent.grounds.pieces.levels;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;

import java.util.Optional;

/** A small land made up for tests: 64 m each way, a point every metre, rolling and rough, in grass, soil and rock. */
record Bumpy() implements Heights {

    Relief land() {
        return new Relief(this, 6_400, 6_400, 3_200, 100);
    }

    @Override
    public double high(final double across, final double along) {
        return 300 * Math.sin(across / 900) * Math.cos(along / 1_300) + 40 * Math.sin(across / 130 + along / 170) + 0.1
                * along;
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return Ground.GRASS;
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return across > 1_050 ? Ground.SOIL : along < -1_730 ? Ground.ROCK : Ground.GRASS;
    }

    @Override
    public Optional<Double> foot() {
        return Optional.of(-2_000.0);
    }
}
