package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the truck's diesel turns by belts: each part closed, of its kind and on the rest of the engine; the belts as
 * long as such belts are sold, round every pulley far enough and clear of the rest; everything they are round going as
 * fast as they do; and nothing of it in anything else.
 */
class FrontBeltsTest {

    private final DieselBuild build = new TruckBuilds().six();
    private final BeltFigures figures = build.belts();
    private final DieselSoFar whole = new DieselSoFar(build);
    private final Assembled built = new Assembly(whole.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();
    private final List<Part> belted = parts.stream().filter(whole.belts()::has).toList();

    @Test
    void twentyOnePartsOnTheRestOfItClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(21, belted.size());
        for (final Part part : belted) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        }
        assertEquals(3 + 2 + 6, belted.stream().filter(whole::moves).count(), "on the crank, idlers, pulleys");
    }

    @Test
    void theBeltsAsLongAsTheyAreSold() {
        assertEquals(269.1, figures.inner().line().length(), 0.7);
        assertEquals(163.5, figures.outer().line().length(), 0.7);
        assertEquals(2 * 17.94, 14.125 * 2.54, 0.01, "the damper's size");
        assertEquals(2 * figures.inner().crank().round(), 8.375 * 2.54, 0.01, "its pulley's");
    }

    @Test
    void aboutAsHeavyAsSuchPartsAreListed() {
        for (final Map.Entry<String, List<Double>> listed : Map.ofEntries(Map.entry("alternator", List.of(9.0, 10.5)),
                Map.entry("water pump", List.of(4.0, 6.5))).entrySet()) {
            final double weighs = new Weighing().kilograms(named(listed.getKey()));
            assertTrue(weighs > listed.getValue().getFirst() && weighs < listed.getValue().getLast(),
                    listed.getKey() + " " + weighs);
        }
    }

    @Test
    void eachBeltFarEnoughRoundWhatItDrivesAndClearOfTheRest() {
        for (final BeltLayout belt : List.of(figures.inner(), figures.outer())) {
            for (int i = 0; i < belt.all().size(); i++) {
                final BeltLayout.Turned on = belt.all().get(i);
                final double wrapped = Math.toDegrees(belt.line().wrapped(i));
                assertTrue(wrapped < 230 && (on.backed() || wrapped > 110), on + " wrapped " + wrapped);
                final double near = nearest(belt.line().line(0), on.at());
                assertEquals(on.round() + BeltLayout.THICK / 2, near, 0.05, on + " as near the belt as it lies");
            }
        }
        final List<Spot> line = figures.inner().line().line(0);
        figures.over().bolts().forEach(leg -> assertTrue(nearest(line, leg.at()) > 2, "a leg by the belt " + leg));
    }

    /** What turns goes as fast at the belt as the crank's pulley does, the other way where the belt's back is on it. */
    @Test
    void everythingTheyAreRoundKeepsUpWithThem() {
        for (final BeltLayout belt : List.of(figures.inner(), figures.outer())) {
            for (final BeltLayout.Turned on : belt.all()) {
                final Vec3 at = new Vec3(on.at().u(), on.at().v(), 0);
                final Part part = belted.stream().filter(whole::moves).filter(p -> p.points().stream()
                        .anyMatch(q -> q.name().equals("belt") && q.at().minus(at).minus(new Vec3(0, 0,
                                build.bottom().length() + belt.ahead())).length() < 1e-9)).findFirst().orElseThrow();
                final Mat4 gone = whole.moved(part, 1);
                final double turned = Math.toDegrees(Math.atan2(gone.at(1, 0), gone.at(0, 0)));
                final double lies = BeltLayout.THICK / 2 + 0.02;
                assertEquals(belt.crank().round() + lies, turned * (on.round() + lies) * (on.backed() ? -1 : 1), 1e-9,
                        part.name());
            }
        }
    }

    @Test
    void nothingOfItInAnythingElse() {
        assertEquals(List.of(), new Clashing(whole, parts, belted).found());
    }

    /** How near {@code line}, closed, goes to {@code at}. */
    private double nearest(final List<Spot> line, final Spot at) {
        double least = Double.MAX_VALUE;
        for (int i = 0; i < line.size(); i++) {
            final Spot a = line.get(i);
            final Spot way = a.to(line.get((i + 1) % line.size()));
            final Spot off = a.to(at);
            final double long2 = way.u() * way.u() + way.v() * way.v();
            final double share = long2 == 0 ? 0
                    : Math.clamp((off.u() * way.u() + off.v() * way.v()) / long2, 0, 1);
            least = Math.min(least, Math.hypot(off.u() - share * way.u(), off.v() - share * way.v()));
        }
        return least;
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(build.bottom().name() + " " + called)).findFirst()
                .orElseThrow();
    }
}
