package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.AirChamber;
import melons.innocent.frame.axles.TwinWheels;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Mirrored;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.parts.moving.Moved;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What is at each end of a trailer's axle: its hub, a drum brake with its cam and what turns that, two wheels back to
 * back and their tyres. The chamber that works the brake stands inboard over the tube, between the sliding frame's
 * channels.
 *
 * @param points where all of it is
 * @param which  which axle it is, the first nought
 * @param called what the names of its parts begin with
 */
record TrailerEnds(TrailerPoints points, int which, String called) {

    static final String HUB = "hub";
    static final String DRUM = "brake drum";
    static final String PLATE = "brake plate";
    static final String CAM = "brake camshaft";
    static final String LEVER = "slack adjuster";
    static final String CHAMBER = "brake chamber";
    static final String SPRING = "brake spring";
    /** All that goes round with the wheels. */
    static final List<String> TURNING = List.of(HUB, DRUM, TwinWheels.INNER, TwinWheels.OUTER, TwinWheels.INNER_TYRE,
            TwinWheels.OUTER_TYRE);
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Shapes SHAPES = new Shapes(32);
    /** How deep a drum is, as listed for one like it. */
    private static final double DEEP = 26.8;
    /** Where the chamber's near end is, ahead of the axle; the plate it is bolted on; its rod,
                and what that ends in. */
    private static final double FACE = -4.5;
    private static final double THICK = 1;
    private static final double ROD = 0.8;
    private static final double CLEVIS = 1.1;
    /** The plate that holds the camshaft's inner end: how far out of the lever's middle it is. */
    private static final double STAY = 4.6;

    /** What is welded on the axle's tube at both its ends: what the hubs turn on, and what the brakes are held by. */
    List<Mesh> onTube(final double reach, final double tube, final double bored) {
        final Vec3 at = points.inner(which);
        final List<Mesh> all = new ArrayList<>(List.of(points.hub().spindle(at, at.x() - reach, tube, bored),
                bracket(), stay()));
        all.addAll(all.stream().map(m -> new Mirrored(m).mesh()).toList());
        return all;
    }

