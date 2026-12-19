package melons.innocent.grounds.walk;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Garden;
import melons.innocent.grounds.core.GardenSize;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Shaping;

import java.util.List;
import java.util.Map;

/**
 * A garden installed on the ride, the base test for whatever stands still, with no card: the shuttle goes to and fro
 * along the ground, the turntable turns on it, and the garden, the very one that stands anywhere else, is set on the
 * turntable and knows nothing of either. Where it is at any moment is the scene's to work out, each from what it
 * stands on.
 */
record Ride(Laid laid, OnTheRide ride) {

    static final String SHUTTLE = OnTheRide.SHUTTLE;
    static final String TABLE = OnTheRide.TABLE;
    static final String GARDEN = "the garden";

    /** The turntable: how far out it reaches, and how thick it is. */
    static final double ROUND = 1_000;
    static final double PLATE = OnTheRide.PLATE;

    /** A garden of 15 m by 10 m, its soil 80 cm deep, in an enclosure, as the garden anywhere is but for its size. */
    Ride() {
        this(new Garden());
    }

    private Ride(final Garden garden) {
        this(new Laid(List.of(new Laid.Stood(garden, garden.existence(GARDEN, Map.of(garden.size(), new GardenSize(
                1_500, 1_000), garden.shaping(), new Shaping(80, 50, garden.usual().mounds()), garden.holding(),
                new Holding.Enclosed(20, 20, 30))), "installed on a turntable that is mounted on a shuttle",
                new Spot(0, 0, 0)))));
    }

    private Ride(final Laid laid) {
        this(laid, new OnTheRide(ROUND, (changes, table, top) -> {
            laid.fits(laid.moves());
            final Laid.Stood garden = laid.stood().getFirst();
            final double foot = -laid.box(garden).least().up();
            return changes.set(GARDEN, laid.umbrella(garden), table, new Frame(new Spot(0, top + foot, 0)));
        }, List.of(new OnTheRide.Shown(new Path(GARDEN), laid.faces(laid.stood().getFirst()))),
                new Told(laid).text()));
    }

    /** What the garden is, in words. */
    private record Told(Laid laid) {

        String text() {
            final Laid.Stood garden = laid.stood().getFirst();
            final Bounds box = laid.box(garden);
            return String.format("a garden of %.0f by %.0f m, %s", (box.most().along() - box.least().along()) / 100,
                    (box.most().across() - box.least().across()) / 100, garden.said());
        }
    }

    /** The garden as it was laid out. */
    Laid.Stood garden() {
        return laid.stood().getFirst();
    }

    /** All of it in one scene: the shuttle on the ground, the turntable on its deck, the garden on the turntable. */
    Scene scene() {
        return ride.scene();
    }

    /** What moves: the shuttle to and fro, resting a while at each end, and the turntable round and round. */
    Map<String, Mover> movers() {
        return ride.movers();
    }
}
