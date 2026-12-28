package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.ArmBracket;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Outlines;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A wishbone's bracket as it is made, one each side, said as the right one: one sheet bent to a U ({@link Strap}), its
 * back toward the frame's middle, its two cheeks out to either side of the wishbone's bush and shaped to the rail they
 * sit on or hang from ({@link Cheek}). Its own frame is at the middle of the bolt. Its points: that, which the arm is
 * hinged at; and where it meets the rail. The welds round it and the bolt are not drawn.
 *
 * @param frame the frame it is of
 * @param is    its figures
 */
public record Clevis(PickupFrame frame, ArmBracket is) {

    /** Its point on the rail. */
    static final String RAIL = "rail";

    private static final int ROUND = 24;
    private static final int BENT = 6;
    private static final int ACROSS = 6;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** It. */
    public Part part() {
        return new Part(is.name(), Group.FRAME, true, List.of(new Point("arm", new Vec3(0, 0, 0)),
                new Point(RAIL, new Railed(frame, at()).side(is.along(), true))), form(),
                new Made(Material.STEEL, false)).as(is.kind());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is.out(), is.up(), is.along());
    }

    Mesh form() {
        final double half = is.between() / 2 + thick();
        final double bent = frame.pressed().bend() + thick();
        final double from = is.back() + bent;
        final List<Strap.Place> places = new ArrayList<>();
        cheek(from, half).reversed().forEach(r -> places.add(place(r.out(), half, new Vec3(0, 0, 1), r.low(),
                r.high())));
        for (int k = 1; k <= BENT; k++) {
            places.add(round(from, half - bent, bent, Math.PI / 2 * k / BENT, 1));
        }
        for (int k = 1; k < ACROSS; k++) {
            places.add(back(is.back(), (half - bent) * (1 - 2.0 * k / ACROSS), new Vec3(-1, 0, 0)));
        }
        for (int k = BENT; k >= 1; k--) {
            places.add(round(from, half - bent, bent, Math.PI / 2 * k / BENT, -1));
        }
        cheek(from, -half).forEach(r -> places.add(place(r.out(), -half, new Vec3(0, 0, -1), r.low(), r.high())));
        final List<Spot> bolt = new Outlines(ROUND).circle(new Spot(0, 0), is.bolt() / 2);
        return new Strap(places, UP, thick(), List.of(new Strap.Through(new Vec3(0, 0, half), bolt),
                new Strap.Through(new Vec3(0, 0, -half), bolt))).mesh();
    }

    /** Whether it stands on the rail; else it hangs under it. */
    private boolean standing() {
        return is.up() > frame.upright().at(is.along()).middle();
    }

    /** The outline of its cheek whose outside is {@code ahead} of the bolt's middle. */
    private List<Cheek.Reach> cheek(final double from, final double ahead) {
        final Cheek cheek = new Cheek(is, seat().beside(is.along() + ahead), rail(ahead));
        return standing() ? cheek.standing(from) : cheek.hanging(from);
    }

    /** On one of its two bends, {@code turn} round from the cheek to the back. */
    private Strap.Place round(final double from, final double ahead, final double bent, final double turn,
                              final int side) {
        return back(from - bent * Math.sin(turn), side * (ahead + bent * Math.cos(turn)),
                new Vec3(-Math.sin(turn), 0, side * Math.cos(turn)));
    }

    /** On its back or a bend, as high as its cheeks one way and to the rail the other. */
    private Strap.Place back(final double out, final double ahead, final Vec3 facing) {
        return standing() ? place(out, ahead, facing, rail(ahead), is.up() + is.round())
                : place(out, ahead, facing, is.up() - is.round(), rail(ahead));
    }

    private Strap.Place place(final double out, final double ahead, final Vec3 facing, final double low,
                              final double high) {
        return new Strap.Place(new Vec3(out - is.out(), 0, ahead), facing, low - is.up(), high - is.up());
    }

    /** How high the rail is where it sits, {@code ahead} of the bolt's middle. */
    private double rail(final double ahead) {
        return standing() ? seat().over(is.along() + ahead) : seat().under(is.along() + ahead);
    }

    private Seat seat() {
        return new Seat(frame, thick());
    }

    private double thick() {
        return frame.thick().of(is.kind());
    }
}
