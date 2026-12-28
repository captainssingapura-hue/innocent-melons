package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.AirAndFuel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What cools the truck's diesel's burnt gas: each part closed, of its kind and on the rest of the engine; the gas's way
 * unbroken from the exhaust manifold to the inlet manifold, over the front; the cooler as long and as heavy as such a
 * one is listed; and nothing of it in anything else.
 */
class GasCoolingTest {

    private final DieselBuild build = new TruckBuilds().six();
    private final CoolingFigures figures = build.cooling();
    private final DieselSoFar whole = new DieselSoFar(build);
    private final Assembled built = new Assembly(whole.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();
    private final List<Part> cooling = parts.stream().filter(whole.cooling()::has).toList();

    @Test
    void nineteenPartsOnTheRestOfItClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(19, cooling.size());
        for (final Part part : cooling) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
            assertFalse(whole.moves(part), part.name() + " turned by the crank");
        }
    }

    @Test
    void asLongAndAsHeavyAsSuchPartsAreListed() {
        final Part cooler = named("exhaust gas cooler");
        assertEquals(32.75 * 2.54, size(cooler, 1) + size(cooler, -1), 3);
        assertEquals(34 * 0.4536, new Weighing().kilograms(cooler), 1.5);
        assertEquals(6.72 * 0.4536, new Weighing().kilograms(named("exhaust gas valve and pipe")), 0.4);
    }

    /** From the front half's pipe up to the cooler, through its tubes, over the front and back into the inlet. */
    @Test
    void theGasGoesAllTheWay() {
        final Part cooler = named("exhaust gas cooler");
        final Part valve = named("exhaust gas valve and pipe");
        meets(named("exhaust manifold, middle").point("cooler").at(), valve.point("from").at(), 0);
        meets(valve.point("to").at(), cooler.point("in").at(), 0);
        final double gap = figures.route().gap();
        final Part across = named("exhaust gas crossover");
        meets(cooler.point("out").at(), across.point("from").at(), gap);
        final Part venturi = named("exhaust gas venturi");
        meets(across.point("to").at(), venturi.point("from").at(), 0);
        final Part mixer = named("exhaust gas mixer pipe");
        meets(venturi.point("to").at(), mixer.point("from").at(), gap);
        meets(mixer.point("to").at(), named("inlet manifold").point("gas").at(), 0);
        assertTrue(gap < figures.piping().tube().u() / 2 && gap < figures.piping().hose().u() / 2, "a gap covered");
        assertTrue(across.point("from").at().z() > build.bottom().length(), "over the front");
        final double through = 36 * Math.PI * Math.pow(0.8 - 0.06, 2);
        assertTrue(through > Math.PI * Math.pow(figures.piping().pipe().u(), 2), "as much room in its tubes");
    }

    @Test
    void whatCarriesItOnTheHeadUnderEachCylinder() {
        final Part gallery = named("water manifold");
        for (int k = 1; k <= 6; k++) {
            meets(whole.top().head().point("water " + k).at(), gallery.point("foot " + k).at(), 0);
        }
        final Part housing = named("thermostat housing");
        meets(gallery.point("front").at(), housing.point("on").at(), 0);
        assertTrue(housing.point("out").at().y() < gallery.point("front").at().y(), "its neck under the gas's pipe");
        final Part cooler = named("exhaust gas cooler");
        for (int k = 1; k <= 2; k++) {
            final Part tube = named("cooler water tube " + k);
            meets(gallery.point("water " + k).at(), tube.point("from").at(), 0);
            meets(tube.point("to").at(), cooler.point("water " + k).at(), 0);
        }
        assertEquals(4, cooling.stream().filter(p -> p.is(new AirAndFuel.CoolerStrap())).count());
    }

    /** As the maker's drawing has it: the cooler over the exhaust manifold, the turbocharger under it. */
    @Test
    void theCoolerOverTheManifoldAndTheTurbochargerUnderIt() {
        final double manifold = whole.top().head().point("exhaust port 1").at().y();
        assertEquals(13.2, build.bottom().face() + figures.at().y() - manifold, 0.5);
        assertEquals(-22, named("turbocharger's bearing housing").point("shaft").at().y() - manifold, 0.5);
    }

    @Test
    void nothingOfItInAnythingElse() {
        assertEquals(List.of(), new Clashing(whole, parts, cooling).found());
    }

    private void meets(final Vec3 a, final Vec3 b, final double apart) {
        assertEquals(apart, a.minus(b).length(), 1e-9);
    }

    /** How far {@code part} reaches ahead, or back ({@code side} -1). */
    private double size(final Part part, final int side) {
        return part.form().points().stream().mapToDouble(p -> side * p.z()).max().orElseThrow();
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(build.bottom().name() + " " + called)).findFirst()
                .orElseThrow();
    }
}
