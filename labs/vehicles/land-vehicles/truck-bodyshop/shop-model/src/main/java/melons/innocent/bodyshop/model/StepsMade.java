package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.StepParts;
import melons.innocent.bodyshop.spec.Steps;
import melons.innocent.frame.spec.StepMounts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck is climbed into by, made from its figures, where it stands in the truck's frame: on each side two
 * hangers of steel, and two treads of aluminium sheet between them.
 *
 * @param steps its figures
 */
public record StepsMade(Steps steps) {

    /** The place on each hanger that is on the rail. */
    public static final String RAIL = "rail";
    static final String LOWER = "lower step";
    static final String UPPER = "upper step";
    private static final double OFF = 0.02;
    /** How far a tread is off a hanger's plate. */
    private static final double GAP = 0.05;
    /** A bolt's head: how far round, how deep; and how far they are off the middle of what they hold. */
    private static final double HEAD = 1.2;
    private static final double DEEP = 0.9;
    private static final double ASIDE = 3;
    private static final int ROUND = 12;
    private static final Vec3 RIGHT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** How they are joined to each other, as parts: there is nothing in the middle to put them together from. */
    public List<Connection> connections() {
        return pieced().connections();
    }

    /** They as pieces, where they stand. */
    Pieced pieced() {
        final List<Piece> pieces = new ArrayList<>();
        final List<Joint> joints = new ArrayList<>();
        final List<Pieced.Held> held = new ArrayList<>();
        final List<String> treads = List.of(LOWER, UPPER);
        for (final StepMounts.Mount mount : steps.mounts().all()) {
            pieces.add(new Piece(mount.name(), new StepParts.StepHanger(), true, Material.STEEL, hanger(mount)));
            held.add(new Pieced.Held(mount.name(), RAIL, new Vec3(web(mount.along()), steps.frame().middle(),
                    mount.along())));
            for (int k = 0; k < treads.size(); k++) {
                joints.add(new Joint(mount.name(), treads.get(k), new Vec3(middle(), steps.ups().get(k)
                        - steps.tread().high() / 2, mount.along()), Joining.BOLTED));
            }
        }
        for (int k = 0; k < treads.size(); k++) {
            pieces.add(new Piece(treads.get(k), Group.TRIM, new StepParts.StepTread(), true, Material.ALUMINIUM,
                    tread(steps.ups().get(k))));
        }
        return new Pieced("What the truck is climbed into by", steps.mounts().all().getFirst().name(), pieces, joints,
                held);
    }

    /** A plate on the rail's web and its bolts, a square pipe out from that, what closes it, and a plate down. */
    private Mesh hanger(final StepMounts.Mount mount) {
        final Steps.Arm arm = steps.arm();
        final double thick = steps.thick().of(new StepParts.StepHanger());
        final double at = mount.along();
        final double from = web(at) + OFF;
        final double out = steps.tread().out();
        final double low = arm.top() - arm.high();
        final double half = arm.wide() / 2;
        final Blocks blocks = new Blocks();
        final List<Mesh> all = new ArrayList<>(List.of(
                blocks.box(from, from + thick, arm.top() - arm.foot(), arm.top(), at - arm.broad() / 2,
                        at + arm.broad() / 2),
                new Plate(box(at, half, low, arm.top()), List.of(box(at, half - thick, low + thick, arm.top() - thick)),
                        RIGHT.times((from + thick + out - thick) / 2), AHEAD, UP, out - from - 2 * thick).mesh(),
                blocks.box(out - thick, out, low, arm.top(), at - half, at + half),
                new Plate(List.of(new Spot(steps.tread().in(), low), new Spot(steps.tread().in(), arm.low() + 1),
                        new Spot(steps.tread().in() + 1, arm.low()), new Spot(out - 1, arm.low()),
                        new Spot(out, arm.low() + 1), new Spot(out, low)), List.of(), AHEAD.times(at), RIGHT, UP,
                        thick).mesh()));
        for (final double up : List.of(arm.top() - arm.foot() + ASIDE, low - 2 * ASIDE)) {
            for (final int side : List.of(1, -1)) {
                all.add(head(new Vec3(from + thick, up, at + side * ASIDE), RIGHT));
            }
        }
        final int away = at == steps.mounts().all().getFirst().along() ? 1 : -1;
        for (final double up : steps.ups()) {
            for (final int side : List.of(1, -1)) {
                all.add(head(new Vec3(middle() + side * ASIDE, up - steps.tread().high() / 2, at + away * thick / 2),
                        AHEAD.times(away)));
            }
        }
        return blocks.joined(all);
    }

    /** A tread, its top {@code up}: slotted, its edges turned down all round. */
    private Mesh tread(final double up) {
        final Steps.Tread is = steps.tread();
        final double thick = steps.thick().of(new StepParts.StepTread());
        final double near = steps.thick().of(new StepParts.StepHanger()) / 2 + GAP;
        final double front = steps.mounts().all().getFirst().along() - near;
        final double back = steps.mounts().all().getLast().along() + near;
        final double low = up - is.high();
        final Blocks blocks = new Blocks();
        return blocks.joined(List.of(
                new Plate(List.of(new Spot(back, is.in()), new Spot(front, is.in()), new Spot(front, is.out()),
                        new Spot(back, is.out())), slots(back, front), UP.times(up - thick / 2), AHEAD, RIGHT, thick)
                        .mesh(),
                blocks.box(is.in(), is.in() + thick, low, up - thick, back, front),
                blocks.box(is.out() - thick, is.out(), low, up - thick, back, front),
                blocks.box(is.in() + thick, is.out() - thick, low, up - thick, front - thick, front),
                blocks.box(is.in() + thick, is.out() - thick, low, up - thick, back, back + thick)));
    }

    /** The slots through a tread, along and across: row by row, every other one half a slot on. */
    private List<List<Spot>> slots(final double back, final double front) {
        final Steps.Tread is = steps.tread();
        final List<List<Spot>> all = new ArrayList<>();
        final double wide = (is.out() - is.in()) / (is.rows() + 0.5);
        final double end = is.slot().along() / 2 + 2;
        for (int row = 0; row < is.rows(); row++) {
            final double across = is.in() + wide * (row + 0.75);
            for (double at = back + end + row % 2 * is.apart() / 2; at <= front - end; at += is.apart()) {
                all.add(new Outlines(ROUND).slot(new Spot(at, across), is.slot().along(), is.slot().across()));
            }
        }
        return all;
    }

    /** A box's outline, along and up. */
    private List<Spot> box(final double at, final double half, final double low, final double high) {
        return List.of(new Spot(at - half, low), new Spot(at + half, low), new Spot(at + half, high),
                new Spot(at - half, high));
    }

    private Mesh head(final Vec3 at, final Vec3 way) {
        return new Shapes(6).drum(at, at.plus(way.times(DEEP)), HEAD);
    }

    private double middle() {
        return (steps.tread().in() + steps.tread().out()) / 2;
    }

    private double web(final double along) {
        return steps.frame().across().at(along).far();
    }
}
