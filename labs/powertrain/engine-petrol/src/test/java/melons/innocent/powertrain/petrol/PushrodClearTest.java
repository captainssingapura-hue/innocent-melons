package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.existences.EngineParts;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What moves in the truck's V8 clear of all else in it, closed in by its covers: what works each valve, with the valve
 * shut, part open and wide open, clear of the block, the heads, the covers and what works its neighbours; and its
 * camshaft, crank, rods and pistons clear of the block and of each other all the way round. What pushes on what is
 * drawn a hair apart, so that is looked at too.
 */
@Tag("slow")
class PushrodClearTest {
    private static final double[] OPEN = {0, 0.5, 1};
    private final EngineFigures v8 = new TruckEngines().v8();
    private final EngineInternals inside = new EngineInternals(v8);
    private final TurnedTouching touching = new TurnedTouching();
    private final Assembled built = new Assembly(inside.platform(true)).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(p -> p.part()).toList();
    private final PushrodHead head = new PushrodHead(v8, v8.pushrod().orElseThrow());

    @Test
    void whatWorksEachValveClearShutAndOpen() {
        final PushrodGear gear = new PushrodGear(head);
        final List<String> touched = new ArrayList<>();
        // one cylinder of each bank stands for the rest, every one being the same
        for (final PushrodValve valve : gear.valves().stream().filter(v -> v.k() == 1).toList()) {
            final List<Part> its = List.of(named(valve.called("valve")), named(valve.called("valve spring")),
                    named(valve.called("lifter")), named(valve.called("pushrod")), named(valve.called("rocker")));
            for (final double open : OPEN) {
                final double turned = turned(gear, valve, open);
                for (final Part part : its) {
                    parts.stream().filter(other -> other != part).filter(other -> !inIts(part, other))
                            .forEach(other -> look(part, other, turned, touched));
                }
            }
        }
        assertEquals(List.of(), touched);
    }

    @Test
    void theCamshaftTheCrankTheRodsAndThePistonsClearAllTheWayRound() {
        final List<Part> turning = parts.stream().filter(p -> p.is(new EngineParts.Cranks())
                || p.is(new EngineParts.BlockCamshaft()) || p.is(new EngineParts.CamPhaser())).toList();
        final Part block = named("block");
        final List<Part> still = parts.stream().filter(p -> p == block || p.is(new EngineParts.WedgeHead())
                || p.is(new EngineParts.TimingCover())).toList();
        final List<String> touched = new ArrayList<>();
        for (int turned = 0; turned < 360; turned += 45) {
            for (int i = 0; i < turning.size(); i++) {
                for (final Part other : still) {
                    look(turning.get(i), other, turned, touched);
                }
                for (int j = i + 1; j < turning.size(); j++) {
                    if (!borne(turning.get(i), turning.get(j))) {
                        look(turning.get(i), turning.get(j), turned, touched);
                    }
                }
            }
        }
        assertEquals(List.of(), touched);
    }

    @Test
    void whatClosesItInClearOfTheRest() {
        final List<Part> closing = parts.stream().filter(p -> inside.cover(p) || p.is(new EngineParts.Drives()))
                .toList();
        final List<String> touched = new ArrayList<>();
        for (final Part part : closing) {
            for (final Part other : parts) {
                final boolean seen = closing.contains(other) && closing.indexOf(other) <= closing.indexOf(part);
                if (!seen && !on(part, other)) {
                    look(part, other, 0, touched);
                }
            }
        }
        assertEquals(List.of(), touched);
    }

    /** Whether {@code part} is bolted flush on {@code other}, or is a chain on one of its sprockets. */
    private boolean on(final Part part, final Part other) {
        return part.is(new EngineParts.HeadCover()) && other.is(new EngineParts.WedgeHead())
                || part.is(new EngineParts.TimingCover()) && other.is(new EngineParts.Blocks())
                || part.is(new EngineParts.TimingChain()) && (other.is(new EngineParts.CamPhaser())
                || other.is(new EngineParts.Crankshaft()));
    }

    /** Whether one of {@code a} and {@code b} turns on the other, as big round: a rod on a pin, a pin in a piston. */
    private boolean borne(final Part a, final Part b) {
        if (a.is(new EngineParts.Crankshaft()) || b.is(new EngineParts.Crankshaft())) {
            return a.is(new EngineParts.ConnectingRod()) || b.is(new EngineParts.ConnectingRod());
        }
        final boolean one = a.name().endsWith(b.name().substring(b.name().length() - 3));
        return one && (a.is(new EngineParts.GudgeonPin()) || b.is(new EngineParts.GudgeonPin()));
    }

    /** Whether {@code part} is a valve and {@code other} a head, which it seats in and its stem goes through. */
    private boolean inIts(final Part part, final Part other) {
        return part.is(new EngineParts.Valve()) && other.is(new EngineParts.WedgeHead());
    }

    private void look(final Part a, final Part b, final double turned, final List<String> touched) {
        if (!near(box(a, turned), box(b, turned))) {
            return;
        }
        // the crank's flange is flush on the block's rear face, and a piston at its top with its head's deck, no gasket
        // between them being made
        final Vec3 up = new BlockForm(v8).up(0);
        final List<Vec3> at = touching.wheres(a.form(), moved(a, turned), b.form(), moved(b, turned)).stream()
                .filter(p -> !b.is(new EngineParts.Blocks()) || p.z() < v8.length() - 0.05)
                .filter(p -> !a.is(new EngineParts.Piston()) || !b.is(new EngineParts.WedgeHead())
                        || Math.abs(p.x() * up.x()) + p.y() * up.y() > v8.deck() + 0.05).toList();
        if (!at.isEmpty()) {
            final Vec3 first = at.getFirst();
            touched.add(String.format("%s on %s at %.0f, %d places, (%.1f, %.1f, %.1f)", a.name(), b.name(), turned,
                    at.size(), first.x(), first.y(), first.z()));
        }
    }

    private Mat4 moved(final Part part, final double turned) {
        return inside.moved(part, turned);
    }

    /** How far the crank has turned when {@code valve} is {@code open} of the way open, on its way up. */
    private double turned(final PushrodGear gear, final PushrodValve valve, final double open) {
        final double most = head.pushrod().most(valve.inlet());
        for (double turned = 0; turned < 1_440; turned += 1) {
            if (gear.lift(valve, turned) >= open * most * 0.9999 - 1e-9
                    && gear.lift(valve, turned + 1) >= gear.lift(valve, turned) - 1e-9 + (open == 1 ? -1 : 0)) {
                return turned;
            }
        }
        throw new IllegalStateException(valve.called("valve") + " never " + open + " open");
    }

    private boolean near(final double[] a, final double[] b) {
        return a[0] <= b[3] && b[0] <= a[3] && a[1] <= b[4] && b[1] <= a[4] && a[2] <= b[5] && b[2] <= a[5];
    }

    /** The box round {@code part}, moved: from its least across, up and along to its most. */
    private double[] box(final Part part, final double turned) {
        final Mat4 m = moved(part, turned);
        final double[] box = {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
        for (final Vec3 p : part.form().points()) {
            for (int d = 0; d < 3; d++) {
                final double at = m.at(d, 0) * p.x() + m.at(d, 1) * p.y() + m.at(d, 2) * p.z() + m.at(d, 3);
                box[d] = Math.min(box[d], at);
                box[d + 3] = Math.max(box[d + 3], at);
            }
        }
        return box;
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(v8.name() + " " + called)).findFirst().orElseThrow();
    }
}
