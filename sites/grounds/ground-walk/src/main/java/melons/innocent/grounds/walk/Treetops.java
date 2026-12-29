package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Woods;

import java.util.Optional;

/**
 * A land as it is seen from so far off that no tree of it is told from another: as high as the tops of its trees where
 * its woods stand, and the ground elsewhere. It is covered as the ground under it is; only the picture has it, and
 * whoever goes about on the land is on the ground.
 *
 * @param land   the land's own heights
 * @param stands what stands on it
 */
record Treetops(Heights land, Woods stands) implements Heights {

    /**
     * How much of a wood's height it is seen to have from far off: its height is that of its tallest trees, and what
     * is seen is every crown, with the gaps between. An estimate.
     */
    static final double SEEN = 0.8;

    @Override
    public double high(final double across, final double along) {
        return land.high(across, along) + SEEN * stands.over(across, along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return land.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return land.cover(high, upward);
    }

    /** What covers the ground there, by how the ground itself lies: the side of a wood is no cliff. */
    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return land.cover(across, along, land.high(across, along), upward(across, along, upward));
    }

    @Override
    public boolean underSnow(final double across, final double along, final double high, final double upward) {
        return land.underSnow(across, along, land.high(across, along), upward(across, along, upward));
    }

    @Override
    public boolean wet(final double across, final double along, final double high, final double upward) {
        return land.wet(across, along, land.high(across, along), upward(across, along, upward));
    }

    /** How much upward the ground itself faces there; {@code unsaid}, where it does not say. */
    private double upward(final double across, final double along, final double unsaid) {
        return land.faces(across, along).map(Spot::up).orElse(unsaid);
    }

    @Override
    public double apart(final double usual) {
        return land.apart(usual);
    }

    @Override
    public Optional<Double> foot() {
        return land.foot();
    }
}
