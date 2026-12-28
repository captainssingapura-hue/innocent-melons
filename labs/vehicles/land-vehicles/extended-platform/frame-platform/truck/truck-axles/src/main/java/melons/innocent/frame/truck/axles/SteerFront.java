package melons.innocent.frame.truck.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Wheel;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.DiscWheel;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.Shackled;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.frame.truck.spec.SteerMounts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's front axle joined to its frame part to part: a spring each side, its front eye in its hanger and its rear
 * one in a shackle; the beam clamped under them, a damper behind each and a rubber stop over it; at each end the
 * wheel's carrier on its king pin, the hub on that with the brake's disc and the wheel, and the caliper with its
 * chamber; and what steers it. It has no anti-roll bar.
 *
 * @param points its points
 */
record SteerFront(SteerPoints points) {

    /** What some of its parts are called. */
    static final String SPRING = "front leaf spring";
    static final String SHACKLE = "front spring shackle";
    static final String DAMPER = "front damper";
    static final String CHAMBER = "front brake chamber";
    private static final int ROUND = 24;
    private static final Making STEEL = new Making(new Made(Material.STEEL, false));
    private static final Making IRON = new Making(new Made(Material.IRON, false));

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    List<Connection> joined(final Platform frame) {
        final Shapes shapes = new Shapes(ROUND);
        final InFrame in = new InFrame(frame);
        final Part beam = new SteerBeam(points, shapes).part();
        final List<Connection> joined = new ArrayList<>(sprung(in, beam, shapes));
        final SteerKnuckle knuckle = new SteerKnuckle(points, shapes);
        final Part carrier = knuckle.carrier();
        final Part pin = new SteerBeam(points, shapes).pin();
        joined.add(new Connection(pin.name(), beam, "king pin, right", pin, "beam", Joining.SEATED));
        joined.add(new Connection(carrier.name(), beam, "king pin, right", carrier, "king pin", Joining.HINGE));
        joined.addAll(ended(carrier, shapes));
        joined.addAll(steered(in, carrier, knuckle, shapes));
        return joined;
    }

    /** The springs from the frame, the beam on them, what clamps it, its stops and its dampers. */
    private List<Connection> sprung(final InFrame frame, final Part beam, final Shapes shapes) {
        final Part spring = spring();
        final Part shackle = shackle(shapes);
        final Part clamps = new Clamped(points, shapes).part();
        final Part damper = new EyedDamper(points.damperFoot(), points.damperTop(), points.axle().damper(), shapes)
                .part(DAMPER);
        final SteerMounts mounts = points.mounts();
        return List.of(
                new Connection(SPRING + ", front eye", frame.named(mounts.front().name()), "bolt", spring, "front eye",
                        Joining.BUSHED),
                new Connection(SHACKLE + ", pivot", frame.named(mounts.back().name()), "bolt", shackle, "pivot",
                        Joining.BUSHED),
                new Connection(SPRING + ", rear eye", shackle, "eye", spring, "rear eye", Joining.BUSHED),
                new Connection("front axle on its springs", spring, "pad", beam, "pad, right", Joining.BOLTED),
                new Connection(clamps.name(), beam, "pad, right", clamps, "pad", Joining.BOLTED),
                new Connection(Clamped.STOP, clamps, "stop", new Clamped(points, shapes).stop(), "post",
                        Joining.BOLTED),
                new Connection(DAMPER + ", foot", beam, "damper, right", damper, "foot", Joining.BUSHED),
                new Connection(DAMPER + ", top", frame.named(mounts.damper().name()), "stud", damper, "top",
                        Joining.BUSHED));
    }

