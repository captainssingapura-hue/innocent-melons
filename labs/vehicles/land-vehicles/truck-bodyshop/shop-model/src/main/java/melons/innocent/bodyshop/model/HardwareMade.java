package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.DoorHardware;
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
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a cab's doors turn on and are opened by, and the bars beside them to hold on to, as pieces, the right ones: two
 * hinges, each a leaf on the post's skin and one on the door's; a hollow behind the door's skin with a bar in it; and
 * behind the doorway a bent pipe.
 *
 * @param skins what they are on
 * @param is    their figures
 */
record HardwareMade(CabSkins skins, DoorHardware is) {

    static final String CUP = "door handle cup";
    static final String BAR = "door handle";
    static final String GRAB = "grab handle";
    private static final List<String> WHICH = List.of("lower", "upper");
    private static final int ROUND = 24;
    private static final double OFF = 0.05;
    /** Two halves of a hinge are this far apart. */
    private static final double APART = 0.1;
    /** A leaf thicker than this ends short of the pin, by that much. */
    private static final double THIN = 0.4;
    private static final double SHORT = 0.7;
    /** A bolt's head: how far round, how deep. */
    private static final double HEAD = 0.9;
    private static final double DEEP = 0.6;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** The cab's. */
    HardwareMade(final CabSkins skins) {
        this(skins, new DoorHardware());
    }

