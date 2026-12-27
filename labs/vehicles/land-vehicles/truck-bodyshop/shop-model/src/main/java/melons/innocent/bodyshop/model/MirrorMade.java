package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.MirrorLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Pressing;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sheet;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A cab's mirrors as pieces: on each door an arm and a housing on that, the right ones said; and in each housing a flat
 * glass and a bulging one, those on the driver's side turned in less than those on the far side, so that the driver
 * sees straight back in both. The driver sits on the left.
 *
 * @param skins what they are on
 * @param is    their figures
 */
record MirrorMade(CabSkins skins, MirrorLines is) {

    static final String ARM = "mirror arm";
    static final String HOUSING = "mirror housing";
    static final String FLAT = "mirror glass";
    static final String WIDE = "convex mirror";
    /** Which side a glass is on, before its name. */
    static final String NEAR = "driver's ";
    static final String FAR = "far ";
    private static final int ROUND = 24;
    private static final double OFF = 0.05;
    /** How far in a housing its glasses' middles are, and how far round what they are turned on is. */
    private static final double IN = 2;
    private static final double BALL = 1.6;
    /** How its shell comes in from its opening to its back: how deep, and how far in all round. */
    private static final List<Spot> BACK = List.of(new Spot(0, 0), new Spot(0.55, 0), new Spot(0.8, 1.2),
            new Spot(0.93, 3), new Spot(1, 5.5));
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** The cab's. */
    MirrorMade(final CabSkins skins) {
        this(skins, new MirrorLines());
    }

    List<Piece> pieces() {
        final Leaf<?> arm = new CabParts.MirrorArm();
        final Leaf<?> housing = new CabParts.MirrorHousing();
        return List.of(new Piece(ARM, Group.TRIM, arm, true, Material.ALUMINIUM, arm()),
                new Piece(HOUSING, Group.TRIM, housing, true, Material.PLASTIC, housing()),
                glass(NEAR + FLAT, new CabParts.MirrorGlass(), is.flat(), false),
                glass(NEAR + WIDE, new CabParts.ConvexMirror(), is.wide(), false),
                glass(FAR + FLAT, new CabParts.MirrorGlass(), is.flat(), true),
                glass(FAR + WIDE, new CabParts.ConvexMirror(), is.wide(), true));
    }

    List<Joint> joints() {
        final Vec3 foot = new Vec3(skins.out(middle().v()) + skin(), middle().v(), middle().u());
        final List<Joint> all = new ArrayList<>(List.of(new Joint(SkinMade.DOOR, ARM, foot, Joining.BOLTED),
                new Joint(ARM, HOUSING, under(), Joining.BOLTED)));
        for (final String side : List.of(NEAR, FAR)) {
            all.add(new Joint(HOUSING, side + FLAT, turned(is.flat()), Joining.BUSHED));
            all.add(new Joint(HOUSING, side + WIDE, turned(is.wide()), Joining.BUSHED));
        }
        return all;
    }

    /** Its foot on the door, the pipe out and up from that, and the plate the housing stands on. */
    private Mesh arm() {
        final double thick = thick(new CabParts.MirrorArm());
        final Vec3 top = under().minus(UP.times(OFF + thick));
        final Vec3 from = new Vec3(skins.out(middle().v()) + skin() + OFF + thick / 2, middle().v(), middle().u());
        final Vec3 out = from.plus(new Vec3(is.arm().out(), 0, 0));
        final Vec3 below = new Vec3(top.x(), middle().v() + 3, top.z());
        final Vec3 along = facing(is.turn(), 1);
        final double half = is.arm().plate() / 2;
        return new Blocks().joined(List.of(
                new SkinForms(skins).side(is.foot(), List.of(), skin() + OFF + thick, thick),
                new BentPipe(new Bends(List.of(from, out, below, top.plus(UP.times(thick / 2))), is.arm().bent())
                        .course(), is.arm().round(), thick, ROUND).mesh(),
                new Plate(List.of(new Spot(-half, -half), new Spot(half, -half), new Spot(half, half),
                        new Spot(-half, half)), List.of(), top.plus(UP.times(thick / 2)), UP.cross(along).unit(),
                        along, thick).mesh()));
    }

