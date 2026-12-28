package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.exhaust.CleanerSize;
import melons.innocent.extended.exhaust.ExhaustBellows;
import melons.innocent.extended.exhaust.ExhaustPipe;
import melons.innocent.extended.exhaust.GasCleaner;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.ExhaustArm;
import melons.innocent.frame.truck.model.RingHanger;
import melons.innocent.frame.truck.spec.ExhaustMounts;
import melons.innocent.frame.truck.spec.HungRing;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.BandJoint;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What takes a truck's burnt gas away: a bellows on its turbocharger, for the engine rocks and the rest does not; a
 * pipe back and in over the clutch's right shoulder, under the cab's floor; down between the gearbox and the right
 * rail, and out under that into the inner side of the one box it is cleaned in, that hung beside the rail close
 * behind the front wheel; and from its rear a pipe back under the rail, and out to the right ahead of the first
 * driven wheels. Bands hold each to the next.
 *
 * <p>The maker's own drawings have the box there, but for how big it is; its pipe goes over the rail in them, for
 * which there is no room under this cab. As for the box, a seller lists one 35.5 in long and 32.2 wide. The pipe to
 * it is 4 in, as sold for such a truck with this engine, the one from it 5 in of 0.065 wall, as the maker asks. The
 * rest is chosen.
 *
 * @param engine the engine, in its frame
 */
public record TruckExhaust(DieselInTruck engine) {

    /** What its parts are called. */
    public static final String BELLOWS = "exhaust bellows";
    public static final String DOWN = "exhaust downpipe";
    public static final String CLEANER = "exhaust box";
    public static final String TAIL = "exhaust tailpipe";
    private static final String TURBINE = " turbine housing";
    private static final double INCH = 2.54;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    /** The pipe to the box, and the one from it: how far round, how thick its wall is, how round it bends. */
    private static final Spot TO = new Spot(4 * INCH / 2, 0.165);
    private static final double BENT = 12;
    private static final double SWEPT = 19;
    private static final double TAIL_WALL = 0.065 * INCH;
    private static final Made STEEL = new Made(Material.STEEL, true);
    /** The bands: the one's rims as wide as the turbocharger's own. */
    private static final BandJoint SMALL = new BandJoint(5.8, 0.6, new Spot(1.6, 0.25), new Spot(0.4, 4.6), 48, STEEL);
    private static final BandJoint LARGE = new BandJoint(7.1, 0.6, new Spot(1.6, 0.25), new Spot(0.4, 4.6), 48, STEEL);
    /** The bellows: how long, and what is folded of it. */
    private static final double LONG = 24;
    private static final ExhaustBellows.Folds FOLDS = new ExhaustBellows.Folds(11, 6.1, 3.5);
    /** The box's middle over the ground, and half its length less an ear. */
    private static final double HIGH = 61;
    private static final double EAR = 1;
    /** How far ahead of the first driven axle the pipe goes out to the side, and how far out it ends. */
    private static final double AHEAD = 82;
    private static final double ENDS = 113;

    /** What gives between the engine and the rest. */
    public ExhaustBellows bellows() {
        return new ExhaustBellows(BELLOWS, new Flange(engine.at(TURBINE, "out"), engine.carrying()
                .way(new Vec3(0, 0, -1))), LONG, TO.u(), 0.1, FOLDS, SMALL);
    }

    /** From there to the box. */
    public ExhaustPipe down() {
        final Flange from = bellows().to();
        final Vec3 to = cleaner().inlet().at();
        return new ExhaustPipe(DOWN, List.of(from.at(), from.at().plus(from.way().times(6)), new Vec3(29.6, 107, -46),
                new Vec3(29.6, 107, -106), new Vec3(26, to.y(), to.z()), to), TO.u(), TO.v(), BENT, SMALL, false);
    }

