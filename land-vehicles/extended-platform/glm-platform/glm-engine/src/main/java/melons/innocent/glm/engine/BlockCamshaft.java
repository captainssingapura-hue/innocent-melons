package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pushrod engine's one camshaft, in steel, in the block over its crank: a journal in each bulkhead, bigger round than
 * anything between them so it slides in from the front, and a lobe under each lifter's roller, sixteen in a V8, each
 * cut so its lifter rises as its valve's timing asks through its rocker ({@link RockerLine}, {@link PushrodTiming}). At
 * its front the phaser, a drum with the chain's sprocket on it, which would turn it on or back from the chain a little
 * as the engine runs; it is made at rest. It turns half as fast as the crank, the same way round. Its point: its axis
 * at the block's front.
 *
 * @param head how the engine's heads are laid out
 */
record BlockCamshaft(PushrodHead head) {
    private static final int ROUND = 28;
    private static final Vec3 ALONG = new Vec3(0, 0, 1);
    /** How wide a journal is and a lobe; in how many steps round a lobe is cut; the shaft between them. */
    private static final double JOURNAL_WIDE = 1.8;
    private static final double LOBE_WIDE = 1.4;
    private static final int STEPS = 180;
    private static final double SHAFT = 0.55;
    /** How far round the phaser is, and how far ahead of the chain it reaches. */
    static final double PHASER = 4.7;
    static final double AHEAD = 2.6;

    /** It. */
    Part part() {
        final Shapes shapes = new Shapes(ROUND);
        final double round = head.pushrod().journals().camshaft();
        final List<Mesh> made = new ArrayList<>();
        final List<Double> bearings = new BlockForm(head.figures()).bulkheads();
        made.add(shapes.drum(axis(chain().plane() + ChainFigures.WIDE / 2 + 0.15), axis(bearings.getLast()),
                round * SHAFT));
        for (final double z : bearings) {
            made.add(shapes.drum(axis(z - JOURNAL_WIDE / 2), axis(z + JOURNAL_WIDE / 2), round));
        }
        for (final PushrodValve valve : new PushrodGear(head).valves()) {
            made.add(new Plate(lobe(valve), List.of(), axis(valve.up(0).z()), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                    LOBE_WIDE).mesh());
        }
        return new Part(head.figures().name() + " camshaft", Group.ENGINE, false, List.of(new Point("front", axis(0)),
                new Point("nose", axis(chain().plane()))), shapes.joined(made), new Made(Material.STEEL, true))
                .as(new EngineParts.BlockCamshaft());
    }

    /** The phaser on its nose, the chain's sprocket on it. */
    Part phaser() {
        final double z = chain().plane();
        return new Part(head.figures().name() + " cam phaser", Group.ENGINE, false,
                List.of(new Point("nose", axis(z))), new Shapes(ROUND).joined(List.of(
                new Sprocket(chain().camTeeth(), chain().cam(), ChainFigures.WIDE + 0.2).mesh(axis(z), 0),
                new Shapes(ROUND).drum(axis(z - AHEAD), axis(z), PHASER))), new Made(Material.STEEL, true))
                .as(new EngineParts.CamPhaser());
    }

    /** How far it has turned with the crank turned {@code turned} degrees on from rest: half as far. */
    Mat4 turned(final double turned) {
        final Vec3 c = axis(0);
        return new Mat4(c).times(new Turned(ALONG, -turned / 2).matrix()).times(new Mat4(c.times(-1)));
    }

    /**
     * How far {@code valve}'s lifter's roller's middle is from its axis, the crank turned {@code turned} from rest: the
     * lobe's base, the roller, and as far as the lifter is up.
     */
    double follows(final PushrodValve valve, final double turned) {
        final RockerLine line = valve.line();
        return line.base() + RockerLine.ROLLER + line.raised(new PushrodGear(head).lift(valve, turned));
    }

    /**
     * The lobe under {@code valve}'s lifter as it stands at rest, round its axis: what its roller, carried round it as
     * far out as it is to be, never cuts into.
     */
    List<Spot> lobe(final PushrodValve valve) {
        final double lean = head.figures().lean(valve.bank());
        final List<Spot> rolled = new ArrayList<>();
        for (int j = 0; j < STEPS; j++) {
            final double body = 360.0 * j / STEPS;
            final double r = follows(valve, 2 * (lean - body));
            rolled.add(new Spot(r * Math.sin(Math.toRadians(body)), r * Math.cos(Math.toRadians(body))));
        }
        final List<Spot> cut = new ArrayList<>();
        for (int j = 0; j < STEPS; j++) {
            final Spot before = rolled.get((j + STEPS - 1) % STEPS);
            final Spot after = rolled.get((j + 1) % STEPS);
            final double du = after.u() - before.u();
            final double dv = after.v() - before.v();
            final double run = Math.hypot(du, dv);
            cut.add(new Spot(rolled.get(j).u() + RockerLine.ROLLER * dv / run,
                    rolled.get(j).v() - RockerLine.ROLLER * du / run));
        }
        return cut;
    }

    private ChainFigures chain() {
        return new ChainFigures(head.figures(), 0);
    }

    private Vec3 axis(final double z) {
        return new Vec3(0, head.pushrod().camshaft(), z);
    }
}
