package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.Sprocket;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.Camshaft;
import melons.innocent.powertrain.parts.Rolled;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
        final double round = head.pushrod().journals().camshaft();
        final List<Camshaft.Length> journals = new ArrayList<>();
        final List<Camshaft.Lobe> lobes = new ArrayList<>();
        final List<Double> bearings = new BlockForm(head.figures()).bulkheads();
        for (final double z : bearings) {
            journals.add(new Camshaft.Length(z - JOURNAL_WIDE / 2, z + JOURNAL_WIDE / 2, round));
        }
        for (final PushrodValve valve : new PushrodGear(head).valves()) {
            lobes.add(new Camshaft.Lobe(valve.up(0).z(), LOBE_WIDE, lobe(valve)));
        }
        return new Camshaft(new Camshaft.Length(chain().plane() + ChainFigures.WIDE / 2 + 0.15, bearings.getLast(),
                round * SHAFT), Optional.empty(), journals, lobes, ROUND, new Made(Material.STEEL, true))
                .part(head.figures().name() + " camshaft", this::axis, List.of(new Point("front", axis(0)),
                        new Point("nose", axis(chain().plane()))), new EngineParts.BlockCamshaft());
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
        return new Rolled(RockerLine.ROLLER).under(rolled);
    }

    private ChainFigures chain() {
        return new ChainFigures(head.figures(), 0);
    }

    private Vec3 axis(final double z) {
        return new Vec3(0, head.pushrod().camshaft(), z);
    }
}
