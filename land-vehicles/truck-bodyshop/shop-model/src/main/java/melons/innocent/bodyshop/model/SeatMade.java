package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.bodyshop.spec.SeatLines;
import melons.innocent.bodyshop.spec.Traced;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Material;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's seat as pieces, the right one: a pan of sheet that slides on its tracks, the back's frame bolted to that,
 * a cushion of foam on either, and an arm rest on each side of the back; on its stand.
 *
 * @param inside the figures of the inside it is in
 */
record SeatMade(CabInside inside) {

    static final String PAN = "seat pan";
    static final String FRAME = "seat back frame";
    static final String CUSHION = "seat cushion";
    static final String BACK = "seat back cushion";
    static final String INNER = "inner arm rest";
    static final String OUTER = "outer arm rest";
    private static final int ROUND = 24;
    /** How far the pan goes on behind the cushion, and how far short of the cushion's front it ends. */
    private static final double BEHIND = 9;
    private static final double SHORT = 1;
    /** How far in from the pan's ends its runners are. */
    private static final double RUNNER = 3;
    /** The cheeks the back is bolted to the pan by: along the back, and ahead of it. */
    private static final List<Spot> CHEEK = List.of(new Spot(-4, 0), new Spot(14, 0), new Spot(14, 1.5),
            new Spot(3, 9), new Spot(-4, 9));
    /** An arm rest's pin: how far round, how far behind the back's front its middle is. */
    private static final double PIN = 0.9;
    private static final double AFT = 1;
    /** How far off the frame's foot and off its top the back cushion ends. */
    private static final double FOOT = 2;
    private static final double HAIR = 0.05;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>(stand().pieces());
        all.addAll(List.of(steel(PAN, new InsideParts.SeatPan(), pan()),
                steel(FRAME, new InsideParts.SeatBackFrame(), frame()),
                foam(CUSHION, new InsideParts.SeatCushion(), cushion()),
                foam(BACK, new InsideParts.BackCushion(), back()),
                foam(INNER, new InsideParts.ArmRest(), rest(-1)),
                foam(OUTER, new InsideParts.ArmRest(), rest(1))));
        return all;
    }

    List<Joint> joints() {
        final SeatLines seat = seat();
        final double half = seat.back().wide() / 2;
        final Vec3 pin = at(seat.leant(seat.rest().up(), -AFT));
        final List<Joint> all = new ArrayList<>(stand().joints());
        all.addAll(List.of(
                new Joint(SeatStandMade.TRACKS, PAN, at(seat.sat().minus(new Place(-seat.stand().track().half(),
                        seat.stand().track().under(), 0))), Joining.SLIDING),
                new Joint(PAN, CUSHION, at(seat.cushioned(seat.cushion().length() / 2, 0)), Joining.SEATED),
                new Joint(PAN, FRAME, at(seat.cushioned(1 - BEHIND / 2, 0)).plus(OUT.times(half)), Joining.BOLTED),
                new Joint(FRAME, BACK, at(seat.leant(seat.back().high() / 2, 0)), Joining.SEATED),
                new Joint(FRAME, INNER, pin.minus(OUT.times(half)), Joining.HINGE),
                new Joint(FRAME, OUTER, pin.plus(OUT.times(half)), Joining.HINGE)));
        return all;
    }

    /** The sheet under the cushion, two runners down from that, and a strip under each that slides on its track. */
    private Mesh pan() {
        final SeatLines seat = seat();
        final double thick = inside.thick(new InsideParts.SeatPan());
        final double half = seat.back().wide() / 2;
        final double front = seat.cushion().length() - SHORT;
        final Vec3 way = at(seat.cushioned(1, 0)).minus(at(seat.cushioned(0, 0)));
        final double wide = seat.stand().track().wide();
        final double foot = seat.sat().up() - seat.stand().track().under();
        final double low = foot + thick;
        final Vec3 back = at(seat.cushioned(RUNNER - BEHIND, -thick));
        final Vec3 end = at(seat.cushioned(front - RUNNER, -thick));
        final List<Spot> runner = List.of(new Spot(back.z(), low), new Spot(end.z(), low), new Spot(end.z(), end.y()),
                new Spot(back.z(), back.y()));
        final double off = seat.stand().track().half();
        return new Blocks().joined(List.of(
                new Plate(List.of(new Spot(-half, -BEHIND), new Spot(half, -BEHIND), new Spot(half, front),
                        new Spot(-half, front)), List.of(), at(seat.cushioned(0, -thick / 2)), OUT, way, thick).mesh(),
                new Plate(runner, List.of(), new Vec3(middle() - off, 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(runner, List.of(), new Vec3(middle() + off, 0, 0), AHEAD, UP, thick).mesh(),
                new Blocks().box(middle() - off - wide / 2, middle() - off + wide / 2, foot, low, back.z(), end.z()),
                new Blocks().box(middle() + off - wide / 2, middle() + off + wide / 2, foot, low, back.z(), end.z())));
    }

    /** The sheet behind the back, narrower where the head is, and a cheek on either side of its foot. */
    private Mesh frame() {
        final SeatLines.Back back = seat().back();
        final double thick = inside.thick(new InsideParts.SeatBackFrame());
        final double half = back.wide() / 2;
        final double head = back.head() / 2;
        final Traced drawn = new Traced(List.of(-half, half, half, head, -head, -half),
                List.of(0.0, 0.0, back.from(), back.high(), back.high(), back.from())).rounded(1.5);
        final List<Spot> cheek = CHEEK.stream().map(s -> s.v() == 0 ? new Spot(s.u(), -thick) : s).toList();
        final double off = half + thick / 2;
        return new Blocks().joined(List.of(
                new Plate(spots(drawn), List.of(), at(seat().leant(0, -thick / 2)), OUT, up(), thick).mesh(),
                new Plate(cheek, List.of(), at(seat().leant(0, 0)).plus(OUT.times(off)), up(), ahead(), thick).mesh(),
                new Plate(cheek, List.of(), at(seat().leant(0, 0)).minus(OUT.times(off)), up(), ahead(), thick)
                        .mesh()));
    }

    /** Higher at its sides than between them, and round at its ends. */
    private Mesh cushion() {
        final SeatLines.Cushion is = seat().cushion();
        final double half = is.wide() / 2;
        final List<Spot> right = List.of(new Spot(0, 1), new Spot(half - 13, 1.02), new Spot(half - 8, 1.12),
                new Spot(half - 2.4, 1.18), new Spot(half - 0.8, 1.06), new Spot(half, 0.76));
        final List<Spot> over = new ArrayList<>(right.reversed().stream().map(s -> new Spot(-s.u(), s.v())).toList());
        over.addAll(right.subList(1, right.size()));
        final List<Stuffed.Stop> all = over.stream().map(s -> {
            final double deep = s.v() * is.thick() / 2;
            return new Stuffed.Stop(at(seat().cushioned(is.length() / 2, deep)).plus(OUT.times(s.u())),
                    is.length() / 2 - (s.v() < 1 ? 1.5 : 0), deep);
        }).toList();
        final Vec3 way = at(seat().cushioned(1, 0)).minus(at(seat().cushioned(0, 0)));
        return new Stuffed(way, way.cross(OUT), all).mesh();
    }

    /** As wide as the frame lets it at its foot, wider between that and the shoulders, narrow at the head. */
    private Mesh back() {
        final SeatLines.Back back = seat().back();
        final double foot = back.wide() / 2 - 0.6;
        final double wide = seat().cushion().wide() / 2;
        final double head = back.head() / 2 + 1.5;
        final double deep = back.thick() / 2;
        final List<Stuffed.Stop> all = new ArrayList<>();
        stop(all, FOOT, foot - 1, 0.7 * deep);
        stop(all, FOOT + 3, foot, deep);
        stop(all, 15, foot, deep);
        stop(all, 20, wide - 0.2, deep);
        stop(all, 45, wide, deep);
        stop(all, back.from() - 2, wide - 1.4, 0.92 * deep);
        stop(all, back.from() + 7, head + 3, 0.86 * deep);
        stop(all, back.from() + 14, head + 0.5, 0.92 * deep);
        stop(all, back.high() - 1, head, 0.88 * deep);
        stop(all, back.high() + 1.5, head - 1.5, 0.6 * deep);
        return new Stuffed(OUT, ahead(), all).mesh();
    }

    private void stop(final List<Stuffed.Stop> all, final double up, final double wide, final double deep) {
        all.add(new Stuffed.Stop(at(seat().leant(up, deep)), wide, deep));
    }

    /** The one on the inner side, -1, or the outer, 1: a pad straight ahead from its pin, level. */
    private Mesh rest(final int side) {
        final SeatLines.Rest rest = seat().rest();
        final Vec3 pin = at(seat().leant(rest.up(), -AFT));
        final Vec3 middle = pin.plus(OUT.times(side * rest.out()));
        final double wide = rest.wide() / 2;
        final double deep = rest.deep() / 2;
        final double back = -deep;
        final double front = rest.length() - deep;
        final List<Stuffed.Stop> pad = List.of(
                new Stuffed.Stop(middle.plus(AHEAD.times(back)), 0.7 * wide, 0.7 * deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(back + 1)), wide, deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(front - 1.5)), wide, deep),
                new Stuffed.Stop(middle.plus(AHEAD.times(front)), 0.7 * wide, 0.6 * deep));
        final double half = seat().back().wide() / 2 + HAIR;
        return new Blocks().joined(List.of(new Stuffed(OUT, UP, pad).mesh(), new Shapes(ROUND).drum(
                pin.plus(OUT.times(side * half)), pin.plus(OUT.times(side * (rest.out() - wide + HAIR))), PIN)));
    }

    private SeatStandMade stand() {
        return new SeatStandMade(inside);
    }

    private SeatLines seat() {
        return inside.seat();
    }

    private double middle() {
        return seat().hip().across();
    }

    /** Up along the back, and ahead square to that. */
    private Vec3 up() {
        return at(seat().leant(1, 0)).minus(at(seat().leant(0, 0)));
    }

    private Vec3 ahead() {
        return at(seat().leant(0, 1)).minus(at(seat().leant(0, 0)));
    }

    private List<Spot> spots(final Traced drawn) {
        final List<Spot> all = new ArrayList<>();
        for (int k = 0; k < drawn.on().size(); k++) {
            all.add(new Spot(drawn.on().get(k), drawn.up().get(k)));
        }
        return all;
    }

    private Piece steel(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.STEEL, form);
    }

    private Piece foam(final String name, final Leaf<?> kind, final Mesh form) {
        return new Piece(name, Group.SEATS, kind, true, Material.FOAM, form);
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
