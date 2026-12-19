package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;

import java.util.ArrayList;
import java.util.List;

/** The shapes a driver is led by, each in its own frame: right, up and ahead. In centimetres. */
record LedShapes() implements StatelessFunctionalObject {

    /** How many sides what is round has. */
    private static final int SIDES = 40;

    /** An arrow lying on the road, pointing ahead, its middle at nothing: long, as it is seen from low behind it. */
    Mesh arrow() {
        final Faces faces = new Faces();
        for (final double side : new double[] {-1, 1}) {
            faces.slab(List.of(new Vec3(side * 75, 0, -200), new Vec3(side * 75, 0, -50), new Vec3(0, 0, 200),
                    new Vec3(0, 0, 50)), new Vec3(0, 3, 0));
        }
        return faces.mesh();
    }

    /** An arrow standing up, pointing right, its middle at nothing. */
    Mesh chevron() {
        final Faces faces = new Faces();
        for (final double side : new double[] {-1, 1}) {
            faces.slab(List.of(new Vec3(-50, side * 80, -6), new Vec3(0, side * 80, -6), new Vec3(50, 0, -6),
                    new Vec3(0, 0, -6)), new Vec3(0, 0, 12));
        }
        return faces.mesh();
    }

    /** A flat ring on the road, its middle at nothing. */
    Mesh ring() {
        final Faces faces = new Faces();
        for (int k = 0; k < SIDES; k++) {
            faces.slab(List.of(round(k, 190), round(k, 250), round(k + 1, 250), round(k + 1, 190)),
                    new Vec3(0, 4, 0));
        }
        return faces.mesh();
    }

    /** A beam straight up, one wide from its middle to its side and one high, from nothing up. */
    Mesh beam() {
        final Faces faces = new Faces();
        for (int k = 0; k < SIDES; k++) {
            final Vec3 one = round(k, 1);
            final Vec3 other = round(k + 1, 1);
            faces.face(List.of(one, other, other.plus(new Vec3(0, 1, 0)), one.plus(new Vec3(0, 1, 0))),
                    one.plus(other));
        }
        return faces.mesh();
    }

    private Vec3 round(final int k, final double far) {
        final double way = 2 * Math.PI * k / SIDES;
        return new Vec3(far * Math.sin(way), 0, far * Math.cos(way));
    }

    /** Faces of four corners each, gathered into a form. */
    private static final class Faces {

        private final List<Vec3> points = new ArrayList<>();
        private final List<Vec3> facings = new ArrayList<>();
        private final List<Integer> corners = new ArrayList<>();

        /** A flat thing of four corners, as thick as {@code through} goes. */
        void slab(final List<Vec3> flat, final Vec3 through) {
            final List<Vec3> over = flat.stream().map(corner -> corner.plus(through)).toList();
            final Vec3 middle = flat.stream().reduce(new Vec3(0, 0, 0), Vec3::plus).times(0.25);
            face(flat, through.times(-1));
            face(over, through);
            for (int k = 0; k < 4; k++) {
                final int next = (k + 1) % 4;
                face(List.of(flat.get(k), flat.get(next), over.get(next), over.get(k)), flat.get(k).plus(flat.get(next))
                        .times(0.5).minus(middle));
            }
        }

        /** Four corners going round, facing the way {@code toward} does more than the other way. */
        void face(final List<Vec3> round, final Vec3 toward) {
            final Vec3 out = round.get(2).minus(round.get(0)).cross(round.get(3).minus(round.get(1))).unit();
            final boolean so = out.dot(toward) >= 0;
            final int first = points.size();
            points.addAll(round);
            for (int k = 0; k < 4; k++) {
                facings.add(so ? out : out.times(-1));
            }
            corners.addAll(so ? List.of(first, first + 1, first + 2, first, first + 2, first + 3)
                    : List.of(first, first + 2, first + 1, first, first + 3, first + 2));
        }

        Mesh mesh() {
            return new Mesh(points, facings, corners);
        }
    }
}
