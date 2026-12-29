package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * An oblong cut out of a land's heights: the very same land, said from the oblong's own middle, so that what is at a
 * spot of the piece is what is at that spot of the whole, its ground, its cover, its houses and every tree of it. Its
 * heights run on past its edge as the whole's do; what lies or stands on it is only what is within it. A piece may be
 * cut out of a piece.
 *
 * @param whole  the land it is cut out of
 * @param across where its middle is in the whole, in centimetres
 * @param along  where its middle is in the whole
 * @param wide   how wide it is, across
 * @param deep   how deep it is, along
 */
public record CutOut(Heights whole, double across, double along, double wide, double deep) implements Heights {

    @Override
    public double high(final double x, final double z) {
        return whole.high(x + across, z + along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return whole.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return whole.cover(high, upward);
    }

    @Override
    public Ground cover(final double x, final double z, final double high, final double upward) {
        return whole.cover(x + across, z + along, high, upward);
    }

    @Override
    public boolean underSnow(final double x, final double z, final double high, final double upward) {
        return whole.underSnow(x + across, z + along, high, upward);
    }

    @Override
    public boolean wet(final double x, final double z, final double high, final double upward) {
        return whole.wet(x + across, z + along, high, upward);
    }

    @Override
    public double apart(final double usual) {
        return whole.apart(usual);
    }

    @Override
    public Optional<Spot> faces(final double x, final double z) {
        return whole.faces(x + across, z + along);
    }

    /** The whole's waters, of each the pieces all of which are within. */
    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        final List<Still.Lying> within = new ArrayList<>();
        for (final Still.Lying water : whole.waters(outward(high))) {
            final List<Still.Wet> pieces = water.pieces().stream().map(wet -> new Still.Wet(wet.corners().stream().map(
                    this::own).toList(), wet.deep())).filter(wet -> wet.corners().stream().allMatch(this::within))
                    .toList();
            if (!pieces.isEmpty()) {
                within.add(new Still.Lying(pieces.getFirst().corners().getFirst(), pieces));
            }
        }
        return within;
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return houses(whole.houses(outward(high)));
    }

    @Override
    public List<Housed> houses(final double x, final double z, final double reach, final DoubleBinaryOperator high) {
        return houses(whole.houses(x + across, z + along, reach, outward(high)));
    }

    private List<Housed> houses(final List<Housed> all) {
        return all.stream().map(house -> new Housed(own(house.foot()), house.turned(), house.sized(), house.house()))
                .filter(house -> within(house.foot())).toList();
    }

    @Override
    public boolean grows() {
        return whole.grows();
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return grown(whole.grown(outward(high)));
    }

    @Override
    public List<Grown> grown(final double x, final double z, final double reach, final DoubleBinaryOperator high) {
        return grown(whole.grown(x + across, z + along, reach, outward(high)));
    }

    @Override
    public Optional<Woods> woods() {
        return whole.woods().map(woods -> new Within(this, woods));
    }

    /** The whole's woods, as the piece has them. */
    private record Within(CutOut piece, Woods woods) implements Woods {

        @Override
        public double over(final double x, final double z) {
            return woods.over(x + piece.across, z + piece.along);
        }

        @Override
        public List<Grown> standing(final double x, final double z, final double reach,
                                    final DoubleBinaryOperator high) {
            return piece.grown(woods.standing(x + piece.across, z + piece.along, reach, piece.outward(high)));
        }

        @Override
        public List<Grown> low(final double x, final double z, final double reach, final DoubleBinaryOperator high) {
            return piece.grown(woods.low(x + piece.across, z + piece.along, reach, piece.outward(high)));
        }
    }

    private List<Grown> grown(final List<Grown> all) {
        return all.stream().map(one -> new Grown(own(one.foot()), one.up(), one.turned(), one.sized(), one.sort(),
                one.look()))                .filter(one -> within(one.foot())).toList();
    }

    /** What {@code high} says of a spot of the piece, asked of a spot of the whole. */
    private DoubleBinaryOperator outward(final DoubleBinaryOperator high) {
        return (x, z) -> high.applyAsDouble(x - across, z - along);
    }

    /** A spot of the whole as the piece says it. */
    private Spot own(final Spot spot) {
        return new Spot(spot.across() - across, spot.up(), spot.along() - along);
    }

    private boolean within(final Spot spot) {
        return Math.abs(spot.across()) <= wide / 2 && Math.abs(spot.along()) <= deep / 2;
    }
}
