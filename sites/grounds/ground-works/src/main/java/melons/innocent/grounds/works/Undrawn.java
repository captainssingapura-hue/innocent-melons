package melons.innocent.grounds.works;

import melons.innocent.core.faces.Covers;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;

import java.util.List;
import java.util.stream.Stream;

/**
 * Where the earth of what is laid along a base is in the open and is not drawn: whoever comes there is met by nothing
 * they can see. For whoever checks a map; there is to be none.
 */
public record Undrawn(Composed composed) {

    /** How far over the land earth is to be, to be in the open, in centimetres. */
    private static final double OPEN = 2;

    /** Each place there is, among a few of every flat piece of its earth. */
    public List<String> all() {
        return composed.stretches().parallelStream().flatMap(this::of).toList();
    }

    private Stream<String> of(final Stretch one) {
        final Covers covers = new Covers(one.banked().faces());
        final Relief land = composed.sited().relief();
        return one.earth().stream().flatMap(this::some).filter(spot -> spot.up() - ground(land, spot) > OPEN && covers
                .at(spot.minus(one.banked().at())).isEmpty()).map(spot -> one.name() + " at " + spot + ", " + (spot.up()
                        - ground(land, spot)) + " over the land");
    }

    /** How high the land is there as it is drawn, with all that is dug in it. */
    private double ground(final Relief land, final Spot spot) {
        return Math.min(land.made(spot.across(), spot.along()), land.high(spot.across(), spot.along()));
    }

    /** The middle of a piece, and a spot toward each of its corners. */
    private Stream<Spot> some(final Flat flat) {
        final Spot middle = flat.corners().stream().reduce(Spot::plus).orElseThrow().times(1.0 / flat.corners().size());
        return Stream.concat(Stream.of(middle), flat.corners().stream().map(corner -> middle.plus(corner.minus(middle)
                .times(0.8))));
    }
}
