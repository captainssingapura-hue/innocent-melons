package melons.innocent.core.wing;

import java.util.ArrayList;
import java.util.List;

import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A plain wing of 12 metres and a tail behind it, in strips. */
class WingsTest {

    private static final Levers NONE = new Levers(0, 0, 0, 0);
    private final Foil foil = new Foil(6, Math.toRadians(-3), Math.toRadians(18), 0.009, 0);
    private final Wings wings = new Wings(strips());

    private List<Strip> strips() {
        final List<Strip> all = new ArrayList<>();
        for (int k = 0; k < 12; k++) {
            final double out = k - 5.5;
            all.add(new Strip(new Spot(out, 0, 0), new Spot(0, 1, 0), new Spot(0, 0, 1), 1.5, 1.5, foil, 0.04, false,
                    Math.abs(out) > 3 ? new Hinged(Hinged.By.ROLL, 0.15, 0.15) : new Hinged(Hinged.By.FLAPS, 0.3, 0),
                    -1));
        }
        for (int k = -1; k < 2; k++) {
            all.add(new Strip(new Spot(k, 0, -6), new Spot(0, 1, 0), new Spot(0, 0, 1), 1, 1, foil, 0.08, true,
                    new Hinged(Hinged.By.PITCH, 0.2, 0.3), 0));
        }
        return all;
    }

    private Wings.Does does(final Spot goes, final Spot spins, final Levers levers, final double wash) {
        return wings.does(new Flow(goes, spins, 1.2, List.of(wash), 1), levers);
    }

    private Wings.Does does(final Spot spins, final Levers levers) {
        return does(new Spot(0, -2, 40), spins, levers, 0);
    }

    @Test
    void itLiftsAndIsHeldBackAndTurnsNeitherWay() {
        final Wings.Does level = does(new Spot(0, 0, 0), NONE);
        assertTrue(level.pushed().up() > 8_000, () -> "lifts " + level.pushed());
        assertTrue(level.pushed().dot(new Spot(0, -2, 40)) < 0, "and held back");
        assertEquals(0, level.pushed().across(), 1e-6);
        assertEquals(0, level.turned().along(), 1e-6);
    }

    @Test
    void rollingDiesDownOfItself() {
        // its right wing going down is held back, and so is its left
        final Spot right = new Spot(0, 0, -0.5);
        assertTrue(does(right, NONE).turned().along() > 1_000);
        assertTrue(does(right.times(-1), NONE).turned().along() < -1_000);
    }

    @Test
    void rolledOneWayItFirstTurnsTheOther() {
        final Spot turned = does(new Spot(0, 0, 0), new Levers(0, 1, 0, 0)).turned();
        assertTrue(turned.along() < -5_000, () -> "to the right: " + turned);
        // about what stands square to the way it goes
        assertTrue(turned.dot(new Spot(0, 40, 2).unit()) < -500, () -> "its nose to the left: " + turned);
    }

    @Test
    void theStickBackItsNoseComesUpAndMoreSoInTheWashOfAPropeller() {
        final double level = does(new Spot(0, 0, 0), NONE).turned().across();
        final Levers back = new Levers(1, 0, 0, 0);
        assertTrue(does(new Spot(0, 0, 0), back).turned().across() < level - 3_000);
        final Spot standing = new Spot(0, 0, 0);
        assertEquals(0, does(standing, standing, back, 0).turned().across(), 1e-9);
        assertTrue(does(standing, standing, back, 20).turned().across() < -500, "though it stands");
    }

    @Test
    void turnedAboutSlowlyTheInnerWingStallsFirstAndDrops() {
        // to the right, close to where all of it would stall
        final Spot goes = new Spot(0, -6.6, 21);
        final Wings.Does straight = does(goes, new Spot(0, 0, 0), NONE, 0);
        final Wings.Does turning = does(goes, new Spot(0, 0.9, 0), NONE, 0);
        assertEquals(0, straight.turned().along(), 1e-6);
        assertTrue(turning.turned().along() < -2_000, () -> "its right wing: " + turning.turned());
    }

    /** The whole of it turned as its hinge would be: its nose brought up for the stick back, down for it forward. */
    @Test
    void aTailThatTurnsAsAWholeTurnsItsNoseAsItsStickDoes() {
        final Wings tailed = new Wings(strips().stream().map(strip -> new Strip(strip.at(), strip.faces(), strip
                .ahead(), strip.area(), strip.chord(), strip.foil(), strip.ends(), strip.behind(), strip.hinged(), strip
                        .washed(), strip.behind() ? 0.1 : 0, false)).toList());
        final Flow flow = new Flow(new Spot(0, 0, 40), new Spot(0, 0, 0), 1.225, List.of(0.0), 1);
        final double none = tailed.does(flow, NONE).turned().across();
        // positive about that way is its nose down
        assertTrue(tailed.does(flow, new Levers(0, 0, 0, 0, 1)).turned().across() < none);
        assertTrue(tailed.does(flow, new Levers(0, 0, 0, 0, -1)).turned().across() > none);
        assertEquals(none, wings.does(flow, new Levers(0, 0, 0, 0, 1)).turned().across(), 1e-6);
    }

    @Test
    void whatSpoilsItsLiftOpenItLiftsLessAndIsHeldBackMore() {
        final Wings spoiled = new Wings(strips().stream().map(strip -> new Strip(strip.at(), strip.faces(), strip
                .ahead(), strip.area(), strip.chord(), strip.foil(), strip.ends(), strip.behind(), strip.hinged(), strip
                        .washed(), 0, !strip.behind())).toList());
        final Flow flow = new Flow(new Spot(0, -2, 40), new Spot(0, 0, 0), 1.225, List.of(0.0), 1);
        final Levers open = new Levers(0, 0, 0, 0, 0, 1);
        final Spot shut = spoiled.does(flow, NONE).pushed();
        final Spot spoils = spoiled.does(flow, open).pushed();
        assertTrue(spoils.up() < shut.up() / 2, () -> shut + " to " + spoils);
        assertTrue(spoils.along() < shut.along() - 500, () -> shut + " to " + spoils);
        assertEquals(shut.up(), wings.does(flow, open).pushed().up(), 1e-6);
    }
}