    /** A shell round its opening's edge and back from that, closed there; and what its glasses are turned on. */
    private Mesh housing() {
        final double thick = thick(new CabParts.MirrorHousing());
        final List<List<Vec3>> rows = new ArrayList<>();
        for (int k = 0; k <= outline(0).size(); k++) {
            final int at = k % outline(0).size();
            rows.add(BACK.stream().map(b -> in(outline(b.v()).get(at), b.u() * is.deep())).toList());
        }
        final Vec3 way = facing(is.turn(), 1);
        final double last = BACK.getLast().v();
        final List<Mesh> all = new ArrayList<>(List.of(new Sheet(rows, thick).mesh(), new Plate(outline(last),
                List.of(), in(new Spot(0, 0), is.deep()), across(is.turn(), 1), UP, thick).mesh()));
        for (final MirrorLines.Glass glass : List.of(is.flat(), is.wide())) {
            all.add(new Shapes(ROUND).capsule(in(new Spot(0, glass.up()), is.deep() - BALL), turned(glass)
                    .minus(way.times(BALL)), BALL));
        }
        return new Blocks().joined(all);
    }

    /** A glass turned to where the driver sees straight back in it: {@code far} from them or on their own side. */
    private Piece glass(final String name, final Leaf<?> kind, final MirrorLines.Glass is, final boolean far) {
        final int side = far ? 1 : -1;
        final double turn = this.is.aimed(far);
        final Vec3 out = facing(turn, side);
        final Vec3 across = across(turn, side);
        final double thick = thick(kind);
        final Vec3 right = in(new Spot(0, is.up()), IN);
        final Vec3 middle = new Vec3(side * right.x(), right.y(), right.z());
        final double half = is.wide() / 2;
        final double high = is.high() / 2;
        final Traced drawn = new Traced(List.of(-half, half, half, -half), List.of(-high, -high, high, high))
                .rounded(2);
        final Mesh form = new Pressing(spots(drawn), List.of(), s -> middle.plus(across.times(s.u()))
                .plus(UP.times(s.v())).minus(out.times(is.bulge() == 0 ? 0 : is.bulge() - Math.sqrt(is.bulge()
                        * is.bulge() - s.u() * s.u() - s.v() * s.v()))), out, thick, thick, thick, 2.5, 2.5).mesh();
        return new Piece(name, Group.TRIM, kind, false, Material.GLASS, form);
    }

    /** Where the ball a glass is turned on ends, behind it: clear of it by a hair, however thick that is. */
    private Vec3 turned(final MirrorLines.Glass glass) {
        final double thick = Math.max(thick(new CabParts.MirrorGlass()), thick(new CabParts.ConvexMirror()));
        return in(new Spot(0, glass.up()), IN + thick + 3 * OFF);
    }

    /** The middle of the housing's underside, over its arm. */
    private Vec3 under() {
        return in(new Spot(0, -is.half().up()), is.arm().into())
                .minus(UP.times(thick(new CabParts.MirrorHousing()) / 2));
    }

    /** The edge of its opening, as seen across it and up, {@code by} further in. */
    private List<Spot> outline(final double by) {
        final double half = is.half().across() - by;
        final double high = is.half().up() - by;
        return spots(new Traced(List.of(-half, half, half, -half), List.of(-high, -high, high, high))
                .rounded(is.round()));
    }

    /** The place in the housing at {@code on} across it and up from its middle, {@code deep} in. */
    private Vec3 in(final Spot on, final double deep) {
        return new Vec3(is.head().across(), is.head().up(), is.head().along())
                .plus(across(is.turn(), 1).times(on.u())).plus(UP.times(on.v()))
                .minus(facing(is.turn(), 1).times(deep));
    }

    /** The way something turned in by so many degrees from straight back faces, on the right, 1, or the left, -1. */
    private Vec3 facing(final double turn, final int side) {
        return new Vec3(-side * Math.sin(Math.toRadians(turn)), 0, -Math.cos(Math.toRadians(turn)));
    }

    /** And the way across it, away from the cab. */
    private Vec3 across(final double turn, final int side) {
        return new Vec3(side * Math.cos(Math.toRadians(turn)), 0, -Math.sin(Math.toRadians(turn)));
    }

    /** The middle of the arm's foot, along and up. */
    private Spot middle() {
        return new Spot(is.foot().on().stream().mapToDouble(x -> x).average().orElseThrow(),
                is.foot().up().stream().mapToDouble(x -> x).average().orElseThrow());
    }

    private List<Spot> spots(final Traced from) {
        return new SkinForms(skins).drawn(from);
    }

    private double skin() {
        return thick(new CabParts.DoorSkin());
    }

    private double thick(final Leaf<?> part) {
        return skins.cell().thick().of(part);
    }
}
