package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * What opens and shuts a pushrod engine's valves: its camshaft turning in the block at half the crank's speed; and for
 * each valve a lifter rising in its bore on a lobe, a pushrod up from it, a rocker swung by that, and the valve pushed
 * open against its spring ({@link RockerParts}). Its parts are made when it is first joined, and kept.
 */
final class PushrodGear implements ValveGear {
    private final PushrodHead head;
    private final PushrodTiming timing;
    private final Firing firing;
    private final List<PushrodValve> valves = new ArrayList<>();
    private final Map<Part, Moving> moving = new LinkedHashMap<>();
    private final List<Part> turning = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();

    /** One valve's parts. */
    private record Line(PushrodValve valve, Part poppet, Part spring, Part lifter, Part pushrod, Part rocker) {
    }

    /** How a part of a valve's moves, by how far its valve is lifted. */
    private record Moving(PushrodValve valve, BiFunction<PushrodValve, Double, Mat4> by) {
    }

    /** Its parts, to be made to {@code head}. */
    PushrodGear(final PushrodHead head) {
        this.head = head;
        this.timing = new PushrodTiming(head.pushrod());
        this.firing = new Firing(head.figures());
        for (int b = 0; b < head.figures().banks(); b++) {
            for (int k = 0; k < head.figures().perBank(); k++) {
                valves.add(new PushrodValve(head, b, k, true));
                valves.add(new PushrodValve(head, b, k, false));
            }
        }
    }

    @Override
    public List<Connection> joined(final Part block, final List<Part> heads) {
        make();
        final Part camshaft = turning.getFirst();
        final Part phaser = turning.getLast();
        final List<Connection> joined = new ArrayList<>(List.of(
                new Connection(camshaft.name() + " in its bearings", block, "camshaft, front", camshaft, "front",
                        Joining.HINGE),
                new Connection(phaser.name() + " on its nose", camshaft, "nose", phaser, "nose", Joining.BOLTED)));
        for (final Line line : lines) {
            final PushrodValve valve = line.valve();
            final Part on = heads.get(valve.bank());
            joined.add(new Connection(line.lifter().name() + " in its bore", block, valve.called("lifter"),
                    line.lifter(), "bore", Joining.SLIDING));
            joined.add(new Connection(line.pushrod().name() + " in its lifter", line.lifter(), "cup", line.pushrod(),
                    "foot", Joining.SEATED));
            joined.add(new Connection(line.rocker().name() + " on its pivot", on, valve.called("rocker"),
                    line.rocker(), "pivot", Joining.HINGE));
            joined.add(new Connection(line.poppet().name() + " in its guide", on, valve.called("valve"),
                    line.poppet(), "seat", Joining.SLIDING));
            joined.add(new Connection(line.spring().name() + " on its seat", on, valve.called("valve spring"),
                    line.spring(), "seat", Joining.SEATED));
        }
        return joined;
    }

    @Override
    public Mat4 moved(final Part part, final double turned) {
        if (turning.contains(part)) {
            return new BlockCamshaft(head).turned(turned);
        }
        final Moving how = moving.get(part);
        return how == null ? null : how.by().apply(how.valve(), lift(how.valve(), turned));
    }

    /** How far {@code valve} is lifted, the crank turned {@code turned} degrees on from rest. */
    double lift(final PushrodValve valve, final double turned) {
        return timing.lift(valve.inlet(), firing.since(valve.bank(), valve.k(), turned));
    }

    /** Its valves. */
    List<PushrodValve> valves() {
        return List.copyOf(valves);
    }

    private void make() {
        if (!lines.isEmpty()) {
            return;
        }
        final BlockCamshaft camshaft = new BlockCamshaft(head);
        turning.add(camshaft.part());
        turning.add(camshaft.phaser());
        for (final PushrodValve valve : valves) {
            final RockerParts made = new RockerParts(valve);
            final Line line = new Line(valve, made.poppet(), made.spring(), made.lifter(), made.pushrod(),
                    made.rocker());
            lines.add(line);
            moving.put(line.poppet(), new Moving(valve, PushrodValve::lifted));
            moving.put(line.spring(), new Moving(valve, (v, lift) -> v.squeezed(lift, made.foot(), made.fitted())));
            moving.put(line.lifter(), new Moving(valve, PushrodValve::raised));
            moving.put(line.pushrod(), new Moving(valve, PushrodValve::pushed));
            moving.put(line.rocker(), new Moving(valve, PushrodValve::rocked));
        }
    }
}
