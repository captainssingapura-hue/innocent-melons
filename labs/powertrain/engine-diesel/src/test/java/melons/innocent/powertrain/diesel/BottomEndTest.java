package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.Bowl;
import melons.innocent.powertrain.parts.Crown;
import melons.innocent.powertrain.parts.RodFigures;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.Firing;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The truck's diesel's bottom end: every part joined where it should be and every form closed; as big as published, and
 * its air pressed as small; firing in its own order, evenly; its crank balanced; its pistons going up to its block's
 * top and down inside their liners; its rods narrow enough to be drawn up them; and nothing in anything else, all the
 * way round.
 */
@Tag("slow")
class BottomEndTest {

    /** How much two forms that only touch may seem to share, as finely as they are looked at, in cubic centimetres. */
    private static final double TOUCHING = 1.5;

    private final DieselFigures six = new TruckDiesels().six();
    private final BottomEnd end = new BottomEnd(six);
    private final Assembled built = new Assembly(end.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();

    @Test
    void everyPartJoinedWhereItGoesClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(1 + 7 + 7 + 6 + 1 + 6 * (3 + 2 + 3), parts.size());
        for (final Part part : parts) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
            assertTrue(new Weighing().kilograms(part) > 0, part.name() + " inside out");
        }
    }

    @Test
    void asBigAsPublishedAndItsAirPressedAsSmall() {
        assertEquals(14.8, six.litres(), 0.05);
        assertEquals(43.9, six.deck(), 1e-9, "a piston comes level with the block's top");
        final Bowl bowl = ((Crown.Bowled) six.piston().crown()).bowl();
        double held = 0;
        final List<Spot> floor = bowl.floor();
        for (int i = 0; i + 1 < floor.size(); i++) {
            final Spot a = floor.get(i);
            final Spot b = floor.get(i + 1);
            for (int n = 0; n < 200; n++) {
                final double t = (n + 0.5) / 200;
                final double r = a.v() + (b.v() - a.v()) * t;
                held += 2 * Math.PI * r * (b.v() - a.v()) / 200 * (a.u() + (b.u() - a.u()) * t);
            }
        }
        final double left = held + six.cylinders().gap() * Math.PI * 13.9 * 13.9 / 4;
        assertEquals(18.4, 1 + six.cylinders().swept() / left, 0.05);
        assertTrue(bowl.deep() > 1.5 && bowl.deep() < 2.8, "a bowl " + bowl.deep() + " deep");
    }

    @Test
    void firesInItsOwnOrderEvenlyAsItsPistonsComeUp() {
        final DieselFigures.Cylinders c = six.cylinders();
        final Firing firing = new Firing(new EngineFigures(six.name(), 1, 0, 6, c.bore(), c.stroke(), c.spacing(), 0,
                c.rod(), six.piston().pin()));
        assertEquals(c.order(), firing.order());
        assertTrue(firing.even());
        for (int k = 0; k < c.count(); k++) {
            final Vec3 pin = new Throws(six).pin(k, firing.fires(0, k));
            assertEquals(c.stroke() / 2, pin.y(), 1e-9, "cylinder " + (k + 1) + " up as it fires");
        }
        assertTrue(new Throws(six).pin(0, 30).x() < 0, "from the top to the left, clockwise from the front");
    }

    @Test
    void itsCrankBalanced() {
        final Vec3 middle = middle(part("crankshaft").form());
        assertEquals(0, Math.hypot(middle.x(), middle.y()), 0.01);
        final double with = pull(six);
        final double without = pull(unweighted());
        assertTrue(with < without * 0.2, "its front half pulls " + with + ", with no weights " + without);
    }

    /** The same engine, its crank with no weights. */
    private DieselFigures unweighted() {
        final DieselFigures.Crank c = six.crank();
        return new DieselFigures(six.name(), six.cylinders(), new DieselFigures.Crank(c.main(), c.pin(), c.along(),
                c.cheeks(), new DieselFigures.Balance(Map.ofEntries()), c.nose(), c.ahead(), c.behind(), c.flange(),
                c.round(), c.made()), six.bearings(), six.rod(), six.piston(), six.pin(), six.liner(), six.casting());
    }

    /** How hard the front half of its crank alone pulls its ends apart as it turns: its mass out by how far along. */
    private double pull(final DieselFigures figures) {
        final Mesh form = new DieselCrank(figures).part().form();
        double x = 0;
        double y = 0;
        for (int t = 0; t < form.triangles(); t++) {
            final Vec3 a = form.corner(t, 0);
            final Vec3 b = form.corner(t, 1);
            final Vec3 c = form.corner(t, 2);
            final Vec3 all = a.plus(b).plus(c).times(0.25);
            if (all.z() / 0.75 > figures.length() / 2) {
                final double v = a.dot(b.cross(c)) / 6 * (all.z() - figures.length() / 2);
                x += v * all.x();
                y += v * all.y();
            }
        }
        return Math.hypot(x, y);
    }

    @Test
    void itsPistonsStayInTheirLinersAndItsRodsGoUpThem() {
        final double foot = six.deck() - six.liner().deep();
        final double reach = new DieselCrank(six).reach();
        for (double turned = 0; turned < 360; turned += 10) {
            for (int k = 0; k < 6; k++) {
                final double pin = new Throws(six).small(k, turned).y();
                assertTrue(pin + six.piston().pin() <= six.deck() + 1e-9);
                assertTrue(pin + six.piston().pin() - 3.3 > foot + 5, "its rings well inside the liner");
                assertTrue(pin > foot + 1, "its pin over the liner's foot");
                assertTrue(pin + six.piston().pin() - six.piston().tall() > reach + 0.5, "clear of the webs");
            }
        }
        final double wide = 2 * ((RodFigures.Parted) six.rod().big()).half();
        assertTrue(wide < six.cylinders().bore(), "a big end " + wide + " wide");
    }

    @Test
    void nothingInAnythingElseAllTheWayRound() {
        final Map<Part, Mesh> still = new LinkedHashMap<>();
        final List<Part> moving = new ArrayList<>();
        for (final Part part : parts) {
            final boolean near = !part.name().endsWith(" 5") && !part.name().endsWith(" 6")
                    && !part.name().endsWith(" 7");
            if (near && end.moves(part)) {
                moving.add(part);
            } else if (near) {
                still.put(part, part.form());
            }
        }
        final List<String> wrong = new ArrayList<>();
        for (int turned = 0; turned < 360; turned += 45) {
            final Map<Part, Mesh> all = new LinkedHashMap<>();
            for (final Part part : moving) {
                all.put(part, new Merged(List.of(new Merged.Placed(part.form(), end.moved(part, turned)))).mesh());
            }
            final Map<Part, Mesh> others = new LinkedHashMap<>(all);
            others.putAll(still);
            for (final Map.Entry<Part, Mesh> a : all.entrySet()) {
                for (final Map.Entry<Part, Mesh> b : others.entrySet()) {
                    if (a.getKey() != b.getKey() && (still.containsKey(b.getKey())
                            || a.getKey().name().compareTo(b.getKey().name()) < 0)) {
                        final double shared = new Shared(a.getValue(), b.getValue(), 0.25).volume();
                        if (shared > TOUCHING) {
                            wrong.add(turned + ": " + a.getKey().name() + " in " + b.getKey().name() + " " + shared);
                        }
                    }
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void whatStandsStillClearOfItself() {
        final List<Part> still = parts.stream().filter(p -> !end.moves(p)).toList();
        final List<String> wrong = new ArrayList<>();
        for (int a = 0; a < still.size(); a++) {
            for (int b = a + 1; b < still.size(); b++) {
                final double shared = new Shared(still.get(a).form(), still.get(b).form(), 0.25).volume();
                if (shared > TOUCHING) {
                    wrong.add(still.get(a).name() + " in " + still.get(b).name() + " " + shared);
                }
            }
        }
        assertEquals(List.of(), wrong);
    }

    @Test
    void aboutAsHeavyAsSuchPartsAre() {
        final Weighing weighing = new Weighing();
        final StringBuilder said = new StringBuilder();
        parts.stream().filter(p -> !p.name().endsWith(" 2") && !p.name().endsWith(" 3") && !p.name().endsWith(" 4")
                && !p.name().endsWith(" 5") && !p.name().endsWith(" 6") && !p.name().endsWith(" 7"))
                .forEach(p -> said.append(p.name()).append(' ').append(Math.round(weighing.kilograms(p) * 10) / 10.0)
                        .append("; "));
        final double all = weighing.kilograms(built);
        assertTrue(all > 450 && all < 700, all + " in all: " + said);
    }

    private Part part(final String called) {
        return parts.stream().filter(p -> p.name().equals(six.name() + " " + called)).findFirst().orElseThrow();
    }

    /** The middle of what {@code form} holds. */
    private Vec3 middle(final Mesh form) {
        Vec3 sum = new Vec3(0, 0, 0);
        double all = 0;
        for (int t = 0; t < form.triangles(); t++) {
            final Vec3 a = form.corner(t, 0);
            final Vec3 b = form.corner(t, 1);
            final Vec3 c = form.corner(t, 2);
            final double v = a.dot(b.cross(c));
            all += v;
            sum = sum.plus(a.plus(b).plus(c).times(v / 4));
        }
        return sum.times(1 / all);
    }
}