    /** The hole in the door's skin that its handle is in. */
    Traced opening() {
        return is.handle().cup(0);
    }

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>();
        for (int k = 0; k < WHICH.size(); k++) {
            final double up = is.hinge().ups().get(k);
            all.add(piece(post(k), new CabParts.DoorHinge(), Material.STEEL, onPost(up)));
            all.add(piece(door(k), new CabParts.DoorHinge(), Material.STEEL, onDoor(up)));
        }
        all.add(piece(CUP, new CabParts.HandleCup(), Material.PLASTIC, cup()));
        all.add(piece(BAR, new CabParts.DoorHandle(), Material.PLASTIC, bar()));
        all.add(piece(GRAB, new CabParts.GrabHandle(), Material.ALUMINIUM, grab()));
        return all;
    }

    List<Joint> joints() {
        final List<Joint> all = new ArrayList<>();
        final DoorHardware.Hinge hinge = is.hinge();
        for (int k = 0; k < WHICH.size(); k++) {
            final double up = hinge.ups().get(k);
            all.add(new Joint(SkinMade.SIDE, post(k), on(up, hinge.along() + hinge.ahead(), level()), Joining.BOLTED));
            all.add(new Joint(SkinMade.DOOR, door(k), on(up, hinge.along() - hinge.back(), level()), Joining.BOLTED));
            all.add(new Joint(post(k), door(k), pin(up), Joining.HINGE));
        }
        final Traced hole = opening();
        all.add(new Joint(SkinMade.DOOR, CUP, on(hole.up().getFirst(), hole.on().getFirst(), 0), Joining.BONDED));
        all.add(new Joint(CUP, BAR, on(middle(is.handle().bar().up()), middle(is.handle().bar().on()),
                -is.handle().deep()), Joining.BUSHED));
        all.add(new Joint(SkinMade.SIDE, GRAB, on(is.grab().low(), is.grab().along(), side()), Joining.BOLTED));
        return all;
    }

    /** A hinge's leaf ahead of the pin, its two knuckles, and the pin between. */
    private Mesh onPost(final double up) {
        final DoorHardware.Hinge hinge = is.hinge();
        final double half = hinge.high() / 2;
        final double mid = hinge.mid() / 2 + APART;
        final double near = hinge.along() + ends();
        final double clear = hinge.along() + hinge.round() + 2 * APART;
        final double far = hinge.along() + hinge.ahead();
        final Traced leaf = new Traced(List.of(near, far, far, near, near, clear, clear, near),
                List.of(up - half, up - half, up + half, up + half, up + mid, up + mid, up - mid, up - mid));
        final Shapes shapes = new Shapes(ROUND);
        return new Blocks().joined(List.of(leaf(leaf),
                shapes.drum(pin(up - half), pin(up - mid), hinge.round()),
                shapes.drum(pin(up + mid), pin(up + half), hinge.round()),
                shapes.drum(pin(up - mid), pin(up + mid), hinge.pin())));
    }

    /** Its leaf behind the pin, on the door, with the knuckle between those two; and that leaf's bolts. */
    private Mesh onDoor(final double up) {
        final DoorHardware.Hinge hinge = is.hinge();
        final double half = hinge.high() / 2;
        final double mid = hinge.mid() / 2;
        final double near = hinge.along() - ends();
        final double clear = hinge.along() - hinge.round() - 2 * APART;
        final double far = hinge.along() - hinge.back();
        final Traced leaf = new Traced(List.of(far, clear, clear, near, near, clear, clear, far),
                List.of(up - mid, up - half, up - mid, up - mid, up + mid, up + mid, up + half, up + mid));
        final Vec3 axis = pin(up + 1).minus(pin(up)).unit();
        final List<Mesh> all = new ArrayList<>(List.of(leaf(leaf), new Sleeve(pin(up), axis, 2 * mid, hinge.round(),
                hinge.pin() + OFF, ROUND).mesh()));
        for (final double share : List.of(0.4, 0.8)) {
            final Vec3 at = on(up, hinge.along() - share * hinge.back(), level() + thick(new CabParts.DoorHinge()));
            all.add(new Shapes(6).drum(at, at.plus(OUT.times(DEEP)), HEAD));
        }
        return new Blocks().joined(all);
    }

    private Mesh leaf(final Traced outline) {
        final double thick = thick(new CabParts.DoorHinge());
        return new SkinForms(skins).side(outline, List.of(), level() + thick, thick);
    }

    /** How far short of the pin's middle a leaf ends, not to go into its hole. */
    private double ends() {
        return thick(new CabParts.DoorHinge()) > THIN ? SHORT : 0;
    }

    /** The hollow: a rim glued behind the skin, a bowl back from that, and the lock's barrel in it. */
    private Mesh cup() {
        final DoorHardware.Handle handle = is.handle();
        final double thick = thick(new CabParts.HandleCup());
        final Traced hole = opening();
        final List<Vec3> edge = new ArrayList<>();
        for (int k = 0; k < hole.on().size(); k++) {
            edge.add(on(hole.up().get(k), hole.on().get(k), -OFF));
        }
        final double lock = handle.lock().up();
        return new Blocks().joined(List.of(
                new SkinForms(skins).side(handle.cup(handle.rim()), List.of(hole), -OFF, thick),
                new Bowl(edge, OUT, handle.deep(), thick).mesh(),
                new Shapes(ROUND).drum(on(lock, handle.lock().along(), -OFF - handle.deep()),
                        on(lock, handle.lock().along(), 0), 1.2)));
    }

    /** The bar, on two posts from the hollow's back. */
    private Mesh bar() {
        final DoorHardware.Handle handle = is.handle();
        final Traced drawn = handle.bar();
        final double thick = thick(new CabParts.DoorHandle());
        final double along = middle(drawn.on());
        final double high = drawn.up().stream().mapToDouble(u -> u).max().orElseThrow();
        final double low = drawn.up().stream().mapToDouble(u -> u).min().orElseThrow();
        final List<Mesh> all = new ArrayList<>(List.of(new SkinForms(skins).side(drawn, List.of(), handle.proud()
                + thick, thick)));
        for (final double up : List.of(low + 1.5, high - 1.5)) {
            all.add(new Blocks().box(on(up, along, 3 * OFF - handle.deep()).x(), on(up, along, handle.proud()
                    + thick / 2).x(), up - 1, up + 1, along - 1, along + 1));
        }
        return new Blocks().joined(all);
    }

    /** The pipe, its two feet and their bolts. */
    private Mesh grab() {
        final DoorHardware.Grab grab = is.grab();
        final double foot = 0.4;
        final double from = side() + OFF + foot;
        final double out = side() + OFF + grab.clear() + grab.round();
        final List<Vec3> way = List.of(on(grab.low(), grab.along(), from), on(grab.low(), grab.along(), out),
                on(grab.high(), grab.along(), out), on(grab.high(), grab.along(), from));
        final List<Mesh> all = new ArrayList<>(List.of(new BentPipe(new Bends(way, 2.8).course(), grab.round(),
                thick(new CabParts.GrabHandle()), ROUND).mesh()));
        for (final double up : List.of(grab.low(), grab.high())) {
            final double half = grab.foot().up() / 2 + HEAD;
            final double wide = grab.foot().along() / 2;
            all.add(new Plate(List.of(new Spot(grab.along() - wide, up - half), new Spot(grab.along() + wide,
                    up - half), new Spot(grab.along() + wide, up + half), new Spot(grab.along() - wide, up + half)),
                    List.of(), new Vec3(on(up - half, 0, from - foot / 2).x(), 0, 0), AHEAD, UP, foot).mesh());
            for (final int side : List.of(1, -1)) {
                final Vec3 at = new Vec3(on(up - half, 0, from).x(), up + side * (half - 1.1), grab.along());
                all.add(new Shapes(6).drum(at, at.plus(OUT.times(DEEP)), HEAD));
            }
        }
        return new Blocks().joined(all);
    }

    /** Where the middle of the hinges' pins is, {@code up}. */
    private Vec3 pin(final double up) {
        return on(up, is.hinge().along(), level() + is.hinge().round());
    }

    /** How far out of the sides' inner faces the hinges' leaves lie: on the thicker of the two skins. */
    private double level() {
        return Math.max(side(), thick(new CabParts.DoorSkin())) + OFF;
    }

    private double side() {
        return thick(new CabParts.SideSkin());
    }

    private Vec3 on(final double up, final double along, final double over) {
        return new Vec3(skins.out(up) + over, up, along);
    }

    private double middle(final List<Double> of) {
        return (of.stream().mapToDouble(x -> x).max().orElseThrow() + of.stream().mapToDouble(x -> x).min()
                .orElseThrow()) / 2;
    }

    private String post(final int k) {
        return WHICH.get(k) + " door hinge, post side";
    }

    private String door(final int k) {
        return WHICH.get(k) + " door hinge, door side";
    }

    private Piece piece(final String name, final Leaf<?> kind, final Material of, final Mesh form) {
        return new Piece(name, Group.TRIM, kind, true, of, form);
    }

    private double thick(final Leaf<?> part) {
        return skins.cell().thick().of(part);
    }
}