    /** The box. */
    public GasCleaner cleaner() {
        final List<ExhaustMounts.Arm> arms = mounts().arms();
        final double front = arms.getFirst().along();
        final double rear = arms.getLast().along();
        final Vec3 middle = new Vec3(arms.getFirst().held().out(), HIGH, (front + rear) / 2);
        return new GasCleaner(CLEANER, middle, new CleanerSize((front - rear) / 2 - EAR, 64, 62, 6, 0.3,
                new Spot(17, 0.7), new Spot(50, 17), arms.getFirst().held().up() - HIGH,
                List.of(new Vec3(-37, 3, 5), new Vec3(-27, 3, 5)),
                List.of(new Vec3(-21, -1, -38), new Vec3(-21, -1, -51))),
                new GasCleaner.Joined(TO.u(), TO.v(), BENT, SMALL),
                new GasCleaner.Joined(tailpipe(), TAIL_WALL, SWEPT, LARGE));
    }

    /** On from it to the open air. */
    public ExhaustPipe tail() {
        final Vec3 from = cleaner().outlet().at();
        final ExhaustMounts.Place under = mounts().pipes().getFirst().at();
        final double out = engine.frame().axles().getFirst() + AHEAD;
        return new ExhaustPipe(TAIL, List.of(from, from.minus(new Vec3(0, 0, 9)),
                new Vec3(under.out(), under.up(), from.z() - 38), new Vec3(under.out(), under.up(), out),
                new Vec3(ENDS, under.up(), out)), tailpipe(), TAIL_WALL, SWEPT, LARGE, true);
    }

    /** How long its gas's way is from the turbocharger to the box, in centimetres. */
    public double toBox() {
        return LONG + down().length();
    }

    /** How all of it is joined to the truck {@code made} so far, and to each other. */
    List<Connection> joined(final Platform made) {
        final InFrame frame = new InFrame(made);
        final Part bellows = bellows().part();
        final Part down = down().part(new ServiceParts.Downpipe(), Collections.emptyMap());
        final Part box = cleaner().part();
        final List<HungRing> rings = mounts().pipes();
        final Map<String, Vec3> held = new LinkedHashMap<>();
        rings.forEach(r -> held.put(r.name(), new Vec3(r.at().out(), r.at().up(), r.along())));
        final Part tail = tail().part(new ServiceParts.Tailpipe(), held);
        final List<Connection> joined = new ArrayList<>(List.of(
                bolted(engine.within(made, TURBINE), "out", bellows, ExhaustPipe.FROM),
                bolted(bellows, ExhaustPipe.TO, down, ExhaustPipe.FROM),
                bolted(frame.named(mounts().arms().getFirst().name()), ExhaustArm.BOX, box, GasCleaner.FRONT),
                bolted(frame.named(mounts().arms().getLast().name()), ExhaustArm.BOX, box, GasCleaner.REAR),
                bolted(down, ExhaustPipe.TO, box, GasCleaner.IN),
                bolted(box, GasCleaner.OUT, tail, ExhaustPipe.FROM)));
        rings.forEach(r -> joined.add(bolted(frame.named(r.name()), RingHanger.HELD, tail, r.name())));
        joined.add(banded(bellows, ExhaustPipe.FROM, SMALL, bellows().from()));
        joined.add(banded(down, ExhaustPipe.FROM, SMALL, bellows().to()));
        joined.add(banded(box, GasCleaner.IN, SMALL, cleaner().inlet()));
        joined.add(banded(box, GasCleaner.OUT, LARGE, cleaner().outlet()));
        return joined;
    }

    /** A band round where {@code on} meets the next at {@code point}, there {@code at}. */
    private Connection banded(final Part on, final String point, final BandJoint joint, final Flange at) {
        final String name = on.name() + "'s band, " + point;
        final Vec3 side = Math.abs(at.way().x()) > 0.5 ? new Vec3(0, 1, 0) : OUT;
        return new Connection(name, on, point, joint.part(name, new Vec3(0, 0, 0), at.way(), side), "joint",
                Joining.SEATED);
    }

    private Connection bolted(final Part carrier, final String at, final Part carried, final String to) {
        return new Connection(carried.name() + " on the " + carrier.name(), carrier, at, carried, to, Joining.BOLTED);
    }

    private double tailpipe() {
        return mounts().pipes().getFirst().round();
    }

    private ExhaustMounts mounts() {
        return engine.frame().exhaust();
    }
}