    private Part spring() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front eye", points.frontEye());
        named.put("pad", points.seat());
        named.put("rear eye", points.rearEye());
        return STEEL.part(SPRING, Group.SPRINGS, true, named, points.spring().mesh(points.standing()))
                .as(new AxleParts.LeafSpring());
    }

    private Part shackle(final Shapes shapes) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pivot", points.pivot());
        named.put("eye", points.rearEye());
        return STEEL.part(SHACKLE, Group.LINKS, true, named, new Shackled(points.pivot(), points.rearEye(),
                points.axle().spring().wide() / 2, points.axle().held(), shapes).mesh())
                .as(new AxleParts.SpringShackle());
    }

    /** What is at its end, from {@code carrier} out. */
    private List<Connection> ended(final Part carrier, final Shapes shapes) {
        final TruckHub by = points.axle().hub();
        final AirBrake brake = points.axle().brake();
        final Part hub = made(IRON, "front hub", Group.CARRIERS, new AxleParts.WheelHub(), by.mesh(points.wheel(),
                shapes), Map.entry("carrier", points.hub()), Map.entry("disc", points.disc()),
                Map.entry("wheel", points.hubFace()));
        final Part disc = made(new Making(new Made(Material.IRON, true)), "front brake disc", Group.BRAKES,
                new AxleParts.BrakeDisc(), brake.disc(points.disc(), by.seat() + points.axle().disc(), by.hat()),
                Map.entry("hub", points.disc()));
        final Vec3 on = brake.chamber(points.disc());
        final Part caliper = made(IRON, "front brake caliper", Group.CALIPERS, new AxleParts.BrakeCaliper(),
                brake.caliper(points.disc(), shapes), Map.entry("carrier", points.caliper()),
                Map.entry("chamber", on));
        final Part chamber = made(STEEL, CHAMBER, Group.CALIPERS, new AxleParts.BrakeChamber(),
                brake.chambered(on, shapes), Map.entry("caliper", on));
        final Wheel wheel = new Wheel(points.axle().tyre(), points, shapes, new DiscWheel(shapes, 0.9, by.wheel(),
                by.pilot() + 0.1, by.studs(), by.circle(), 1.3));
        final Part rim = wheel.wheel();
        final Part tyre = made(new Making(new Made(Material.RUBBER, true)), "front tyre", Group.TYRES,
                new AxleParts.Tyre(), points.axle().ribs().mesh(points.wheel()),
                Map.entry("rim", points.wheel()));
        return List.of(new Connection("front hub bearing", carrier, "hub", hub, "carrier", Joining.HINGE),
                new Connection(disc.name(), hub, "disc", disc, "hub", Joining.BOLTED),
                new Connection(caliper.name(), carrier, "caliper", caliper, "carrier", Joining.BOLTED),
                new Connection(CHAMBER, caliper, "chamber", chamber, "caliper", Joining.BOLTED),
                new Connection(rim.name(), hub, "wheel", rim, "hub", Joining.BOLTED),
                new Connection("front tyre", rim, "tyre", tyre, "rim", Joining.SEATED));
    }

    @SafeVarargs
    private Part made(final Making of, final String name, final Group group, final Leaf<?> kind, final Mesh form,
                      final Map.Entry<String, Vec3>... at) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Map.Entry<String, Vec3> one : at) {
            named.put(one.getKey(), one.getValue());
        }
        return of.part(name, group, true, named, form).as(kind);
    }

    private List<Connection> steered(final InFrame frame, final Part carrier, final SteerKnuckle knuckle,
                                     final Shapes shapes) {
        final SteerGear by = new SteerGear(points, shapes);
        final Part gear = by.gear();
        final Part pitman = by.pitman();
        final Part drag = by.drag();
        final Part arm = knuckle.arm();
        final Part tieArm = knuckle.tieArm();
        return List.of(new Connection(gear.name(), frame.named("rail"), SteerMounts.GEAR, gear, "rail, right",
                        Joining.BOLTED),
                new Connection(pitman.name(), gear, "shaft", pitman, "shaft", Joining.BOLTED),
                new Connection(drag.name() + ", front", pitman, "ball", drag, "pitman arm", Joining.BALL_JOINT),
                new Connection(arm.name(), carrier, "steering arm", arm, "carrier, right", Joining.BOLTED),
                new Connection(drag.name() + ", back", arm, "ball", drag, "steering arm", Joining.BALL_JOINT),
                new Connection(tieArm.name(), carrier, "tie rod arm", tieArm, "carrier", Joining.BOLTED),
                new Connection(SteerGear.TIE, tieArm, "ball", by.tie(), "end, right", Joining.BALL_JOINT));
    }
}