    /** Where on the right each of its parts is joined to the tube, by what that is called there. */
    Map<String, Vec3> tubed() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(HUB, points.inner(which));
        named.put(PLATE, plated());
        named.put(CHAMBER, faced());
        return named;
    }

    /** How they are joined to the {@code axle}'s tube. */
    List<Connection> joined(final Part axle) {
        final Vec3 at = points.inner(which);
        final Vec3 face = at.plus(ACROSS.times(points.hub().by().face()));
        final TwinWheels wheels = points.wheels(called);
        final Part hub = part(HUB, Material.IRON, Group.CARRIERS, new AxleParts.WheelHub(),
                points.hub().mesh(at, SHAPES), entry("axle", at), entry("drum", face), entry(TwinWheels.INNER,
                at.plus(ACROSS.times(wheels.mount()))), entry(TwinWheels.OUTER, wheels.between(at)));
        final Part drum = part(DRUM, Material.IRON, Group.BRAKES, new AxleParts.BrakeDrum(),
                points.brake().drum(at, points.hub(), DEEP), entry("hub", face));
        final List<Connection> all = new ArrayList<>(List.of(
                new Connection(hub.name(), axle, HUB + ", right", hub, "axle", Joining.HINGE),
                new Connection(drum.name(), hub, "drum", drum, "hub", Joining.BOLTED)));
        all.addAll(wheels.joined(hub, at));
        all.addAll(braked(axle));
        return all;
    }

    /** The brake in the drum, and what works it. */
    private List<Connection> braked(final Part axle) {
        final DrumBrake by = points.brake();
        final Vec3 at = points.lined(which);
        final Vec3 behind = at.minus(AHEAD.times(BrakeCam.BEHIND));
        final Part plate = part(PLATE, Material.STEEL, Group.CALIPERS, new AxleParts.BrakePlate(),
                by.plate(at, TrailerPoints.TUBE), entry("axle", plated()), entry("upper", by.pin(at, true)),
                entry("lower", by.pin(at, false)), entry("cam", behind));
        final Part cam = part(CAM, Material.STEEL, Group.CALIPERS, new AxleParts.BrakeCamshaft(), by.cam().mesh(at),
                entry("plate", behind), entry("lever", by.cam().lever(at)));
        final Part lever = part(LEVER, Material.IRON, Group.CALIPERS, new AxleParts.SlackAdjuster(),
                by.cam().levered(at), entry("cam", by.cam().lever(at)), entry("rod", by.cam().pin(at)));
        final Part chamber = part(CHAMBER, Material.STEEL, Group.CALIPERS, new AxleParts.BrakeChamber(), chambered(),
                entry("axle", faced()), entry("lever", by.cam().pin(at)));
        final Part spring = part(SPRING, Material.STEEL, Group.CALIPERS, new AxleParts.BrakeSpring(), by.spring(at),
                entry("upper", by.hook(at, true)), entry("lower", by.hook(at, false)));
        final List<Connection> all = new ArrayList<>(List.of(
                new Connection(plate.name(), axle, PLATE + ", right", plate, "axle", Joining.WELDED),
                new Connection(cam.name(), plate, "cam", cam, "plate", Joining.HINGE),
                new Connection(lever.name(), cam, "lever", lever, "cam", Joining.SPLINED),
                new Connection(chamber.name(), axle, CHAMBER + ", right", chamber, "axle", Joining.BOLTED),
                new Connection(chamber.name() + ", rod", lever, "rod", chamber, "lever", Joining.HINGE)));
        for (final boolean over : List.of(true, false)) {
            final String said = over ? "upper" : "lower";
            final Vec3 pin = by.pin(at, over);
            final Part shoe = part(said + " brake shoe", Material.STEEL, Group.CALIPERS, new AxleParts.BrakeShoe(),
                    by.shoe(at, over), entry("pin", pin), entry("lining", at), entry("spring", by.hook(at, over)));
            final Part lining = part(said + " brake lining", Material.PLASTIC, Group.CALIPERS,
                    new AxleParts.BrakeLining(), by.lining(at, over), entry("shoe", at));
            all.add(new Connection(shoe.name(), plate, said, shoe, "pin", Joining.HINGE));
            all.add(new Connection(lining.name(), shoe, "lining", lining, "shoe", Joining.BOLTED));
            all.add(new Connection(spring.name() + ", " + said, shoe, "spring", spring, said, Joining.SEATED));
        }
        return all;
    }

    /** The chamber, its rod out behind it, and what that takes the lever's pin between. */
    private Mesh chambered() {
        final AirChamber air = points.air();
        final Vec3 face = faced();
        final Vec3 pin = points.brake().cam().pin(points.lined(which));
        final Moved turned = new Moved(p -> face.plus(new Vec3(p.z(), p.y(), -p.x())));
        final List<Mesh> made = new ArrayList<>(List.of(new Merged(List.of(new Merged.Placed(air.mesh(new Vec3(0, 0,
                0),
                SHAPES), turned.placing()))).mesh(), SHAPES.drum(face.plus(AHEAD.times(0.2)),
                pin.plus(AHEAD.times(2.1)), ROD), SHAPES.box(pin.plus(AHEAD.times(2.1)), 2 * CLEVIS + 0.5, 2.2, 0.6),
                SHAPES.drum(pin.minus(ACROSS.times(CLEVIS + 0.6)), pin.plus(ACROSS.times(CLEVIS + 0.6)),
                        BrakeCam.PIN)));
        for (final int side : List.of(1, -1)) {
            made.add(SHAPES.box(pin.plus(new Vec3(side * CLEVIS, 0, 0.5)), 0.5, 2.2, 3));
        }
        return SHAPES.joined(made);
    }

    /** What the chamber is bolted on: a plate up from the tube, its rod through it. */
    private Mesh bracket() {
        final Vec3 face = faced();
        final double low = points.axle(which).y() + 3 - face.y();
        return new Plate(List.of(new Spot(-4.5, low), new Spot(4.5, low), new Spot(5.4, 4.6), new Spot(3.4, 6.6),
                new Spot(-3.4, 6.6), new Spot(-5.4, 4.6)), List.of(new Outlines(24).circle(new Spot(0, 0),
                ROD + 0.5)),
                face.minus(AHEAD.times(THICK / 2)), ACROSS, UP, THICK).mesh();
    }

    /** What holds the camshaft near its lever: a plate behind the tube. */
    private Mesh stay() {
        final Vec3 lever = points.brake().cam().lever(points.lined(which));
        final double tube = BrakeCam.BEHIND - 5;
        return new Plate(List.of(new Spot(-1.6, -3.1), new Spot(tube, -3.4), new Spot(tube, 3.4), new Spot(-1.6, 3.1),
                new Spot(-3.1, 1.6), new Spot(-3.1, -1.6)), List.of(new Outlines(32).circle(new Spot(0, 0),
                BrakeCam.SHAFT + 0.05)), lever.plus(ACROSS.times(STAY)), AHEAD, UP, 1.2).mesh();
    }

    /** The middle of the chamber's near end; and of the brake's plate's near side. */
    private Vec3 faced() {
        final Vec3 pin = points.brake().cam().pin(points.lined(which));
        return new Vec3(pin.x(), pin.y(), points.axle(which).z() + FACE);
    }

    private Vec3 plated() {
        return points.brake().plated(points.lined(which));
    }

    @SafeVarargs
    private Part part(final String name, final Material of, final Group group, final Leaf<?> kind, final Mesh form,
                      final Map.Entry<String, Vec3>... at) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Map.Entry<String, Vec3> one : at) {
            named.put(one.getKey(), one.getValue());
        }
        return new Making(new Made(of, of == Material.PLASTIC)).part(called + name, group, true, named, form).as(kind);
    }

    private Map.Entry<String, Vec3> entry(final String name, final Vec3 at) {
        return Map.entry(name, at);
    }
}
