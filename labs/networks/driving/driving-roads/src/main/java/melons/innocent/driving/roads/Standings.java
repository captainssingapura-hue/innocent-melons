package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.driving.navigator.Lead;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where what leads a driver along a line stands, the driver being so far along it: arrows on the road, always as far
 * ahead of the driver, each the way the line goes there; and at the next turn, three across the way, pointing where to
 * go; and where the line ends.
 *
 * @param lead  the line
 * @param along how far along it the driver is
 */
record Standings(Lead lead, double along) implements Scalar {

    /** How many arrows there are, how far ahead the first is, and how far each from the next, in centimetres. */
    static final int ARROWS = 6;
    static final double FIRST = 1_000;
    static final double APART = 1_000;
    /** How high over the road what lies on it is. */
    private static final double OVER = 3;
    /** How far either side of a place the line is looked at, for which way it goes there. */
    private static final double ABOUT = 100;
    /** How far off a turn is shown. */
    private static final double SHOWN = 100_000;
    /** How high over the road the middle of what stands at a turn is, and how far apart the three are. */
    private static final double HIGH = 190;
    private static final double BESIDE = 110;

    /** Each arrow on the road; as many as there is still road for. */
    List<Mat4> arrows() {
        final List<Mat4> arrows = new ArrayList<>();
        for (int k = 0; k < ARROWS; k++) {
            final double at = along + FIRST + k * APART;
            if (at < lead.length()) {
                arrows.add(lying(at));
            }
        }
        return arrows;
    }

    /** The three at the next turn, if that is near enough. */
    List<Mat4> chevrons() {
        final Optional<Lead.Turn> next = lead.next(along).filter(turn -> turn.along() - along < SHOWN);
        return next.map(turn -> {
            final double way = Math.toRadians(turn.heading());
            final Vec3 right = new Vec3(Math.cos(way), 0, -Math.sin(way));
            final Vec3 ahead = new Vec3(Math.sin(way), 0, Math.cos(way));
            final Vec3 middle = new Vec3(turn.x(), turn.up() + HIGH, turn.z());
            // one that points right, half round on its face, points left
            final double side = turn.right() ? 1 : -1;
            return List.of(-1, 0, 1).stream().map(k -> standing(right.times(side), new Vec3(0, side, 0), ahead,
                    middle.plus(right.times(k * BESIDE)))).toList();
        }).orElse(List.of());
    }

    /** The ring where the line ends, flat on the road. */
    Mat4 ring() {
        return lying(lead.length());
    }

    /** The beam there, so wide from its middle to its side and so high. */
    Mat4 beam(final double wide, final double high) {
        final Lead.Step end = lead.at(lead.length());
        return standing(new Vec3(wide, 0, 0), new Vec3(0, high, 0), new Vec3(0, 0, wide), new Vec3(end.x(), end.up(),
                end.z()));
    }

    /** Flat on the road {@code at} along the line, the way it goes there, uphill or down. */
    private Mat4 lying(final double at) {
        final Vec3 here = place(at);
        final Vec3 ahead = place(at + ABOUT).minus(place(at - ABOUT)).unit();
        final Vec3 right = new Vec3(ahead.z(), 0, -ahead.x()).unit();
        return standing(right, ahead.cross(right), ahead, here.plus(new Vec3(0, OVER, 0)));
    }

    private Vec3 place(final double at) {
        final Lead.Step step = lead.at(at);
        return new Vec3(step.x(), step.up(), step.z());
    }

    /** What takes a thing from its own frame to where it stands: its right, up and ahead there, and its middle. */
    private Mat4 standing(final Vec3 right, final Vec3 up, final Vec3 ahead, final Vec3 at) {
        return new Mat4(new double[] {right.x(), up.x(), ahead.x(), at.x(), right.y(), up.y(), ahead.y(), at.y(),
            right.z(), up.z(), ahead.z(), at.z(), 0, 0, 0, 1});
    }
}
