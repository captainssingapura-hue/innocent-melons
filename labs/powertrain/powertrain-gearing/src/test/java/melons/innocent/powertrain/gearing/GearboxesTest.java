package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;
import melons.innocent.powertrain.running.Starter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A car's engine through each kind of gearbox: each changes in its own way, and none stalls it or lets it run away. */
class GearboxesTest {

    private static final double STEP = 1.0 / 120;
    private final Motor motor = new Motor("one", new Pulling(List.of(new Pulling.At(700, 200), new Pulling.At(1_700,
            420), new Pulling.At(5_000, 420), new Pulling.At(6_000, 340))), 700, 6_000, 20, 0.006, 0.2,
            new Starter(380, 200, 15));

    private List<Hauled> run(final Gearboxes box, final Hauled from, final HaulAsked asked, final double brake,
                             final double seconds) {
        final HaulStand stand = new Powertrain(motor, Optional.empty(), box).ahead(new Cart(1_600, 0.33 / box.axles(),
                0.42, 190, 9_500, 16_000, 0.9, brake, 0));
        final List<Hauled> all = new ArrayList<>(List.of(from));
        for (int k = 0; k < Math.round(seconds / STEP); k++) {
            all.add(stand.stepped(all.getLast(), asked, STEP));
        }
        return all;
    }

    private Hauled idling(final Gearboxes box) {
        return run(box, new Hauled(), new HaulAsked(true, 0, 0), 1, 3).getLast();
    }

    private HaulAsked flatOut() {
        return new HaulAsked(true, 1, 0);
    }

    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = {"HEAVY_TEN_SPEED", "TRUCK_TWELVE_SPEED"})
    void itGoesUpGearByGearAndStopsAgain(final Gearboxes box) {
        assertTrue(box.fits(motor));
        final List<Hauled> all = run(box, idling(box), flatOut(), 0, 30);
        for (int k = 1; k < all.size(); k++) {
            final Hauled now = all.get(k);
            final double revs = now.stood().engine().revs();
            assertTrue(revs > 600 && revs < 1.04 * motor.limit(), now + "");
            assertTrue(now.speed() > all.get(k - 1).speed() - 0.02, "it loses its way: " + now);
            assertTrue(now.box().next() - now.box().gear() <= 1, "each gear in turn, the pedal down: " + now);
        }
        assertTrue(all.getLast().kmh() > 180 && all.getLast().box().gear() >= 4, all.getLast() + "");
        final List<Hauled> stops = run(box, all.getLast(), new HaulAsked(true, 0, 0), 0.5, 15);
        stops.forEach(now -> assertTrue(now.stood().engine().revs() > 600, "dragged under its idle: " + now));
        assertEquals(0, stops.getLast().speed());
        assertEquals(1, stops.getLast().box().gear());
        assertTrue(stops.getLast().stood().engine().fires());
    }

    /** How long nothing pushes the car, of one change flat out: through one clutch, some; through the others, none. */
    @Test
    void onlyOneClutchLetsGoToChange() {
        assertEquals(0, unpushed(Gearboxes.DUAL_CLUTCH));
        assertEquals(0, unpushed(Gearboxes.EIGHT_SPEED));
        assertEquals(0, unpushed(Gearboxes.TEN_SPEED));
        final double lets = unpushed(Gearboxes.MANUAL);
        assertTrue(lets > 0.2 && lets < 0.6, "for " + lets + " s");
    }

    private double unpushed(final Gearboxes box) {
        final List<Hauled> all = run(box, idling(box), flatOut(), 0, 12);
        int first = 0;
        while (all.get(first).box().next() < 2) {
            first++;
        }
        return all.subList(first, first + 90).stream().filter(h -> h.pushes() <= 0).count() * STEP;
    }

    /** An automatic's oil pulls at the car as it idles, its brakes let go of; a clutch does not. */
    @Test
    void onlyAnAutomaticCreeps() {
        final HaulAsked nothing = new HaulAsked(true, 0, 0);
        final Hauled creeps = run(Gearboxes.EIGHT_SPEED, idling(Gearboxes.EIGHT_SPEED), nothing, 0, 10).getLast();
        assertTrue(creeps.kmh() > 3 && creeps.kmh() < 14, creeps.kmh() + " km/h");
        assertFalse(creeps.box().locked());
        for (final Gearboxes box : List.of(Gearboxes.DUAL_CLUTCH, Gearboxes.MANUAL)) {
            assertEquals(0, run(box, idling(box), nothing, 0, 5).getLast().speed());
        }
    }

    /** Oil slips until its clutch locks it; then the engine turns as the wheels have it. */
    @Test
    void anAutomaticLocksOnceItIsOnItsWay() {
        final List<Hauled> all = run(Gearboxes.TEN_SPEED, idling(Gearboxes.TEN_SPEED), new HaulAsked(true, 0.4,
                0), 0, 20);
        final Hauled off = all.get(60);
        assertTrue(off.stood().engine().revs() > off.box().turned() + 300, off + "");
        assertTrue(all.getLast().box().locked());
        assertEquals(all.getLast().box().turned(), all.getLast().stood().engine().revs(), 1e-6);
    }

    /** Oil that slips pushes what is behind it harder than it is pushed itself; hardly slipping, as hard. */
    @Test
    void oilPushesHarderTheMoreItSlips() {
        final Converter oil = ((Gears.Automatic) Gearboxes.TEN_SPEED.gears()).converter();
        assertEquals(1.9, oil.passed(2_000, 0).given() / oil.passed(2_000, 0).taken(), 1e-9);
        assertEquals(1, oil.passed(2_000, 1_900).given() / oil.passed(2_000, 1_900).taken(), 1e-9);
    }

    /** It is in the gear it is told, unless that would turn the engine too slowly or too fast. */
    @Test
    void itTakesTheGearItIsTold() {
        for (final Gearboxes box : List.of(Gearboxes.DUAL_CLUTCH, Gearboxes.EIGHT_SPEED, Gearboxes.MANUAL)) {
            final Hauled third = run(box, idling(box), new HaulAsked(true, 0.5, 0, 3), 0, 40).getLast();
            assertEquals(3, third.box().gear());
            assertTrue(third.stood().engine().revs() > 0.9 * motor.limit(), "held up to its limit: " + third);
            final Hauled first = run(box, third, new HaulAsked(true, 0, 0, 1), 0, 2).getLast();
            assertEquals(3, first.box().gear(), "first would turn it too fast");
            assertEquals(1, run(box, first, new HaulAsked(true, 0, 0, 6), 0.5, 15).getLast().box().gear());
        }
    }

    /** What takes too little, or turns too slowly, is not put behind it. */
    @Test
    void eachFitsWhatItCanTake() {
        final Motor strong = new Motor("strong", new Pulling(List.of(new Pulling.At(700, 600), new Pulling.At(6_000,
                600))), 700, 6_000, 30, 0.01, 0.3, new Starter(380, 200, 15));
        assertFalse(Gearboxes.DUAL_CLUTCH.fits(strong) || Gearboxes.EIGHT_SPEED.fits(strong));
        assertTrue(Gearboxes.STRONG_DUAL_CLUTCH.fits(strong) && Gearboxes.STRONG_EIGHT_SPEED.fits(strong)
                && Gearboxes.TEN_SPEED.fits(strong) && Gearboxes.MANUAL.fits(strong));
        assertFalse(Gearboxes.TRUCK_TWELVE_SPEED.fits(strong), "it turns too fast for a truck's");
    }
}
