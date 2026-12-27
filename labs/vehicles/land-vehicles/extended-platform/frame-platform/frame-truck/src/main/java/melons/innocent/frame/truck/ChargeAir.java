package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.ChargeCooler;
import melons.innocent.extended.cooling.ChargePipe;
import melons.innocent.extended.cooling.ChargeSize;
import melons.innocent.extended.cooling.RadiatorSupport;
import melons.innocent.extended.engine.HoseJoint;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck's engine's air goes through from its turbocharger to its inlet manifold: a pipe on the right, over the
 * frame and past the radiator; ahead of that, its cooler; and a pipe back on the left, and behind the fan to the
 * engine. Each is joined to the next by a short hose with two clamps, so the engine may rock.
 *
 * <p>Listed for the long sleeper tractor: a core 34.5 in high, 32.6 wide and 2.25 deep, and pipes of 4 in. The rest
 * is chosen, its necks as high as lets them past the frame's horns.
 *
 * @param engine the engine, in its frame
 * @param held   on the right of what the radiator is in, what the cooler is bolted on
 */
public record ChargeAir(DieselInTruck engine, Vec3 held) {

    /** What the pipes are called. */
    public static final String HOT = "hot charge air pipe";
    public static final String COLD = "cold charge air pipe";
    private static final double INCH = 2.54;
    private static final double ROUND = 4 * INCH / 2;
    private static final double WALL = 0.2;
    /** How far out the pipes pass the radiator, and how far over its middle. */
    private static final double OUT = 61;
    private static final double UP = 24;
    private static final double GAP = 0.8;
    /** How far from the turbocharger the first begins, its hose widening between the two, and how round it bends. */
    private static final double WIDENS = 2.5;
    private static final double BENT = 8;
    /** How far ahead of the front axle the hot one has come up level, and the cold one crosses behind the fan. */
    private static final double LEVEL = 70;
    private static final double BEHIND_FAN = 75.4;
    /** How far round the turbocharger's mouth is outside, and the lip of the manifold's. */
    private static final double PRESSED = 3.5;
    private static final double LIP = 5.65;
    private static final String COVER = " compressor cover";
    private static final String MANIFOLD = " inlet manifold";
    private static final String TO = "to";
    private static final String NEXT = "next";

    /** The cooler. */
    public ChargeCooler cooler() {
        final ChargeSize size = new ChargeSize(32.6 * INCH / 2, 34.5 * INCH, 2.25 * INCH, 34, 0.9, 11, 25, 7, 0.4,
                new ChargeSize.Neck(OUT, UP, ROUND, 6), new ChargeSize.Lugs(held.x(), 36, 1.1), 2.4);
        return new ChargeCooler(new Vec3(0, held.y(), held.z() + size.stood() + size.front() / 2), size);
    }

    /** From the turbocharger, whose mouth is to the right, to the cooler. */
    public ChargePipe hot() {
        final Flange from = mouth();
        final Vec3 begun = from.at().plus(from.way().times(WIDENS));
        final Vec3 to = cooler().neck(1).at();
        return new ChargePipe(HOT, List.of(begun, new Vec3(OUT, begun.y(), begun.z()), new Vec3(OUT, to.y(), LEVEL),
                to.minus(new Vec3(0, 0, GAP))), ROUND, WALL, BENT);
    }

    /** From the cooler to the inlet manifold, whose mouth is ahead. */
    public ChargePipe cold() {
        final Vec3 from = cooler().neck(-1).at().minus(new Vec3(0, 0, GAP));
        final Flange to = manifold();
        final Vec3 ahead = to.at().plus(to.way().times((BEHIND_FAN - to.at().z()) / to.way().z()));
        return new ChargePipe(COLD, List.of(from, new Vec3(from.x(), from.y(), BEHIND_FAN), ahead,
                to.at().plus(to.way().times(GAP))), ROUND, WALL, 6.2);
    }

    private Flange mouth() {
        return new Flange(engine.at(COVER, "out"), engine.carrying().way(new Vec3(1, 0, 0)));
    }

    private Flange manifold() {
        return new Flange(engine.at(MANIFOLD, "in"), engine.carrying().way(new Vec3(0, 0, 1)));
    }

    /** How all of it is joined to the engine in {@code made} and to what the radiator is {@code in}. */
    List<Connection> joined(final Platform made, final Part in) {
        final List<Connection> joined = new ArrayList<>(cooler().joined(in, RadiatorSupport.FACE));
        final Part tanks = joined.getFirst().carried();
        final Part hot = hot().part();
        final Part cold = cold().part();
        final Vec3 back = new Vec3(0, 0, -1);
        final double thick = 0.5;
        final Spot hose = new Spot(9, thick);
        joined.addAll(hosed(HOT + "'s first hose", engine.within(made, COVER), "out", mouth(),
                joint(PRESSED, ROUND, new Spot(6.8, thick), WIDENS)));
        joined.add(new Connection(HOT, joined.getLast().carrier(), NEXT, hot, "from", Joining.SEATED));
        joined.addAll(hosed(HOT + "'s second hose", hot, TO, new Flange(hot().corners().getLast(), back.times(-1)),
                joint(ROUND, ROUND, hose, GAP)));
        joined.add(new Connection(HOT + " on the cooler", joined.getLast().carrier(), NEXT, tanks, "in",
                Joining.SEATED));
        joined.addAll(hosed(COLD + "'s first hose", tanks, "out", cooler().neck(-1), joint(ROUND, ROUND, hose, GAP)));
        joined.add(new Connection(COLD, joined.getLast().carrier(), NEXT, cold, "from", Joining.SEATED));
        joined.addAll(hosed(COLD + "'s second hose", cold, TO, new Flange(cold().corners().getLast(),
                manifold().way().times(-1)), joint(ROUND, LIP, new Spot(6.4, thick), GAP)));
        joined.add(new Connection(COLD + " on the engine", joined.getLast().carrier(), NEXT, engine.within(made,
                MANIFOLD), "in", Joining.SEATED));
        return joined;
    }

    private HoseJoint joint(final double first, final double second, final Spot hose, final double gap) {
        return new HoseJoint(new Spot(first, second), hose, gap, new Spot(1.2, 0.1), 48, Group.COOLING,
                new Made(Material.RUBBER, false), new Made(Material.STEEL, true));
    }

    /** A hose on {@code on} at {@code at}, whose end is {@code end}, and its clamps: the hose carries the last. */
    private List<Connection> hosed(final String name, final Part on, final String at, final Flange end,
                                   final HoseJoint joint) {
        final Part hose = joint.hose(name, end.at(), end.way());
        final List<Connection> joined = new ArrayList<>(List.of(new Connection(name, on, at, hose, "on",
                Joining.SEATED)));
        for (int k = 1; k <= 2; k++) {
            final String clamped = "clamp " + k;
            joined.add(new Connection(name + ", " + clamped, hose, clamped, joint.clamp(name + "'s " + clamped, k,
                    hose.point(clamped).at(), end.way()), "on", Joining.SEATED));
        }
        return joined;
    }
}
