package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.SpringShelf;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Point;

import java.util.ArrayList;
import java.util.List;

/**
 * The rear spring's shelf as it is made, one each side, said as the right one: a sheet bent over in a low arch along the
 * frame ({@link Strap}), its inner edge on the rail's outer side. Its own frame is at the top of the spring, in the
 * middle. Its points: that, and where it meets the rail. The welds round it are not drawn.
 *
 * @param frame the frame it is of
 */
public record Shelf(PickupFrame frame) {

    private static final int BENT = 6;
    private static final int ACROSS = 6;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    /** What is left between it and the spring. */
    private static final double GAP = 0.05;

    /** It. */
    public Part part() {
        return new Part(SpringShelf.NAME, Group.FRAME, true, List.of(new Point("spring", new Vec3(0, 0, 0)),
                new Point(Clevis.RAIL, new Railed(frame, at()).side(is().along(), true))), form(),
                new Made(Material.STEEL, false)).as(new FrameParts.SpringSeat());
    }

    /** Where its own frame stands in the frame's. */
    public Vec3 at() {
        return new Vec3(is().out(), is().up(), is().along());
    }

    Mesh form() {
        final double flat = is().wide() / 2 - is().round();
        final List<Strap.Place> places = new ArrayList<>();
        places.add(foot(1));
        for (int k = 0; k <= BENT; k++) {
            places.add(bend(flat, Math.PI / 2 * k / BENT, 1));
        }
        for (int k = 1; k < ACROSS; k++) {
            final double ahead = flat * (1 - 2.0 * k / ACROSS);
            places.add(new Strap.Place(new Vec3(0, top(), ahead), new Vec3(0, 1, 0), beside(ahead), reach()));
        }
        for (int k = BENT; k >= 0; k--) {
            places.add(bend(flat, Math.PI / 2 * k / BENT, -1));
        }
        places.add(foot(-1));
        return new Strap(places, OUT, thick(), List.of()).mesh();
    }

    /** The foot of its edge ahead ({@code side} 1) or behind (-1), cut away to a little out from the rail. */
    private Strap.Place foot(final int side) {
        final double ahead = side * is().wide() / 2;
        return new Strap.Place(new Vec3(0, top() - is().deep(), ahead), new Vec3(0, 0, side), beside(ahead),
                beside(ahead) + is().foot());
    }

    /** On one of its bends, {@code turn} round from its edge to its top. */
    private Strap.Place bend(final double flat, final double turn, final int side) {
        final double ahead = side * (flat + is().round() * Math.cos(turn));
        return new Strap.Place(new Vec3(0, top() - is().round() * (1 - Math.sin(turn)), ahead),
                new Vec3(0, Math.sin(turn), side * Math.cos(turn)), beside(ahead), reach());
    }

    /** How high its upper side is over the spring's top. */
    private double top() {
        return GAP + thick();
    }

    private double reach() {
        return is().reach() - is().out();
    }

    private double beside(final double ahead) {
        return new Seat(frame, thick()).beside(is().along() + ahead) - is().out();
    }

    private SpringShelf is() {
        return frame.rearSuspension().shelf();
    }

    private double thick() {
        return frame.thick().of(new FrameParts.SpringSeat());
    }
}
