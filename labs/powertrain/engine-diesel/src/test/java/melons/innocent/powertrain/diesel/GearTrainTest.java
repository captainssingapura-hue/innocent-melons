package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The gears behind the truck's diesel: each turning as fast as is published, the teeth of each two that work together
 * between each other's however far the crank has turned, and nothing of them in anything else.
 */
@Tag("slow")
class GearTrainTest {

    /** How much of each other two gears may seem to share, in cubic centimetres, looked at so finely. */
    private static final double TOUCHING = 0.12;
    private static final double TEETH = 0.05;
    private static final double FINE = 0.15;

    private final DieselFigures six = new TruckDiesels().six();
    private final GearFigures figures = new TruckGears().six();
    private final HeadPlan plan = new HeadPlan(six, new TruckHeads().six());
    private final GearLayout layout = new GearLayout(plan, figures);
    private final DieselSoFar whole = new DieselSoFar(new TruckBuilds().six());
    private final Assembled built = new Assembly(whole.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();
    private final List<Part> gears = parts.stream().filter(whole.gears()::has).toList();

    @Test
    void tenGearsFourShaftsAndAPlateJoinedClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(15, gears.size());
        assertEquals(10, gears.stream().filter(p -> p.is(new EngineParts.TimingGears())).count());
        for (final Part part : gears) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
            assertTrue(new Weighing().kilograms(part) > 0, part.name() + " inside out");
        }
    }

    @Test
    void eachTurnsAsFastAsIsPublished() {
        assertEquals(-0.5, layout.camshaft(true).turns(), 1e-12);
        assertEquals(-0.5, layout.camshaft(false).turns(), 1e-12);
        assertEquals(plan.top().cams().turns(), layout.camshaft(true).turns(), 1e-12, "its gear turns its camshaft");
        final Map<Double, Gearing> said = Map.ofEntries(Map.entry(0.79, layout.first()),
                Map.entry(0.86, layout.second()), Map.entry(0.75, layout.third()), Map.entry(0.45, layout.fifth()),
                Map.entry(1.33, layout.oil()), Map.entry(1.41, layout.compressor()), Map.entry(1.5, layout.fuel()));
        said.forEach((turns, gear) -> assertEquals(turns, Math.abs(gear.turns()), 0.005 + 1e-9));
    }

    @Test
    void theirTeethBetweenEachOthersHoweverFarTheCrankHasTurned() {
        final List<String> wrong = new ArrayList<>();
        for (final List<String> two : List.of(List.of("crankshaft gear", "first idler gear"),
                List.of("crankshaft gear", "oil pump gear"), List.of("first idler gear", "second idler gear"),
                List.of("first idler gear", "compressor gear"), List.of("second idler gear", "third idler gear"),
                List.of("second idler gear", "fuel pump gear"), List.of("third idler gear", "fifth idler gear"),
                List.of("fifth idler gear", "inlet camshaft gear"),
                List.of("fifth idler gear", "exhaust camshaft gear"))) {
            final Part one = named(two.getFirst());
            final Part other = named(two.getLast());
            for (final double turned : List.of(0.0, 1.9, 4.1, 97.0, 500.0)) {
                final double shared = new Shared(moved(one, turned), moved(other, turned), TEETH).volume();
                if (shared > TOUCHING) {
                    wrong.add(turned + ": " + two + " " + shared);
                }
            }
            final double teeth = two.getLast().contains("camshaft") ? 78 : two.getLast().contains("fifth") ? 86 : 45;
            final double off = new Shared(one.form(), turnedOn(other, 180 / teeth), TEETH).volume();
            assertTrue(off > 5 * TOUCHING, two + " a half tooth out share only " + off);
        }
        assertEquals(List.of(), wrong);
    }

    /** {@code gear} turned {@code by} degrees more than it should be. */
    private Mesh turnedOn(final Part gear, final double by) {
        final Vec3 at = gear.point("front").at();
        return new Merged(List.of(new Merged.Placed(gear.form(), new Mat4(at)
                .times(new Turned(new Vec3(0, 0, 1), by).matrix()).times(new Mat4(at.times(-1)))))).mesh();
    }

    @Test
    void nothingOfThemInAnythingElse() {
        final List<String> wrong = new ArrayList<>();
        final List<Part> behind = parts.stream().filter(p -> whole.gears().has(p)
                || p == whole.platform().root() || List.of("crankshaft", "head", "camshaft", "housing", "bearing cap 7",
                "camshaft cap 7").stream().anyMatch(p.name()::endsWith)).toList();
        for (final double turned : List.of(0.0, 131.0)) {
            final List<Mesh> now = behind.stream().map(p -> moved(p, turned)).toList();
            for (int a = 0; a < behind.size(); a++) {
                for (int b = a + 1; b < behind.size(); b++) {
                    if (whole.gears().has(behind.get(a)) || whole.gears().has(behind.get(b))) {
                        final double shared = new Shared(now.get(a), now.get(b), FINE).volume();
                        if (shared > 0.3) {
                            wrong.add(turned + ": " + behind.get(a).name() + " in " + behind.get(b).name() + " "
                                    + shared);
                        }
                    }
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void aCamshaftAndItsGearTurnAsOne() {
        for (final boolean in : List.of(true, false)) {
            final Part shaft = named(in ? "inlet camshaft" : "exhaust camshaft");
            final Part gear = named(in ? "inlet camshaft gear" : "exhaust camshaft gear");
            for (int turned = 0; turned < 720; turned += 50) {
                final Mat4 a = whole.moved(shaft, turned);
                final Mat4 b = whole.moved(gear, turned);
                for (int k = 0; k < 16; k++) {
                    assertEquals(a.at(k / 4, k % 4), b.at(k / 4, k % 4), 1e-9);
                }
            }
        }
    }

    @Test
    void aboutAsHeavyAsSuchPartsAre() {
        final StringBuilder said = new StringBuilder();
        double all = 0;
        for (final Part part : gears) {
            final double weighs = new Weighing().kilograms(part);
            said.append(part.name()).append(' ').append(Math.round(weighs * 10) / 10.0).append("; ");
            all += weighs;
        }
        assertTrue(all > 45 && all < 100, all + " in all: " + said);
    }

    private Mesh moved(final Part part, final double turned) {
        return new Merged(List.of(new Merged.Placed(part.form(), whole.moved(part, turned)))).mesh();
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(six.name() + " " + called)).findFirst().orElseThrow();
    }
}
