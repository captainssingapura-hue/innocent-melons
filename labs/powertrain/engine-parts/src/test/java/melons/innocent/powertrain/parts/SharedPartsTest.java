package melons.innocent.powertrain.parts;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An engine's parts, each of one kind and made to its figures: a car's and a truck's of the same class, both closed and
 * neither inside out, one as much heavier as it is bigger; a rod with its cap on it or apart, a piston with its rings
 * on it or apart; each kind of crown; a bowl that holds what it is asked to; a crank with weights and without.
 */
class SharedPartsTest {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    private static final Vec3 PIN = new Vec3(0, 20, 0);
    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final List<Spot> SHAPE = List.of(new Spot(0, 0.3), new Spot(0.7, 1), new Spot(1, 0));

    @Test
    void everySimplePartAtTwoSizesEightTimesAsHeavyAtTwice() {
        for (final double s : List.of(1.0, 2.0)) {
            closed(pin(s));
            closed(liner(s));
            closed(cap(s));
            closed(shells(s));
        }
        assertEquals(8, kilograms(pin(2)) / kilograms(pin(1)), 1e-9);
        assertEquals(8, kilograms(liner(2)) / kilograms(liner(1)), 1e-9);
        assertEquals(8, kilograms(cap(2)) / kilograms(cap(1)), 1e-9);
        assertEquals(8, kilograms(shells(2)) / kilograms(shells(1)), 1e-9);
    }

    @Test
    void aRodWithItsCapOnItOrApart() {
        final ConnectingRod whole = rod(new RodFigures.Whole(2, 3.2, 2.4, 3.3, 0.35, 2.9, 0.4));
        assertTrue(whole.cap("cap").isEmpty());
        closed(whole.part("rod"));
        final ConnectingRod parted = rod(new RodFigures.Parted(2, 2.4, 3.6, 1.2, 2, 1, 3, 0.4, 0.5, 0.2));
        final Part cap = parted.cap("cap").orElseThrow();
        closed(parted.part("rod"));
        closed(cap);
        assertTrue(cap.is(new EngineParts.RodCap()) && parted.part("rod").is(new EngineParts.ConnectingRod()));
        assertTrue(cap.form().points().stream().allMatch(p -> p.y() <= 1e-9), "all of it under the crankpin's middle");
    }

    @Test
    void aPistonOfEachCrownItsRingsOnItOrApart() {
        for (final Crown crown : List.of(new Crown.Flat(3.95, 2.4), new Crown.Dished(3.95, 3.1, 0.3, 1.5, 2.4),
                new Crown.Bowled(3.95, new Bowl(2.8, 12, SHAPE), 2, 2.4, 0.5, new Spot(0.01, 0.1)))) {
            for (final boolean apart : List.of(true, false)) {
                final Piston piston = piston(crown, apart);
                closed(piston.part("piston", new Vec3(0, 23, 0)));
                assertEquals(apart ? List.of("top ring", "oil ring") : List.of(),
                        List.copyOf(piston.rings(ring -> ring).keySet()));
                piston.rings(ring -> ring).values().forEach(this::closed);
            }
        }
    }

    @Test
    void aBowlHoldsWhatItIsAskedTo() {
        final double cut = kilograms(piston(new Crown.Bowled(3.95, new Bowl(2.8, 5, SHAPE), 2, 2.4, 0.5,
                new Spot(0.01, 0.1)), true).part("a", PIN)) - kilograms(piston(new Crown.Bowled(3.95,
                new Bowl(2.8, 12, SHAPE), 2, 2.4, 0.5, new Spot(0.01, 0.1)), true).part("b", PIN));
        assertEquals(7 * 7.85 / 1000, cut, 7 * 7.85 / 1000 * 0.03, "seven cubic centimetres more cut out of steel");
        assertThrows(IllegalArgumentException.class, () -> new Bowl(2.8, 12, List.of(new Spot(0, 1), new Spot(1, 1))));
    }

    @Test
    void aCrankWithAWeightHeavierThanWithout() {
        final Part plain = crank(Optional.empty());
        final Part weighted = crank(Optional.of(new CrankshaftFigures.Weight(Math.PI, 50, 7, 8)));
        closed(plain);
        closed(weighted);
        assertTrue(kilograms(weighted) > kilograms(plain) * 1.05);
        assertTrue(plain.is(new EngineParts.Crankshafts()));
    }

    private Part pin(final double s) {
        return new GudgeonPin(6 * s, 1.1 * s, 0.6 * s, 24, STEEL).part("pin", PIN, ALONG);
    }

    private Part liner(final double s) {
        return new CylinderLiner(4 * s, 0.3 * s, 0.2 * s, 8 * s, 14 * s, 24, STEEL)
                .part("liner", PIN, new Vec3(0, -1, 0));
    }

    private Part cap(final double s) {
        return new MainBearingCap(3 * s, 5.5 * s, 2 * s, 4 * s, 5 * s, 0.5 * s,
                new MainBearingCap.Heads(0.6 * s, 0.7 * s, 0.2 * s), STEEL).part("cap", new Vec3(0, 0, 0));
    }

    private Part shells(final double s) {
        return new BearingShells(2 * s, 3 * s, 2.8 * s, 24, STEEL).part("shells", PIN, ALONG);
    }

    private ConnectingRod rod(final RodFigures.BigEnd big) {
        return new ConnectingRod(new RodFigures(new RodFigures.Beam(3, 1.4, 2.4, 2, 2, 0.5, 0.45, 2), big,
                new RodFigures.Eye(2, 1.6, 1.1), 24, STEEL), new Vec3(0, 0, 0), new Vec3(0, 14, 0), ALONG);
    }

    private Piston piston(final Crown crown, final boolean apart) {
        return new Piston(new PistonFigures(3, crown, List.of(new PistonFigures.Ring("top ring", 0.6, 0.18, 3.99, 3.7),
                new PistonFigures.Ring("oil ring", 1.4, 0.18, 3.99, 3.7)), apart, new PistonFigures.Skirt(2.4, 3, 3.92,
                3.6, 0.6, 6, apart),
                new PistonFigures.Bosses(1.8, 1.2, 1.6, 1.1, List.of()), 24, STEEL, STEEL), PIN, UP,
                ALONG);
    }

    private Part crank(final Optional<CrankshaftFigures.Weight> weight) {
        final Spot axis = new Spot(0, 0);
        final OnCrank.Journal pin = new OnCrank.Journal(new Spot(0, 4.5), 2.3, 4.5, 2.4);
        return new Crankshaft(new CrankshaftFigures(List.of(new OnCrank.Journal(axis, 0, 1.3, 2.6),
                new OnCrank.Journal(axis, 5.5, 6.8, 2.6)), List.of(new CrankshaftFigures.Throwing(List.of(pin),
                List.of(new CrankshaftFigures.Web(pin, 1.3, 2.3, weight), new CrankshaftFigures.Web(pin, 4.5, 5.5,
                        weight)))), new CrankshaftFigures.Cheeks(1, 3.6, 16),
                List.of(new OnCrank.Bolted(6.8, 8, 4.5, 6, 3.5, 0.4)), 24, STEEL))
                .part("crank", List.of(new Point("main", new Vec3(0, 0, 0))), new EngineParts.Crankshaft());
    }

    private void closed(final Part part) {
        assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        assertTrue(kilograms(part) > 0, part.name() + " inside out");
        assertTrue(part.kind().isPresent(), part.name() + " of no kind");
    }

    private double kilograms(final Part part) {
        return new Weighing().kilograms(part);
    }
}
