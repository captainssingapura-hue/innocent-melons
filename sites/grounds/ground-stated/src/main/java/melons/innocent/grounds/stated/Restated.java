package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Lakes;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.real.Covering;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.function.Supplier;

/**
 * A land's heights as they are stated otherwise: the same shape, covered as what is stated makes it. What was measured
 * holds wherever nothing stated bears on it: a meadow measured in a wood stays one, and only ground between where a
 * line was and where it is now is made over. What lies under the sea is its bed, and nothing stands or grows there.
 *
 * @param heights the heights as they are of themselves
 * @param base    how high over the sea as it truly stands their nothing is, in metres
 * @param natural where snow, bare ground and trees begin and end of themselves
 * @param stated  what is stated
 * @param sea     where a sea would reach; asked only where one is stated
 * @param snowed  the snow of the month that is stated; asked only where one is
 * @param trees   how its trees look in that month
 */
public record Restated(Heights heights, double base, Covering natural, Stated stated,
                       Supplier<Sea> sea, Snowed snowed, Seasoned trees) implements Heights {

    /** How much upward ground must face for snow to lie on it, for trees to stand, and for anything finer than rock. */
    private static final double SNOW_LIES = 0.62;
    private static final double WOODED = 0.6;
    private static final double GENTLE = 0.62;

    /** Whether the sea, as it is stated, is over ground so {@code high} at a spot, in centimetres. */
    public boolean under(final double across, final double along, final double high) {
        return stated.sea().isPresent() && sea.get().covers(across, along, high, (stated.sea().get() - base) * 100);
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        if (under(across, along, high)) {
            return upward >= GENTLE ? Ground.SCREE : Ground.ROCK;
        }
        final Ground covers = covered(heights.cover(across, along, high, upward), base + high / 100, upward);
        return covers != Ground.FOREST && snowed(across, along, high, upward) ? Ground.SNOW : covers;
    }

    /** Whether the snow of the month lies on the ground, under trees or not. */
    private boolean snowed(final double across, final double along, final double high, final double upward) {
        return stated.month().isPresent() && snowed.covers(heights, across, along, high, upward);
    }

    /** Only where its trees are drawn standing: a wood drawn as its tops alone has no floor to be seen. */
    @Override
    public boolean underSnow(final double across, final double along, final double high, final double upward) {
        return heights.woods().isPresent() && !under(across, along, high) && snowed(across, along, high, upward);
    }

    @Override
    public boolean wet(final double across, final double along, final double high, final double upward) {
        return under(across, along, high) || heights.wet(across, along, high, upward);
    }

    /** How much upward the land faces at a spot. */
    double upward(final double across, final double along) {
        return snowed.facing(heights, across, along).up();
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return heights.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return covered(heights.cover(high, upward), base + high / 100, upward);
    }

    /** What is over ground so many metres over the sea, where of itself {@code was} is. */
    private Ground covered(final Ground was, final double metres, final double upward) {
        final Covering now = stated.lines(natural);
        if (now.equals(natural)) {
            return was;
        }
        if (now.snow() != natural.snow() && metres >= now.snow()) {
            return upward >= SNOW_LIES ? Ground.SNOW : Ground.ROCK;
        }
        final boolean melted = was == Ground.SNOW && now.snow() > natural.snow();
        final boolean wooded = metres < now.trees();
        if (melted) {
            return wooded && upward >= WOODED ? Ground.FOREST : open(metres, now);
        }
        if (was == Ground.FOREST) {
            return wooded || metres >= natural.trees() && now.trees() >= natural.trees() ? was : open(metres, now);
        }
        // only what was over the trees of itself comes under them now, and only what is not bare rock
        if (wooded && metres >= natural.trees() && upward >= WOODED && (was == Ground.GRASS || was == Ground.SCREE)) {
            return Ground.FOREST;
        }
        if (was == Ground.SCREE && metres >= natural.bare() && metres < now.bare()) {
            return Ground.GRASS;
        }
        return was == Ground.GRASS && metres >= now.bare() && metres < natural.bare() ? Ground.SCREE : was;
    }

    /** Ground with no trees or snow on it. */
    private Ground open(final double metres, final Covering now) {
        return metres >= now.bare() ? Ground.SCREE : Ground.GRASS;
    }

    private boolean stays(final Grown one) {
        // what stands under trees goes with them
        return stays(one.foot(), one.sort().tree() || one.sort() == Growing.UNDERGROWTH) && (one.sort().tree()
                || !buried(one.foot()));
    }

    /** Whether what grows at a spot, a tree or something low, grows there still. */
    private boolean stays(final Spot foot, final boolean tree) {
        if (under(foot.across(), foot.along(), foot.up())) {
            return false;
        }
        final double metres = base + foot.up() / 100;
        final Covering now = stated.lines(natural);
        return tree ? now.trees() >= natural.trees() || metres < now.trees() : now.snow() == natural.snow()
                || metres < now.snow();
    }

    /** Whether what grows low at a spot is under the snow of the month. */
    private boolean buried(final Spot foot) {
        return stated.month().isPresent() && snowed(foot.across(), foot.along(), foot.up(), upward(foot.across(), foot
                .along()));
    }

    /** Its woods as many of whose trees stand still, and nothing where none does now. */
    private record Standing(Restated said, Woods woods) implements Woods {

        @Override
        public double over(final double across, final double along) {
            return said.stays(new Spot(across, said.high(across, along), along), true) ? woods.over(across, along) : 0;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            return said.growing(woods.standing(across, along, reach, high));
        }

        @Override
        public List<Grown> low(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
            return said.growing(woods.low(across, along, reach, high));
        }
    }

    @Override
    public Optional<Woods> woods() {
        return stated.shown().contains(Part.GROWTH) ? heights.woods().map(woods -> new Standing(this, woods)) : Optional
                .empty();
    }

    private boolean dry(final Spot foot) {
        return !under(foot.across(), foot.along(), foot.up());
    }

    /** As many of {@code all} as grow still, each as it looks now. */
    public List<Grown> growing(final List<Grown> all) {
        return all.stream().filter(this::stays).map(trees::now).toList();
    }

    /** As many of {@code all} as stand still. */
    public List<Housed> standing(final List<Housed> all) {
        return all.stream().filter(one -> dry(one.foot())).toList();
    }

    /** As much of {@code all} as is not under the sea. */
    public List<Still.Lying> lying(final List<Still.Lying> all) {
        return stated.sea().isEmpty() ? all : all.stream().map(one -> new Still.Lying(one.middle(), one.pieces().stream()
                .filter(piece -> piece.corners().stream().anyMatch(this::dry)).toList())).filter(one -> !one.pieces()
                .isEmpty()).toList();
    }

    @Override
    public double high(final double across, final double along) {
        return heights.high(across, along);
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        return heights.faces(across, along);
    }

    @Override
    public double apart(final double usual) {
        return heights.apart(usual);
    }

    @Override
    public Optional<Double> foot() {
        return heights.foot();
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return lying(heights.waters(high));
    }

    @Override
    public Optional<Lakes> lakes() {
        return heights.lakes();
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return standing(heights.houses(high));
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return standing(heights.houses(across, along, reach, high));
    }

    @Override
    public boolean grows() {
        return stated.shown().contains(Part.GROWTH) && heights.grows();
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return growing(heights.grown(high));
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return growing(heights.grown(across, along, reach, high));
    }
}
