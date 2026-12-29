package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A wood far off is of the colours of the trees that stand in it. */
class WoodShadesTest {

    /** Level and all a wood: conifers west of its middle line and pale broadleaves east of it, or none it knows of. */
    private record Halves(boolean known, boolean snowed) implements Heights, Woods {

        private static final double APART = 1_000;

        @Override
        public double high(final double across, final double along) {
            return 5_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.FOREST;
        }

        @Override
        public Ground beneath(final double across, final double along, final double high, final double upward) {
            return snowed ? Ground.SNOW : Ground.FOREST;
        }

        @Override
        public Optional<Woods> woods() {
            return known ? Optional.of(this) : Optional.empty();
        }

        @Override
        public double over(final double across, final double along) {
            return 1_500;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            final List<Grown> near = new ArrayList<>();
            for (double x = Math.ceil((across - reach) / APART) * APART; x <= across + reach; x += APART) {
                for (double z = Math.ceil((along - reach) / APART) * APART; z <= along + reach; z += APART) {
                    near.add(new Grown(new Spot(x, 5_000, z), new Spot(0, 1, 0), 0, 1, x < 0 ? Growing.CONIFER
                            : Growing.PALE_BROADLEAF));
                }
            }
            return near;
        }
    }

    private GroundPainted painted(final boolean known) {
        return new GroundPainted(new Relief(new Halves(known, false), 400_000, 200_000, 100_000, 3_125));
    }

    private Layers picture(final boolean known) {
        try (ExecutorService workers = Executors.newFixedThreadPool(4)) {
            return painted(known).painted(workers).join();
        }
    }

    /** The mean colour of a picture over a square of the land a kilometre wide. */
    private Vec3 mean(final Layers picture, final double across) {
        Vec3 sum = new Vec3(0, 0, 0);
        for (int at = 0; at < 4_096; at++) {
            final Vec3 on = painted(true).on(new Spot(across + (at % 64 - 31.5) * 1_500, 0, (at / 64 - 31.5) * 1_500));
            final double[] there = picture.at(0, on.x(), on.y());
            sum = sum.plus(new Vec3(there[0], there[1], there[2]).times(1.0 / 4_096));
        }
        return sum;
    }

    private void same(final Vec3 one, final Vec3 other) {
        assertEquals(0, one.minus(other).length(), 0.02, one + " beside " + other);
    }

    @Test
    void aPictureOfItIsOfTheColoursOfItsTreesOnTheWhole() {
        final Vec3 floor = new GroundShades(painted(true).step()).floor();
        final WoodShades woods = new WoodShades(painted(true).land(), floor, painted(true).step());
        final Layers picture = picture(true);
        final Vec3 dark = woods.mean(new Spot(-125_000, 0, 0)).orElseThrow();
        final Vec3 pale = woods.mean(new Spot(125_000, 0, 0)).orElseThrow();

        same(dark, mean(picture, -125_000));
        same(pale, mean(picture, 125_000));
        assertTrue(pale.y() > dark.y() + 0.05 && pale.x() > dark.x() + 0.05, pale + " beside " + dark);
    }

    @Test
    void withSnowOnItsFloorItIsAsMuchLighterAsItsFloorIsSeen() {
        final GroundPainted under = new GroundPainted(new Relief(new Halves(true, true), 400_000, 200_000, 100_000,
                3_125));
        final Vec3 snow = new GroundShades(under.step()).colour(Ground.SNOW);
        try (ExecutorService workers = Executors.newFixedThreadPool(4)) {
            final WoodShades woods = new WoodShades(under.land(), new Vec3(0, 0, 0), under.step()).snowed(snow);
            same(woods.mean(new Spot(-125_000, 0, 0)).orElseThrow(), mean(under.painted(workers).join(), -125_000));
        }
        assertTrue(snow.y() > 0.5, "snow is light: " + snow);
    }

    @Test
    void whereItsTreesAreNotKnownItIsOfTheGroundsOwn() {
        same(new GroundShades(painted(false).step()).colour(Ground.FOREST), mean(picture(false), 125_000));
    }

    @Test
    void itIsTheSamePictureEveryTimeWhoeverPaintsWhichPart() {
        assertEquals(picture(true).points(0), picture(true).points(0));
    }

    @Test
    void howFineThePictureIsDoesNotMoveWhereItIsWorn() {
        assertEquals(781.25, painted(true).patches());
        assertEquals(390.625, painted(true).step());
    }
}
