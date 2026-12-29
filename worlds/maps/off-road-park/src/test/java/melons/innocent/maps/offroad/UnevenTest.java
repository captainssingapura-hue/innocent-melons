package melons.innocent.maps.offroad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Stretch;
import org.junit.jupiter.api.Test;

/** What is uneven on the park's field: each as high, as deep and as wide as it is marked. In centimetres. */
class UnevenTest {

    private final ParkLand land = new ParkLand();
    private final Relief relief = land.relief();
    private final List<Piece> all = land.pieces().all();
    private final double field = -land.datum();

    private double over(final double across, final double along) {
        return land.high(across, along) - field;
    }

    /** Whether something of what is built is at a spot, so high over the field. */
    private boolean solid(final Stretch built, final double across, final double high, final double along) {
        final Spot at = new Spot(across, field + high, along).minus(built.banked().at());
        for (final Umbrella.Fitted one : built.banked().solid().lengths()) {
            if (one.umbrella().form().orElseThrow().off(one.stands().inward(at)).far() < 0) {
                return true;
            }
        }
        return false;
    }

    @Test
    void aHumpIsAsHighAsItIsMarkedAndLevelGroundAtItsFoot() {
        for (final Piece piece : all) {
            if (piece instanceof Hump hump) {
                for (double x = hump.middle() - 6; x <= hump.middle() + 6; x += 3) {
                    assertEquals(hump.centimetres(), over(x * 100, hump.along() * 100), 1e-6, hump.called());
                    assertEquals(0, over(x * 100, (hump.along() - 2.5) * 100), 1e-6, hump.called());
                    assertEquals(0, over(x * 100, (hump.along() + 2.5) * 100), 1e-6, hump.called());
                }
            }
        }
    }

    @Test
    void whereATwistIsHighOnTheLeftItIsLowOnTheRightAndTheOtherWayRoundHalfAHumpOn() {
        for (final Piece piece : all) {
            if (piece instanceof Twist twist) {
                for (double z = twist.south() + 5; z < twist.south() + 30; z += 5) {
                    final double left = (twist.middle() - 2) * 100;
                    final double right = (twist.middle() + 2) * 100;
                    assertEquals(0, over(left, z * 100), 1e-6, twist.called());
                    assertEquals(twist.centimetres(), over(right, z * 100), 1e-6, twist.called());
                    assertEquals(twist.centimetres(), over(left, (z + 2.5) * 100), 1e-6, twist.called());
                    assertEquals(0, over(right, (z + 2.5) * 100), 1e-6, twist.called());
                }
            }
        }
    }

    @Test
    void aKerbIsSquareToItsVeryEdgeAndAsHighAsItIsMarked() {
        for (final Piece piece : all) {
            if (piece instanceof Kerb kerb) {
                final Stretch built = kerb.on(relief);
                final double x = kerb.middle() * 100;
                final double south = kerb.plot().south() * 100;
                assertTrue(solid(built, x, kerb.centimetres() - 0.1, south + 0.1), kerb.called());
                assertFalse(solid(built, x, kerb.centimetres() + 0.1, south + 0.1), kerb.called());
                assertFalse(solid(built, x, 1, south - 0.1), kerb.called());
                assertTrue(solid(built, x, -20, south + 0.1), "founded under the ground");
            }
        }
    }

    @Test
    void theBumpsAreTwoMetresApartWithLevelGroundBetweenThem() {
        final Bumps bumps = all.stream().filter(Bumps.class::isInstance).map(Bumps.class::cast).findFirst()
                .orElseThrow();
        final Stretch built = bumps.on(relief);
        final double x = bumps.middle() * 100;
        for (int one = 0; one < Bumps.MANY; one++) {
            final double at = (bumps.plot().south() + (one + 0.5) * Bumps.NEXT) * 100;
            assertTrue(solid(built, x, Bumps.TALL - 0.1, at), "bump " + one);
            assertFalse(solid(built, x, Bumps.TALL + 0.1, at), "bump " + one);
            assertFalse(solid(built, x, 0.5, at + 100), "after bump " + one);
        }
    }

    @Test
    void aDitchIsAsWideAtTheTopAsItIsMarkedAndAsDeepDownToItsGravel() {
        for (final Piece piece : all) {
            if (piece instanceof Ditch ditch) {
                final Stretch built = ditch.on(relief);
                final Dug dug = built.dug().getFirst();
                final double x = ditch.middle() * 100;
                final double z = ditch.along() * 100;
                final double half = ditch.decimetres() * 5;
                for (final int way : new int[] {-1, 1}) {
                    assertTrue(dug.high(x, z + way * (half - 0.1)) < field, ditch.called());
                    assertTrue(dug.high(x, z + way * (half + 0.1)) > field, ditch.called());
                }
                assertTrue(dug.high(x, z) < field - ditch.deep(), "dug deeper than its gravel's top");
                assertTrue(solid(built, x, -ditch.deep() - 0.1, z), ditch.called());
                assertFalse(solid(built, x, -ditch.deep() + 0.1, z), ditch.called());
            }
        }
    }

    @Test
    void whereItIsDugTheGroundIsBareAndGrassBesideIt() {
        assertEquals(Ground.SOIL, land.cover(-19_000, 0, field - 20, 0.6));
        assertEquals(Ground.GRASS, land.cover(-19_000, 0, field, 1));
    }

    @Test
    void thereAreHumpsTwistsDitchesKerbsAndBumps() {
        final List<String> called = all.stream().map(Piece::called).toList();
        assertTrue(called.containsAll(List.of("Hump 10 cm", "Hump 80 cm", "Twist 50 cm", "Ditch 0.5 m", "Ditch 2.0 m",
                "Kerb 30 cm", "Bumps 10 cm")), called.toString());
        assertEquals(land.laid().size(), all.stream().filter(piece -> piece instanceof Kerb || piece instanceof Ditch
                || piece instanceof Bumps).count());
    }
}
