package melons.innocent.powertrain.twelvespeed;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.GearboxParts;
import melons.innocent.powertrain.gearing.Gearboxes;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck's gearbox: its teeth giving the gears that are published for it, and that it is run with; each part closed,
 * of its kind and held by another; as long and about as heavy as is published; and nothing in it in anything else.
 */
class TwelveSpeedTest {

    /** How much of each other two parts may seem to share, in cubic centimetres, looked at so finely. */
    private static final double TOUCHING = 0.3;
    private static final double FINE = 0.25;

    private final GearboxFigures figures = new TruckGearboxes().twelve();
    private final Assembled built = new Assembly(new TwelveSpeed(figures).platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();

    @Test
    void itsTeethGiveTheGearsPublishedForIt() {
        final List<Double> published = List.of(18.8, 14.56, 11.13, 8.61, 6.58, 5.09, 3.7, 2.86, 2.19, 1.69, 1.29, 1.0);
        for (int gear = 1; gear <= 12; gear++) {
            final double given = figures.teeth().ahead(gear);
            assertEquals(1, given / published.get(gear - 1), 0.005, "gear " + gear + ": " + given);
            assertEquals(published.get(gear - 1),
                    Gearboxes.TRUCK_TWELVE_SPEED.gears().ladder().ahead().get(gear - 1), 1e-9);
        }
        final List<Double> back = List.of(20.9, 16.2, 4.1, 3.17);
        for (int gear = 1; gear <= 4; gear++) {
            assertEquals(1, figures.teeth().back(gear) / back.get(gear - 1), 0.005, "back " + gear);
        }
    }

    @Test
    void everyPartClosedOfItsKindAndHeld() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        for (final Part part : parts) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        }
        assertEquals(4, parts.stream().filter(p -> p.is(new GearboxParts.PlanetGear())).count());
        assertEquals(4, parts.stream().filter(p -> p.is(new GearboxParts.ShiftSleeve())).count());
    }

    @Test
    void asLongAndAboutAsHeavyAsIsPublished() {
        assertEquals(-119.9, parts.stream().mapToDouble(p -> least(p, Vec3::z)).min().orElseThrow(), 1e-6);
        double clutch = 0;
        double rest = 0;
        for (final Part part : parts) {
            final double weighs = new Weighing().kilograms(part);
            if (part.is(new GearboxParts.DryClutches()) && !part.is(new GearboxParts.ClutchRelease())) {
                clutch += weighs;
            } else {
                rest += weighs;
            }
        }
        assertTrue(clutch > 42 && clutch < 51, "its clutch " + clutch);
        assertTrue(rest > 215 && rest < 295, "all but its clutch, less its oil pump, its bolts and what slides "
                + "its sleeves, which are not made: " + rest);
    }

    @Test
    void nothingInItInAnythingElse() {
        final List<String> wrong = new ArrayList<>();
        for (int a = 0; a < parts.size(); a++) {
            for (int b = a + 1; b < parts.size(); b++) {
                if (meet(parts.get(a), parts.get(b))) {
                    final double shared = new Shared(parts.get(a).form(), parts.get(b).form(), FINE).volume();
                    if (shared > TOUCHING) {
                        wrong.add(parts.get(a).name() + " in " + parts.get(b).name() + " " + shared);
                    }
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    private boolean meet(final Part a, final Part b) {
        for (final ToDoubleFunction<Vec3> way : List.<ToDoubleFunction<Vec3>>of(Vec3::x, Vec3::y, Vec3::z)) {
            final ToDoubleFunction<Vec3> other = p -> -way.applyAsDouble(p);
            if (least(a, way) > -least(b, other) - 0.02 || least(b, way) > -least(a, other) - 0.02) {
                return false;
            }
        }
        return true;
    }

    private double least(final Part part, final ToDoubleFunction<Vec3> way) {
        return part.form().points().stream().mapToDouble(way).min().orElseThrow();
    }
}
