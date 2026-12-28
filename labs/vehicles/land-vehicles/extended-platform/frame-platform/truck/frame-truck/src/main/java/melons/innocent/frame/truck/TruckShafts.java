package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.JointSize;
import melons.innocent.extended.driveline.MidshipShaft;
import melons.innocent.extended.driveline.MidshipSize;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.extended.driveline.Tubing;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.axles.RollingTruck;
import melons.innocent.frame.truck.model.BeamBar;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Posture;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The shafts from a truck's gearbox to its first driven axle: one would be so long that it whirled. The first ends in a
 * bearing hung under the crossmember behind the gearbox; the last slides in its splines as the axle goes up and down;
 * and where that would still be too long, as on a rigid truck, there is one more between, hung likewise under the
 * crossmember nearest halfway. A shaft of a heavy tractor's size is sold as 13 cm round with
 * a wall of 5 mm, its bearing 6 cm across inside; the rest is estimated.
 *
 * @param truck the frame on its axles
 * @param from  the gearbox's flange
 */
public record TruckShafts(RollingTruck truck, Flange from) {

    /** What they are called: those that end in a bearing, the second with its number after; and the last. */
    public static final String MIDSHIP = "midship shaft";
    public static final String MAIN = "main propeller shaft";
    private static final Shapes SHAPES = new Shapes(24);
    private static final JointSize JOINT = new JointSize(8.3, 7.6, 1.9, 2.9, 1.6, 8.5, 7.4, 7.5);
    private static final Tubing TUBE = new Tubing(6.5, 0.5);
    private static final MidshipSize SIZE = new MidshipSize(JOINT, TUBE, 9, 3, 5.5, 7.6, 1.7, 0.6, 5.5);
    /** How far under its crossmember the first bearing's middle is. */
    private static final double HUNG = 15;
    /** How far under the line from there to the axle the second is, so that the joints at both bend alike. */
    private static final double SUNK = 3.4;
    /** The longest the last may be: at 2.25 m it would whirl at twice what its engine is held to. */
    private static final double LONGEST = 215;

    /** One hung by its back: what it is called, itself, and what it hangs under. */
    private record Hanging(String name, MidshipShaft shaft, GussetedCrossmember under) {
    }

    /** Those that end in a bearing, each driving the next. */
    public List<MidshipShaft> midships() {
        return hung().stream().map(Hanging::shaft).toList();
    }

    /** The last, the truck standing. */
    public PropellerShaft main() {
        return new PropellerShaft(midships().getLast().to(), truck.flange(), new ShaftSize(JOINT, TUBE, 20, 2.7, 23),
                SHAPES);
    }

    /** All of them turned {@code turn} radians, the axle's flange {@code now} there. */
    Posture turned(final Flange now, final double turn) {
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        hung().forEach(one -> all.put(one.name(), new Posture.Placed(one.shaft().mesh(turn))));
        all.put(MAIN, new Posture.Placed(main().mesh(now, turn)));
        return new Posture(all);
    }

    /** How they are joined to what is {@code made}, {@code output} being the gearbox's flange. */
    List<Connection> joined(final InFrame made, final Part output, final String at) {
        final List<Connection> joined = new ArrayList<>();
        Part drives = output;
        String by = at;
        for (final Hanging one : hung()) {
            final Part shaft = one.shaft().part(one.name());
            joined.add(new Connection(one.name(), drives, by, shaft, MidshipShaft.FROM, Joining.BOLTED));
            joined.addAll(held(made, one, shaft));
            drives = shaft;
            by = MidshipShaft.DRIVES;
        }
        final Part last = main().part(MAIN);
        joined.add(new Connection(MAIN, drives, by, last, "driven by", Joining.BOLTED));
        joined.add(new Connection(MAIN + ", back", made.named(truck.driven()), truck.drivenAt(), last, "drives",
                Joining.BOLTED));
        return joined;
    }

    /** How the back of {@code one} is hung. */
    private List<Connection> held(final InFrame made, final Hanging one, final Part shaft) {
        final Part bearing = one.shaft().bearing(one.name() + " bearing");
        final Part cushion = one.shaft().cushion(one.name() + " bearing's rubber");
        final Part hanger = one.shaft().hanger(one.name() + " bearing's hanger", under(one.under()));
        return List.of(new Connection(hanger.name(), made.named(one.under().name()), BeamBar.UNDERSIDE, hanger,
                        MidshipShaft.OVER, Joining.BOLTED),
                new Connection(cushion.name(), hanger, MidshipShaft.BEARING, cushion, MidshipShaft.BEARING,
                        Joining.SEATED),
                new Connection(bearing.name(), cushion, MidshipShaft.BEARING, bearing, MidshipShaft.BEARING,
                        Joining.SEATED),
                new Connection(one.name() + " in its bearing", bearing, MidshipShaft.BEARING, shaft,
                        MidshipShaft.BEARING, Joining.HINGE));
    }

    private List<Hanging> hung() {
        final GussetedCrossmember bar = behindGearbox();
        final MidshipShaft first = new MidshipShaft(from, new Vec3(0, under(bar) - HUNG, bar.along()), SIZE, SHAPES);
        final List<Hanging> all = new ArrayList<>(List.of(new Hanging(MIDSHIP, first, bar)));
        final Vec3 start = first.to().at();
        final Vec3 way = truck.flange().at().minus(start);
        if (way.length() > LONGEST) {
            final GussetedCrossmember next = nearest(start.z() + way.z() / 2);
            final Vec3 held = start.plus(way.times((next.along() - start.z()) / way.z()))
                    .minus(new Vec3(0, SUNK, 0));
            all.add(new Hanging(MIDSHIP + " 2", new MidshipShaft(first.to(), held, SIZE, SHAPES), next));
        }
        return all;
    }

    private GussetedCrossmember behindGearbox() {
        return truck.frame().crossmembers().stream().filter(c -> c.name().equals(TruckFrame.BEHIND_GEARBOX))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("no crossmember behind the gearbox: "
                        + truck.frame().wheelbase()));
    }

    /** The crossmember between that and the first axle's nearest to {@code along}. */
    private GussetedCrossmember nearest(final double along) {
        return truck.frame().crossmembers().stream().filter(c -> c.name().startsWith(TruckFrame.MIDDLE))
                .min(Comparator.comparingDouble(c -> Math.abs(c.along() - along))).orElseThrow();
    }

    private double under(final GussetedCrossmember bar) {
        return truck.frame().middle() + bar.up() - bar.high() / 2;
    }
}
