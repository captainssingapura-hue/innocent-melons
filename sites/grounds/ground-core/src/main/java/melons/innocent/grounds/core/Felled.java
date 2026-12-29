package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * A land's heights with ground cleared of whatever grows: all as it was, but that nothing grows with its foot on
 * ground said to be clear, a ski run cut through a wood say. Which ground is clear is asked each time, so ground
 * cleared later is clear from the next asking on.
 *
 * @param heights the land's heights as they were
 * @param clear   which ground is clear
 */
public record Felled(Heights heights, Clear clear) implements Heights {

    /** Which ground is clear. */
    public interface Clear {

        /** Whether the spot so far across and along, in centimetres, is on clear ground. */
        boolean at(double across, double along);
    }

    @Override
    public double high(final double across, final double along) {
        return heights.high(across, along);
    }

    @Override
    public Ground ofItsRock(final Ground covers) {
        return heights.ofItsRock(covers);
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return heights.cover(high, upward);
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return heights.cover(across, along, high, upward);
    }

    @Override
    public boolean underSnow(final double across, final double along, final double high, final double upward) {
        return heights.underSnow(across, along, high, upward);
    }

    @Override
    public boolean wet(final double across, final double along, final double high, final double upward) {
        return heights.wet(across, along, high, upward);
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return heights.waters(high);
    }

    @Override
    public Optional<Lakes> lakes() {
        return heights.lakes();
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return heights.houses(high);
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return heights.houses(across, along, reach, high);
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
    public Optional<Spot> faces(final double across, final double along) {
        return heights.faces(across, along);
    }

    @Override
    public boolean grows() {
        return heights.grows();
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return standing(heights.grown(high));
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return standing(heights.grown(across, along, reach, high));
    }

    @Override
    public Optional<Woods> woods() {
        return heights.woods().map(woods -> new Rest(this, woods));
    }

    /** What is left of its woods: nothing over clear ground. */
    private record Rest(Felled land, Woods woods) implements Woods {

        @Override
        public double over(final double across, final double along) {
            return land.clear.at(across, along) ? 0 : woods.over(across, along);
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            return land.standing(woods.standing(across, along, reach, high));
        }

        @Override
        public List<Grown> low(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
            return land.standing(woods.low(across, along, reach, high));
        }
    }

    private List<Grown> standing(final List<Grown> all) {
        return all.stream().filter(one -> !clear.at(one.foot().across(), one.foot().along())).toList();
    }
}
