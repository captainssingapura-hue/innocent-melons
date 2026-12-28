package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.SpringTower;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Plate;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The spring tower as it is made, one each side, said as the right one: a sheet bent over in an arch along the frame
 * ({@link Strap}), open outward for the coil and the wishbone, its legs on the rail and down its outer side; and a wall
 * behind, under the arch. Its own frame is in its top, at the middle of the damper's hole. Its points: that, which the
 * damper is bolted up to; and where it meets the rail. The welds round it are not drawn.
 *
 * @param frame the frame it is of
 */
public record CoilTower(PickupFrame frame) {

    private static final int ROUND = 24;
    private static final int BENT = 8;
    private static final int ACROSS = 8;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    /** How much less far out it reaches at its shoulders than at the middle, and how far past the rail at its foot. */
    private static final double ROUNDED = 2.5;
    private static final double FOOT = 2.5;
    /** How big the holes for the damper's studs are. */
    private static final double STUD = 1.1;

    /** It. */
    public Part part() {
        return new Part(SpringTower.NAME, Group.FRAME, true, List.of(new Point("damper", new Vec3(0, 0, 0)),
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is().along(), true))),
                new Shapes(ROUND).joined(List.of(arch(), wall())), new Made(Material.STEEL, false))
                .as(new FrameParts.SpringTower());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is().out(), is().up(), is().along());
    }

    /** Its two legs and its top, in one. */
    Mesh arch() {
        final double flat = is().wide() / 2 - is().round();
        final List<Strap.Place> places = new ArrayList<>(leg(1));
        for (int k = 1; k <= BENT; k++) {
            places.add(shoulder(flat, Math.PI / 2 * k / BENT, 1));
        }
        for (int k = 1; k < ACROSS; k++) {
            final double share = 1 - 2.0 * k / ACROSS;
            places.add(new Strap.Place(new Vec3(0, 0, flat * share), new Vec3(0, 1, 0), is().back() - is().out(),
                    is().reach() - ROUNDED * share * share - is().out()));
        }
        for (int k = BENT; k >= 1; k--) {
            places.add(shoulder(flat, Math.PI / 2 * k / BENT, -1));
        }
        places.addAll(leg(-1).reversed());
        return new Strap(places, OUT, thick(), holes()).mesh();
    }

    /** The wall behind, from the rail up to the arch's inside. */
    Mesh wall() {
        final double t = thick();
        final double half = is().wide() / 2 - t;
        final double flat = is().wide() / 2 - is().round();
        final List<Spot> outline = new ArrayList<>();
        for (int k = 0; k <= ACROSS; k++) {
            final double ahead = half * (2.0 * k / ACROSS - 1);
            outline.add(new Spot(ahead, rail(ahead)));
        }
        for (int k = 0; k <= 2 * BENT + 1; k++) {
            final double turn = Math.PI / 2 * (k <= BENT ? k : k - 1) / BENT;
            final int side = k <= BENT ? 1 : -1;
            outline.add(new Spot(side * flat + (is().round() - t) * Math.cos(turn), -is().round()
                    + (is().round() - t) * Math.sin(turn)));
        }
        return new Plate(outline, List.of(), new Vec3(is().back() - is().out() + t / 2, 0, 0), new Vec3(0, 0, 1),
                new Vec3(0, 1, 0), t).mesh();
    }

    /** Its leg ahead ({@code side} 1) or behind (-1), from its foot up. */
    private List<Strap.Place> leg(final int side) {
        final double ahead = side * is().wide() / 2;
        final double beside = new Seat(frame, thick()).beside(is().along() + ahead) - is().out();
        final double rail = rail(ahead);
        final double foot = rail - is().foot();
        final double top = -is().round();
        final double shoulder = is().reach() - ROUNDED - is().out();
        final double past = beside + FOOT;
        final double there = past + (shoulder - past) * (rail - foot) / (top - foot);
        final double back = is().back() - is().out();
        final Vec3 facing = new Vec3(0, 0, side);
        return List.of(new Strap.Place(new Vec3(0, foot, ahead), facing, beside, past),
                new Strap.Place(new Vec3(0, rail, ahead), facing, beside, there),
                new Strap.Place(new Vec3(0, rail, ahead), facing, back, there),
                new Strap.Place(new Vec3(0, top, ahead), facing, back, shoulder));
    }

    /** On one of its shoulders, {@code turn} round from its leg to its top. */
    private Strap.Place shoulder(final double flat, final double turn, final int side) {
        final double c = Math.cos(turn);
        final double s = Math.sin(turn);
        return new Strap.Place(new Vec3(0, -is().round() * (1 - s), side * (flat + is().round() * c)),
                new Vec3(0, s, side * c), is().back() - is().out(), is().reach() - ROUNDED - is().out());
    }

    /** The damper's hole, and its three studs' round it, one of them outward. */
    private List<Strap.Through> holes() {
        final List<Strap.Through> all = new ArrayList<>();
        final Vec3 middle = new Vec3(0, 0, 0);
        all.add(new Strap.Through(middle, new Outlines(ROUND).circle(new Spot(0, 0), is().hole() / 2)));
        for (int k = 0; k < 3; k++) {
            final double turn = Math.PI / 2 + 2 * Math.PI * k / 3;
            all.add(new Strap.Through(middle, new Outlines(ROUND / 2).circle(new Spot(is().bolts() * Math.cos(turn),
                    is().bolts() * Math.sin(turn)), STUD / 2)));
        }
        return all;
    }

    /** How high it is clear of the rail's top, {@code ahead} of its middle. */
    private double rail(final double ahead) {
        return new Seat(frame, thick()).over(is().along() + ahead) - is().up();
    }

    private SpringTower is() {
        return frame.suspension().tower();
    }

    private double thick() {
        return frame.thick().of(new FrameParts.SpringTower());
    }
}
