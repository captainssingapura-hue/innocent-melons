package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * Some of the balls a vehicle's bodywork is filled with, in one ball round them all: where that meets nothing none of
 * them does, and none need be asked about.
 *
 * @param at     where the middle of the ball round them is, in metres, in the frame of the vehicle's middle of mass
 * @param half   how far the box round them reaches each way from there
 * @param reach  how far that ball reaches
 * @param within they themselves, in two lots, each of them the same again; none, where it is one ball
 */
public record Balls(Spot at, Spot half, double reach, List<Balls> within) {

    public Balls {
        within = List.copyOf(within);
    }

    /** One alone. */
    Balls(final Spot at, final double reach) {
        this(at, new Spot(reach, reach, reach), reach, List.of());
    }

    /** All of {@code single}, each one ball, and no fewer than one of them. */
    Balls(final List<Balls> single) {
        this(new Single(single).middle(), new Single(single).half(), new Single(single).reach(), new Single(single)
                .halves());
    }

    /** Where they are, the vehicle being as {@code body} is. */
    Lot lot(final Body body) {
        return new Lot(body.out(at), body.way(new Spot(half.across(), 0, 0)), body.way(new Spot(0, half.up(), 0)), body
                .way(new Spot(0, 0, half.along())), reach);
    }

    /** Single balls being put together. */
    private record Single(List<Balls> balls) {

        /** The two lots they are parted into, where they lie furthest apart. */
        private List<Balls> halves() {
            if (balls.size() == 1) {
                return List.of();
            }
            final Spot span = corner(Math::max).minus(corner(Math::min));
            final double most = Math.max(span.across(), Math.max(span.up(), span.along()));
            final List<Balls> sorted = new ArrayList<>(balls);
            sorted.sort(Comparator.comparingDouble(ball -> most == span.along() ? ball.at().along()
                    : most == span.across() ? ball.at().across() : ball.at().up()));
            final int half = sorted.size() / 2;
            return List.of(new Balls(sorted.subList(0, half)), new Balls(sorted.subList(half, sorted.size())));
        }

        private Spot corner(final DoubleBinaryOperator which) {
            return balls.stream().map(Balls::at).reduce((one, other) -> new Spot(which.applyAsDouble(one.across(),
                    other.across()), which.applyAsDouble(one.up(), other.up()), which.applyAsDouble(one.along(), other
                    .along()))).orElseThrow();
        }

        private Spot middle() {
            return corner(Math::min).plus(corner(Math::max)).times(0.5);
        }

        private Spot half() {
            final double thick = balls.stream().mapToDouble(Balls::reach).max().orElseThrow();
            return corner(Math::max).minus(middle()).plus(new Spot(thick, thick, thick));
        }

        private double reach() {
            final Spot middle = middle();
            return balls.stream().mapToDouble(ball -> ball.at().minus(middle).length() + ball.reach()).max()
                    .orElseThrow();
        }
    }
}
