package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the truck's diesel breathes and burns through: each part closed, of its kind and on the rest of the engine;
 * about as heavy as such parts are listed; each half's gas kept apart to its turbocharger; its fuel at every injector;
 * and nothing of it in anything else.
 */
class BreathingTest {

    private final DieselBuild build = new TruckBuilds().six();
    private final BreathingFigures figures = build.breathing();
    private final DieselSoFar whole = new DieselSoFar(build);
    private final Assembled built = new Assembly(whole.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();
    private final List<Part> breathing = parts.stream().filter(whole.breathing()::has).toList();

    @Test
    void thirtyPartsOnTheRestOfItClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(30, breathing.size());
        assertEquals(5, breathing.stream().filter(whole.breathing()::turbocharger).count());
        for (final Part part : breathing) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
            assertFalse(whole.moves(part), part.name() + " turned by the crank");
        }
    }

    @Test
    void aboutAsHeavyAsSuchPartsAreListed() {
        weighs("turbocharger", 17, 32);
        weighs("exhaust manifold", 20, 25);
        weighs("injector 3", 0.9, 1.6);
        weighs("inlet manifold", 5, 10);
    }

    @Test
    void asWideAsIsPublishedAndTheManifoldAsLarge() {
        final double wide = size(parts, Vec3::x, 1) + size(parts, Vec3::x, -1);
        assertTrue(wide > 95 && wide < 110.7, "how wide it is " + wide);
        final List<Part> gas = breathing.stream().filter(p -> p.name().contains("exhaust manifold")).toList();
        assertEquals(104, size(gas, Vec3::z, 1) + size(gas, Vec3::z, -1), 8);
        assertEquals(18, size(gas, Vec3::y, 1) + size(gas, Vec3::y, -1), 1.5);
        final double tall = figures.injector().length();
        assertTrue(tall > 25 && tall < 28.5, "an injector " + tall);
    }

    /** One half's cylinders fire turn about with the other's, so in neither pipe do two push at once. */
    @Test
    void theTwoPipesTakeTurns() {
        final List<Integer> order = build.bottom().cylinders().order();
        for (int i = 0; i < order.size(); i++) {
            final boolean front = order.get(i) <= order.size() / 2;
            final boolean next = order.get((i + 1) % order.size()) <= order.size() / 2;
            assertTrue(front != next, "after cylinder " + order.get(i));
        }
        assertEquals(2, figures.exhaust().flange().wides().size());
        assertEquals(figures.exhaust().flange(), figures.turbo().foot(), "the same holes in both");
    }

    @Test
    void fuelFromThePumpToEveryInjector() {
        final Part rail = named("fuel rail");
        for (int k = 1; k <= 6; k++) {
            final Part pipe = named("fuel pipe " + k);
            final Part rod = named("fuel connector " + k);
            meets(rail.point("injector " + k).at(), pipe.point("to").at());
            meets(pipe.point("from").at(), rod.point("from").at());
            meets(rod.point("to").at(), named("injector " + k).point("fuel").at());
        }
        for (int k = 1; k <= 2; k++) {
            meets(named("fuel pump").point("fuel " + k).at(), named("fuel feed pipe " + k).point("from").at());
            meets(rail.point("pump " + k).at(), named("fuel feed pipe " + k).point("to").at());
        }
        final HeadCasting.Injector well = build.top().head().injector();
        final double up = figures.below() + build.top().head().fire();
        assertTrue(figures.injector().radius(up - 0.1) < well.nozzle(), "through the floor");
        assertTrue(figures.injector().radius(up + 10) < well.bore(), "in its well");
    }

    @Test
    void everyPortBoltedToTheManifoldOnItsSide() {
        for (int k = 1; k <= 6; k++) {
            meets(whole.top().head().point("inlet port " + k).at(), named("inlet manifold").point("port " + k).at());
            final Vec3 port = whole.top().head().point("exhaust port " + k).at();
            assertEquals(1, breathing.stream().filter(p -> p.name().contains("exhaust manifold"))
                    .flatMap(p -> p.points().stream()).filter(p -> p.at().minus(port).length() < 1e-9).count());
        }
    }

    @Test
    void nothingOfItInAnythingElse() {
        assertEquals(List.of(), new Clashing(whole, parts, breathing).found());
    }

    private void weighs(final String called, final double least, final double most) {
        final double kilograms = breathing.stream().filter(p -> p.name().contains(called))
                .mapToDouble(p -> new Weighing().kilograms(p)).sum();
        assertTrue(kilograms > least && kilograms < most, called + " " + kilograms);
    }

    private void meets(final Vec3 a, final Vec3 b) {
        assertEquals(0, a.minus(b).length(), 1e-9);
    }

    /** How far {@code some} reach the way {@code along} says, or the other way ({@code side} -1). */
    private double size(final List<Part> some, final ToDoubleFunction<Vec3> along, final int side) {
        return some.stream().flatMap(p -> p.form().points().stream()).mapToDouble(p -> side * along.applyAsDouble(p))
                .max().orElseThrow();
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(build.bottom().name() + " " + called)).findFirst()
                .orElseThrow();
    }
}
