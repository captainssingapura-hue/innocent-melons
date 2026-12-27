package melons.innocent.extended.engine;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What cools an engine's burnt gas and takes it on, each part made to its figures: closed, of its kind, as heavy as
 * what it is made of comes to, and with its points where it is joined; and what cannot be made, refused.
 */
class GasCoolerTest {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 LEFT = new Vec3(-1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final BandJoint JOINT = new BandJoint(4, 0.4, new Spot(1.5, 0.2), new Spot(0.3, 3), 32, STEEL);

    @Test
    void aCoolerWithItsTubesInIt() {
        final GasCooler cooler = new GasCooler(new Section(8, 10, 6), 40, 0.2, new GasCooler.End(2.5, 7, -1, 0),
                new GasCooler.End(2, 6, 1, 5), new GasCooler.Tubes(3, 4, 2, new Spot(0.7, 0.1), 0.3, 12), JOINT, 32,
                STEEL);
        final Vec3 from = new Vec3(20, 30, 5);
        for (final Vec3 aside : List.of(LEFT, LEFT.times(-1))) {
            final Part made = cooler.part("cooler", from, AHEAD, aside, List.of(4.0));
            sound(made, new AirAndFuel.GasCooler());
            at(new Vec3(20, 29, -2), made, "in");
            at(from.plus(new Vec3(5 * aside.x(), 1, 46)), made, "out");
            at(from.plus(new Vec3(4.2 * aside.x(), 0, 4)), made, "water 1");
        }
        assertEquals(new Spot(4.2, 5.2), cooler.half());
    }

    @Test
    void whatCarriesItAndItsStraps() {
        final WaterGallery gallery = new WaterGallery(new Section(3, 5, 5), 0.4, new Spot(4, 2),
                new WaterGallery.Foot(new Section(2, 1.5, 4), new Spot(3, 1.2), 0.8, new Spot(2.2, 0.3)),
                new Vec3(1.5, 8, 2), 32, STEEL);
        final Part made = gallery.part("water manifold", List.of(new Vec3(10, 20, 30), new Vec3(10, 20, 10)),
                new Vec3(1, 0, 0), new Spot(4, 36), List.of(8.0, 25.0), 3, List.of(15.0));
        sound(made, new AirAndFuel.WaterManifold());
        at(new Vec3(10 + 4 + 1.9 + 1.5, 23, 25), made, "block 2");
        at(new Vec3(10 + 4 + 1.9, 23, 15), made, "water 1");
        final Part strap = new CoolerStrap(new Section(8, 10, 6), 0.02, 0.3, 2, 24, STEEL).part("strap",
                new Vec3(25, 23, 25), LEFT, 7.6);
        final double kilograms = sound(strap, new AirAndFuel.CoolerStrap());
        at(new Vec3(17.4, 23, 25), strap, "foot");
        assertEquals((10 + 2 * (7.6 + 4)) * 0.3 * 2 * 7.85e-3, kilograms, 0.08 * kilograms, "over, down and back");
    }

    @Test
    void aPipeWithAFlapAndFolds() {
        final GasValvePipe pipe = new GasValvePipe(2.5, 0.3, 4, new GasValvePipe.Folds(5, 3.3, 5),
                new GasValvePipe.Flap(3, new Spot(0.4, 4), 0.2, new Spot(3, 0.4)), JOINT, 32, STEEL);
        final Vec3 to = new Vec3(-6, 18, -1);
        final Part made = pipe.part("pipe", new Vec3(0, 0, 0), to, AHEAD, 9);
        sound(made, new AirAndFuel.GasValvePipe());
        at(to, made, "to");
        assertThrows(IllegalArgumentException.class, () -> pipe.part("pipe", new Vec3(0, 0, 0), new Vec3(0, 11, 0),
                AHEAD, 9), "no room for its folds");
        sound(JOINT.part("band", to, AHEAD, LEFT), new AirAndFuel.PipeBand());
    }

    @Test
    void whatTakesItOn() {
        final Made rubber = new Made(Material.RUBBER, false);
        final EaredFlange flange = new EaredFlange(0.5, 1.2, 0.9, 0.4, 0.8, 24);
        final GasPiping piping = new GasPiping(new Spot(2, 0.3), 4, flange, new GasPiping.Legs(5, new Spot(2, 3), 1),
                1.2, new Spot(3, 0.3), new Spot(5, 0.4), new Spot(1, 0.1), 32, STEEL, STEEL, rubber);
        final Vec3 from = new Vec3(20, 12, 9);
        final Vec3 to = new Vec3(-10, 12, 9);
        sound(piping.crossover("crossover", from, to, new Vec3(0, 0, 0), AHEAD), new AirAndFuel.GasCrossover());
        final double narrow = sound(piping.venturi("venturi", to, new Vec3(-20, 12, 9)), new AirAndFuel.GasVenturi());
        assertTrue(narrow > 0.1 && narrow < 0.6, "a venturi of " + narrow);
        final Part hose = piping.hose("hose", to, LEFT);
        sound(hose, new AirAndFuel.ConnectingHose());
        at(new Vec3(-11.5, 12, 9), hose, "clamp 2");
        sound(piping.clamp("clamp", to, LEFT), new AirAndFuel.HoseClamp());
        sound(piping.tube("tube", from, LEFT), new AirAndFuel.ConnectingTube());
        final Part mixer = piping.mixer("mixer", List.of(to, new Vec3(-20, 12, 9), new Vec3(-20, 12, -20),
                new Vec3(-20, 2, -20)));
        sound(mixer, new AirAndFuel.GasMixerPipe());
        at(new Vec3(-20, 2, -20), mixer, "to");
        assertThrows(IllegalArgumentException.class, () -> new EaredFlange(0.5, 1.2, 0.4, 0.4, 0.8, 24));
    }

    private void at(final Vec3 where, final Part part, final String point) {
        assertEquals(0, part.point(point).at().minus(where).length(), 1e-9, part.name() + ", " + point);
    }

    /** That {@code part} is closed, of this {@code kind} and not inside out: how heavy it is. */
    private double sound(final Part part, final Leaf<?> kind) {
        assertEquals(Optional.of(kind), part.kind());
        assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        final double kilograms = new Weighing().kilograms(part);
        assertTrue(kilograms > 0, part.name() + " inside out");
        return kilograms;
    }
}
