package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.model.EndPlate;
import melons.innocent.frame.model.Fillet;
import melons.innocent.frame.model.Ring;
import melons.innocent.frame.model.Tube;
import melons.innocent.frame.pickup.spec.EngineFoot;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * A crossmember as it is made: its section across from rail to rail ({@link Tube}), fixed to them as its figures say:
 * cut to fit their inner sides and welded round; run through both sides of each, standing a little out, and welded at
 * both; or with a plate at each end, bolted. Its own frame is down the frame's middle, as high as the rails' middles
 * there. Its points: where it meets each rail's inner side; on the front one, where the steering gear is bolted; and on
 * the gearbox's, the middle of its top, which the gearbox rests on; on the engine's, the middle of its front; and on
 * one an engine stands on, where its mounts are.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record Crossbar(PickupFrame frame, Crossmember is) {

    /** The point it meets the right rail at; the left one's is this one's mirror. */
    public static final String RAIL = "rail, right";
    /** The point the front one carries the steering gear at. */
    public static final String GEAR = "steering gear, right";

    /** The point in its middle, which what is slung from it is said about. */
    public static final String MIDDLE = "middle";
    /** The point what holds a front differential is welded about. */
    static final String FRONT = "front";
    /** The point the gearbox rests on. */
    public static final String REST = "gearbox mount";
    /** The point an engine's right mount is bolted down at, on the one it stands on. */
    public static final String ENGINE = "engine mount, right";
    private static final int ROUND = 24;
    /** The most a weld round it reaches along what it joins; else as far as its sheet is thick. */
    private static final double WELD = 0.5;
    /** How far it stands out past the weld, where it goes through a rail. */
    private static final double PROUD = 0.1;
    /** How much wider a bolted one's end plates are than it is, and how high they are. */
    private static final double PLATE_WIDER = 3.2;
    private static final double PLATE_HIGH = 13;

    /** How far out the steering gear is bolted to it; how far its boss's middle is behind it. */
    private static final double GEAR_OUT = 26;
    private static final double GEAR_BOSS = 1.85;

    /** It. */
    public Part part() {
        final double out = inner(0);
        final List<Point> points = new ArrayList<>(List.of(new Point(RAIL, new Vec3(out, 0, 0)),
                new Point("rail, left", new Vec3(-out, 0, 0)), new Point(MIDDLE, new Vec3(0, level(0), 0))));
        if (is.kind() instanceof FrameParts.FrontCrossmember) {
            points.add(new Point(GEAR, behind()));
            points.add(new Point("steering gear, left", new Vec3(-behind().x(), behind().y(), behind().z())));
        }
        if (is.kind() instanceof FrameParts.GearboxCrossmember) {
            points.add(new Point(REST, rest()));
        }
        if (is.kind() instanceof FrameParts.EngineCrossmember) {
            points.add(new Point(FRONT, new Vec3(0, level(0), is.wide() / 2)));
        }
        if (frame.engineRest() instanceof final EngineFoot foot && foot.crossmember().equals(is.name())) {
            final Vec3 right = new Vec3(foot.out(), level(foot.out()) + is.high() / 2, foot.along() - is.along());
            points.add(new Point(ENGINE, right));
            points.add(new Point("engine mount, left", new Vec3(-right.x(), right.y(), right.z())));
        }
        return new Part(is.name(), Group.FRAME, false, points, new Shapes(ROUND).joined(meshes()),
                new Made(Material.STEEL, false)).as(is.kind());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(0, frame.upright().at(is.along()).middle(), is.along());
    }

    /** The middle of its top, in its own frame. */
    public Vec3 rest() {
        return new Vec3(0, level(0) + is.high() / 2, 0);
    }

    /** Where the steering gear's boss is bolted up behind it, on the right, in its own frame. */
    public Vec3 behind() {
        return new Vec3(GEAR_OUT, level(GEAR_OUT), -is.wide() / 2 - GEAR_BOSS);
    }

    /** How high its middle is {@code out} from the frame's middle, in its own frame, but for one run through. */
    private double level(final double out) {
        return new Tube(is, thick(), this::inner, is.level()).level(out);
    }

    /** What it is made of, each a closed form: its section first, then what fixes it. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>();
        final double weld = Math.min(thick(), WELD);
        all.add(new Tube(is, thick(), switch (is.met()) {
            case WELDED -> this::inner;
            case THROUGH -> u -> outer(u) + weld + PROUD;
            case BOLTED -> u -> inner(u) - thick();
        }, is.met() == Crossmember.Met.THROUGH ? outer(0) - inner(0) + is.level() : is.level()).mesh());
        for (final int side : List.of(1, -1)) {
            switch (is.met()) {
                case WELDED -> all.add(weld(this::inner, -1, weld, side));
                case THROUGH -> {
                    all.add(weld(this::inner, -1, weld, side));
                    all.add(weld(this::outer, 1, weld, side));
                }
                case BOLTED -> {
                    all.addAll(new EndPlate(is.wide() + PLATE_WIDER, PLATE_HIGH, thick(), this::inner, side).meshes());
                    all.add(weld(u -> inner(u) - thick(), -1, weld, side));
                }
            }
        }
        return all;
    }

    private Mesh weld(final DoubleUnaryOperator face, final int toward, final double leg, final int side) {
        return new Fillet(new Ring(is.wide(), is.high(), is.round()), face, toward, leg, side).mesh();
    }

    /** How far out the right rail's inner side is, {@code ahead} of its middle. */
    private double inner(final double ahead) {
        return frame.across().at(is.along() + ahead).near();
    }

    /** How far out its outer side is. */
    private double outer(final double ahead) {
        return frame.across().at(is.along() + ahead).far();
    }

    /** How thick its steel is. */
    private double thick() {
        return frame.thick().of(is.kind());
    }
}
