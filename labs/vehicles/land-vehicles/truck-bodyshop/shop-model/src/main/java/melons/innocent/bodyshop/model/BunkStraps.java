package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.BunkLines;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What keeps whoever sleeps in a truck's bed in it as the truck brakes, as pieces, done up: a strap on either side from
 * a tab on the floor to one under a roof bow, in two halves with a buckle between, and a net sewn on behind both.
 *
 * @param inside the figures of the inside it is in
 * @param is     the bed's
 */
record BunkStraps(CabInside inside, BunkLines is) {

    static final String NET = "bunk net";
    private static final String FLOOR = "strap floor anchor";
    private static final String ROOF = "strap roof anchor";
    private static final String LOWER = "lower bunk strap";
    private static final String UPPER = "upper bunk strap";
    private static final String BUCKLE = "bunk strap buckle";
    private static final double HAIR = 0.02;
    /** How far on the floor's tab's plate goes round it, across and along. */
    private static final double ROUND = 1.5;
    private static final double LONG = 6;
    private static final Vec3 OUT = new Vec3(1, 0, 0);

    List<Piece> pieces() {
        final double half = is.strap().size().up() / 2;
        final double buckle = is.strap().buckle();
        return List.of(anchor(FLOOR, floor()), anchor(ROOF, roof()),
                strap(LOWER, foot(), buckle - half), strap(UPPER, buckle + half, top()),
                new Piece(BUCKLE, Group.SEATS, new InsideParts.StrapBuckle(), true, Material.STEEL, buckle()),
                new Piece(NET, Group.SEATS, new InsideParts.BunkNet(), false, Material.PLASTIC, net()));
    }

    List<Joint> joints() {
        final double out = is.strap().out();
        final double half = is.strap().size().up() / 2;
        final double buckle = is.strap().buckle();
        final double sewn = is.net().rows().getFirst();
        return List.of(new Joint(SkinMade.FLOOR, FLOOR, new Vec3(out, inside.floor(), is.strap().along()),
                        Joining.BOLTED),
                new Joint(is.over(), ROOF, new Vec3(out, is.under(out), is.hung())),
                new Joint(FLOOR, LOWER, at(foot()), Joining.BUSHED),
                new Joint(LOWER, BUCKLE, at(buckle - half), Joining.BONDED),
                new Joint(BUCKLE, UPPER, at(buckle + half), Joining.BONDED),
                new Joint(ROOF, UPPER, at(top()), Joining.BUSHED),
                new Joint(LOWER, NET, at(sewn).minus(ahead().times(is.strap().thick() / 2)), Joining.BONDED));
    }

    /** A plate on the floor and a tab up from that. */
    private Mesh floor() {
        final BunkLines.Strap strap = is.strap();
        final double thick = inside.thick(new InsideParts.StrapAnchor());
        final double half = strap.wide() / 2;
        final double floor = inside.floor();
        return new Blocks().joined(List.of(
                new Blocks().box(strap.out() - half - ROUND, strap.out() + half + ROUND, floor, floor + thick,
                        strap.along() - LONG / 2, strap.along() + LONG / 2),
                new Blocks().box(strap.out() - half, strap.out() + half, floor + thick, foot(),
                        strap.along() - thick / 2, strap.along() + thick / 2)));
    }

    /** A tab down from the bow, as wide as that lets it be there and as the strap is at its foot. */
    private Mesh roof() {
        final BunkLines.Strap strap = is.strap();
        final double thick = inside.thick(new InsideParts.StrapAnchor());
        final double half = strap.wide() / 2;
        final double in = strap.out() - half - ROUND;
        final double out = strap.out() + half + ROUND;
        return new Blocks().upright(List.of(new Spot(strap.out() - half, top()), new Spot(strap.out() + half, top()),
                new Spot(out, is.under(out) - HAIR), new Spot(in, is.under(in) - HAIR)), List.of(),
                is.hung() - thick / 2, is.hung() + thick / 2);
    }

    private Piece strap(final String name, final double low, final double high) {
        final double half = is.strap().wide() / 2;
        final double length = at(high).minus(at(low)).length();
        return new Piece(name, Group.SEATS, new InsideParts.BunkStrap(), true, Material.PLASTIC, new Plate(List.of(
                new Spot(-half, 0), new Spot(half, 0), new Spot(half, length), new Spot(-half, length)), List.of(),
                at(low), OUT, way(), is.strap().thick()).mesh());
    }

    private Mesh buckle() {
        final double wide = is.strap().size().across() / 2;
        final double high = is.strap().size().up() / 2 * way().y();
        return new Plate(List.of(new Spot(-wide, -high), new Spot(wide, -high), new Spot(wide, high),
                new Spot(-wide, high)), List.of(), at(is.strap().buckle()), OUT, way(), is.strap().size().along())
                .mesh();
    }

    /** Rows and columns as one, just behind the straps. */
    private Mesh net() {
        final double half = is.strap().wide() / 2;
        final BunkLines.Net net = is.net();
        final double from = net.rows().getFirst();
        final Vec3 middle = new Vec3(0, at(from).y(), at(from).z()).minus(ahead().times(is.strap().thick() + HAIR));
        final List<Double> columns = new ArrayList<>(List.of(half - net.half()));
        columns.addAll(net.columns());
        columns.add(net.half() - half);
        final List<List<Spot>> holes = new ArrayList<>();
        for (int r = 1; r < net.rows().size(); r++) {
            for (int c = 1; c < columns.size(); c++) {
                holes.add(box(columns.get(c - 1) + half, columns.get(c) - half, net.rows().get(r - 1) - from + half,
                        net.rows().get(r) - from - half));
            }
        }
        return new Plate(box(-net.half(), net.half(), -half, net.rows().getLast() - from + half), holes, middle, OUT,
                way(), is.strap().thick()).mesh();
    }

    private List<Spot> box(final double left, final double right, final double low, final double high) {
        return List.of(new Spot(left, low), new Spot(right, low), new Spot(right, high), new Spot(left, high));
    }

    /** How high a strap begins and how high it ends. */
    private double foot() {
        return inside.floor() + is.strap().tab();
    }

    private double top() {
        final double out = is.strap().out() + is.strap().wide() / 2 + ROUND;
        return is.under(out) - is.strap().tab();
    }

    /** The middle of the right strap so far {@code up}. */
    private Vec3 at(final double up) {
        final double share = (up - foot()) / (top() - foot());
        return new Vec3(is.strap().out(), up, is.strap().along() + (is.hung() - is.strap().along()) * share);
    }

    private Vec3 way() {
        return at(top()).minus(at(foot())).unit();
    }

    /** Ahead, square to it. */
    private Vec3 ahead() {
        return OUT.cross(way()).unit();
    }

    private Piece anchor(final String name, final Mesh form) {
        final Leaf<?> kind = new InsideParts.StrapAnchor();
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }
}
