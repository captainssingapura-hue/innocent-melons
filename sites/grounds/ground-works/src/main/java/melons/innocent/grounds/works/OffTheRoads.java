package melons.innocent.grounds.works;

import java.util.List;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.While;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.HouseFormed;

/**
 * The stand-in houses of a land that no road is laid through. A land's own map knows only that houses are thereabouts,
 * and nothing of the roads laid on it since; a house in the middle of one is wrong, and in the way.
 *
 * @param stretches what is laid along the land
 */
record OffTheRoads(List<Stretch> stretches) {

    /** How far over a house's floor, and under it, a road has to be to be over it or under it, in centimetres. */
    private static final double UNDER = 100;

    /** Those of {@code land}. */
    List<Housed> of(final Relief land) {
        final List<Housed> all = land.heights().map(heights -> heights.houses(land::high)).orElse(List.of());
        if (all.isEmpty() || stretches.isEmpty()) {
            return all;
        }
        final Index roads = new Index();
        for (final Stretch one : stretches) {
            for (final Stretch.Laid laid : one.laid()) {
                final Frame at = new Frame(laid.body().at());
                int piece = 0;
                for (final Umbrella.Fitted length : laid.body().solid().lengths()) {
                    roads.entered(laid.name() + " " + piece++, at.outward(length.round()));
                }
                for (final Umbrella.Fitted barrier : laid.body().solid().barring()) {
                    roads.entered(laid.name() + " " + piece++, at.outward(barrier.round()));
                }
            }
        }
        return all.stream().filter(house -> roads.within(box(house), new While()).isEmpty()).toList();
    }

    /** The upright box round the walls of {@code house} over the ground. */
    private Bounds box(final Housed house) {
        final HouseFormed formed = new HouseFormed(house.sort());
        final Spot half = new Spot(formed.wide() / 2, 0, formed.deep() / 2).times(house.sized());
        return new Place(new Bounds(new Spot(-half.across(), -UNDER, -half.along()), new Spot(half.across(), formed
                .ridge() * house.sized(), half.along())), new Frame(house.foot(), house.turned())).round();
    }
}
