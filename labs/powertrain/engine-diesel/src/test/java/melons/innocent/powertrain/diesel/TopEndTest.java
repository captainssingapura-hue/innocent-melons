package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.ValveSpring;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The top of the truck's diesel: every part joined where it should be, closed and of a kind, its bolts over its block's
 * holes; its valves open on the strokes they should be and never down on a piston; each rocker's roller on its lobe all
 * the way round; its springs never shut solid; and nothing in anything else, standing still or moving.
 */
@Tag("slow")
class TopEndTest {

    /**
     * How much two forms that only touch may seem to share, in cubic centimetres, as finely as they are looked at: less
     * than a rocker two millimetres into its lobe does.
     */
    private static final double TOUCHING = 0.3;
    private static final double FINE = 0.15;
    /** How much a port's roof may take of a guide let through it, or of the stem in that: it is drawn whole there. */
    private static final double ROOF = 0.5;
    private static final List<Boolean> BOTH = List.of(true, false);

    private final DieselFigures six = new TruckDiesels().six();
    private final TopFigures figures = new TruckHeads().six();
    private final HeadPlan plan = new HeadPlan(six, figures);
    private final TopEnd top = new TopEnd(six, figures);
    private final Assembled built = new Assembly(top.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();

    @Test
    void everyPartJoinedWhereItGoesClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(1 + 1 + 38 + 1 + 7 + 2 + 2 + 12 * (2 + 2 * 4) + 6 * 7 + 3, parts.size());
        for (final Part part : parts) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
            assertTrue(new Weighing().kilograms(part) > 0, part.name() + " inside out");
        }
    }

    @Test
    void theWholeSoFarJoinedAndItsBoltsInItsBlocksHoles() {
        final DieselSoFar whole = new DieselSoFar(new TruckBuilds().six());
        final Assembled all = new Assembly(whole.platform()).assembled();
        assertEquals(List.of(), all.problems(1e-6));
        assertEquals(70 + parts.size() + 15 + 11 + 30 + 19 + 21, all.placed().size());
        final double down = figures.bolt().under() - figures.head().bolts().seat() - six.cylinders().gap();
        assertTrue(down > 8 && down < six.casting().floors().deck() + six.casting().bolts().deep(),
                "a bolt " + down + " into the block");
        final Mesh block = whole.platform().root().form();
        for (final String bolt : List.of("head bolt 1", "head bolt 8", "head bolt 38")) {
            assertEquals(0, new Shared(named(bolt).form(), block, FINE).volume(), TOUCHING, bolt);
        }
    }

    @Test
    void itsValvesOpenOnTheStrokesTheyShouldBe() {
        for (int k = 0; k < 6; k++) {
            final double fires = six.cylinders().order().indexOf(k + 1) * 120;
            assertEquals(0, new Throws(six).pin(k, fires).x(), 1e-9, "its piston up as it fires");
            for (double since = -100; since <= 100; since += 5) {
                assertEquals(0, plan.lift(true, k, fires + since), "shut as it fires");
                assertEquals(0, plan.lift(false, k, fires + since), "shut as it fires");
            }
            assertTrue(plan.lift(false, k, fires + 270) > 1.2, "out as it comes up again");
            assertTrue(plan.lift(true, k, fires + 450) > 1.2, "in as it goes down again");
        }
    }

    @Test
    void noValveDownOnItsPiston() {
        double nearest = 9;
        for (double turned = 0; turned < 720; turned += 1) {
            for (int k = 0; k < 6; k++) {
                final double crown = new Throws(six).small(k, turned).y() + six.piston().pin();
                for (final boolean in : BOTH) {
                    nearest = Math.min(nearest, six.face() - plan.lift(in, k, turned) - crown);
                }
            }
        }
        assertTrue(nearest > 0.03, "a valve " + nearest + " from a piston");
    }

    @Test
    void eachRollerOnItsLobeAllTheWayRound() {
        final double roller = figures.rockers().roller();
        for (final boolean in : BOTH) {
            final DieselCams cams = new DieselCams(plan, in);
            final Vec3 middle = plan.at(in, plan.swinging(in).cam(), 0);
            for (final int k : List.of(0, 3)) {
                final List<Vec3> lobe = cams.lobe(k).stream().map(s -> middle.plus(new Vec3(s.u(), s.v(), 0))).toList();
                for (int turned = 0; turned < 720; turned += 7) {
                    final Vec3 at = plan.at(in, plan.swinging(in).roller(plan.lift(in, k, turned)), 0);
                    final Mat4 carry = cams.moved(turned);
                    final List<Vec3> now = lobe.stream().map(p -> carried(carry, p)).toList();
                    double nearest = 99;
                    for (int i = 0; i < now.size(); i++) {
                        nearest = Math.min(nearest, from(at, now.get(i), now.get((i + 1) % now.size())));
                    }
                    assertEquals(roller, nearest, 0.01, "roller " + (k + 1) + " at " + turned);
                }
            }
        }
    }

    private Vec3 carried(final Mat4 by, final Vec3 p) {
        final Mat4 at = by.times(new Mat4(p));
        return new Vec3(at.at(0, 3), at.at(1, 3), at.at(2, 3));
    }

    /** How far {@code p} is from the line from {@code a} to {@code b}. */
    private double from(final Vec3 p, final Vec3 a, final Vec3 b) {
        final Vec3 way = b.minus(a);
        final double t = Math.clamp(p.minus(a).dot(way) / way.dot(way), 0, 1);
        return p.minus(a.plus(way.times(t))).length();
    }

    @Test
    void itsSpringsNeverShutSolid() {
        final ValveSpring spring = figures.valves().spring();
        final double left = spring.fitted() - figures.inlet().times().most();
        assertTrue(left > 2 * spring.wire() * (spring.turns() + 1) + 0.3, left + " left of a spring");
    }

    @Test
    void nothingStillInAnythingElse() {
        final List<Part> still = new ArrayList<>(parts.stream().filter(p -> !top.moves(p) && near(p)).toList());
        final List<String> wrong = new ArrayList<>();
        still.sort(Comparator.comparing(p -> p.name().endsWith("cylinder head")));
        for (int a = 0; a < still.size(); a++) {
            for (int b = a + 1; b < still.size(); b++) {
                look(still.get(a), still.get(a).form(), still.get(b), still.get(b).form(), 0, wrong);
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void nothingMovingInAnythingElseAllTheWayRound() {
        final List<Part> moving = parts.stream().filter(p -> top.moves(p) && near(p)).toList();
        final List<Part> still = parts.stream().filter(p -> !top.moves(p) && near(p)).toList();
        final List<String> wrong = new ArrayList<>();
        for (int turned = 0; turned < 720; turned += 40) {
            final Map<Part, Mesh> now = new LinkedHashMap<>();
            for (final Part part : moving) {
                now.put(part, new Merged(List.of(new Merged.Placed(part.form(), top.moved(part, turned)))).mesh());
            }
            for (int a = 0; a < moving.size(); a++) {
                for (int b = a + 1; b < moving.size(); b++) {
                    look(moving.get(a), now.get(moving.get(a)), moving.get(b), now.get(moving.get(b)), turned, wrong);
                }
                for (final Part part : still) {
                    look(moving.get(a), now.get(moving.get(a)), part, part.form(), turned, wrong);
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    private void look(final Part one, final Mesh a, final Part other, final Mesh b, final int turned,
                      final List<String> wrong) {
        final double shared = new Shared(a, b, FINE).volume();
        final boolean through = other.name().endsWith("cylinder head")
                && (one.is(new EngineParts.Valve()) || one.is(new EngineParts.ValveGuide()));
        if (shared > (through ? ROOF : TOUCHING)) {
            wrong.add(turned + ": " + one.name() + " in " + other.name() + " " + shared);
        }
    }

    /** Whether {@code part} is one of the first cylinder's, or is along all of them. */
    private boolean near(final Part part) {
        final String n = part.name();
        return !n.contains("bolt") && List.of(" 2", " 3", " 4", " 5", " 6", " 7").stream()
                .noneMatch(end -> n.endsWith(end) || n.contains(end + ","));
    }

    @Test
    void aRockerPushedIntoItsLobeOrItsBridgeWouldBeSeen() {
        final Part rocker = named("inlet rocker 1");
        final Mesh down = new Merged(List.of(new Merged.Placed(rocker.form(), new Mat4(new Vec3(0, -0.3, 0))))).mesh();
        for (final String other : List.of("inlet camshaft", "inlet valve bridge 1")) {
            assertEquals(0, new Shared(rocker.form(), named(other).form(), FINE).volume(), TOUCHING);
            assertTrue(new Shared(down, named(other).form(), FINE).volume() > TOUCHING, other);
        }
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(six.name() + " " + called)).findFirst().orElseThrow();
    }

    @Test
    void aboutAsHeavyAsSuchPartsAre() {
        final Weighing weighing = new Weighing();
        final StringBuilder said = new StringBuilder();
        parts.stream().filter(p -> near(p) && !p.name().contains("rear"))
                .forEach(p -> said.append(p.name()).append(' ').append(Math.round(weighing.kilograms(p) * 100) / 100.0)
                        .append("; "));
        final double all = weighing.kilograms(built);
        assertTrue(all > 180 && all < 330, all + " in all: " + said);
    }
}
