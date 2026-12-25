package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.BoxSection;
import melons.innocent.bodyshop.spec.CellBar;
import melons.innocent.bodyshop.spec.Cut;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A hollow bar, made: its section carried along its line, cut halfway through the angle at each bend, and at its ends
 * where the spec says; open at both. One closed skin, inside and out.
 *
 * @param bar   its figures
 * @param thick how thick its walls are
 */
record HollowBar(CellBar bar, double thick) {

    /** How many steps a corner is round in, and the least it is rounded inside. */
    private static final int STEPS = 4;
    private static final double SHARPEST = 0.1;

    Mesh mesh() {
        final List<List<Vec3>> outside = rings(outline(0));
        final List<List<Vec3>> inside = rings(outline(thick));
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int k = 1; k < outside.size(); k++) {
            walls(forming, outside.get(k - 1), outside.get(k), 1);
            walls(forming, inside.get(k - 1), inside.get(k), -1);
        }
        ended(forming, outside.getFirst(), inside.getFirst(), way(0).times(-1));
        ended(forming, outside.getLast(), inside.getLast(), way(bar.line().size() - 2));
        return forming.formed();
    }

    /** Its section's outline {@code in} inside it, round to the left. */
    private List<Spot> outline(final double in) {
        final BoxSection of = bar.section();
        final double wide = of.wide() / 2 - in;
        final double deep = of.deep() / 2 - in;
        final double round = Math.max(SHARPEST, of.round() - in);
        final List<Spot> all = new ArrayList<>();
        for (int corner = 0; corner < 4; corner++) {
            final double u = corner == 0 || corner == 3 ? wide - round : round - wide;
            final double v = corner < 2 ? deep - round : round - deep;
            for (int s = 0; s <= STEPS; s++) {
                final double turn = Math.PI / 2 * (corner + (double) s / STEPS);
                all.add(new Spot(u + round * Math.cos(turn), v + round * Math.sin(turn)));
            }
        }
        return all;
    }

    /** {@code outline} where each of its cuts is, from its first to its last. */
    private List<List<Vec3>> rings(final List<Spot> outline) {
        final Vec3 facing = at(bar.facing());
        final Vec3 way = way(0);
        final Vec3 wide = facing.minus(way.times(facing.dot(way))).unit();
        final Vec3 deep = way.cross(wide);
        final Vec3 from = at(bar.line().getFirst());
        List<Vec3> ring = outline.stream().map(s -> from.plus(wide.times(s.u())).plus(deep.times(s.v()))).toList();
        final List<List<Vec3>> all = new ArrayList<>();
        ring = cut(ring, way, bar.first());
        all.add(ring);
        for (int k = 1; k + 1 < bar.line().size(); k++) {
            final Vec3 mitre = way(k - 1).plus(way(k));
            ring = cut(ring, way(k - 1), new Cut(bar.line().get(k), new Place(mitre.x(), mitre.y(), mitre.z())));
            all.add(ring);
        }
        all.add(cut(ring, way(bar.line().size() - 2), bar.last()));
        return all;
    }

    /** {@code ring} moved along {@code way} to {@code cut}. */
    private List<Vec3> cut(final List<Vec3> ring, final Vec3 way, final Cut cut) {
        final Vec3 on = at(cut.on());
        final Vec3 square = at(cut.way());
        return ring.stream().map(p -> p.plus(way.times(on.minus(p).dot(square) / way.dot(square)))).toList();
    }

    /** The way it runs from corner {@code k} of its line. */
    private Vec3 way(final int k) {
        return at(bar.line().get(k + 1)).minus(at(bar.line().get(k))).unit();
    }

    /** Its walls between two cuts, seen from outside, or, {@code side} below nought, from inside. */
    private void walls(final Forming forming, final List<Vec3> from, final List<Vec3> to, final int side) {
        for (int k = 0; k < from.size(); k++) {
            final int next = (k + 1) % from.size();
            final Vec3 along = to.get(k).minus(from.get(k));
            final Vec3 out = from.get(next).minus(from.get(k)).cross(along).times(side);
            final int a = forming.point(from.get(k), out);
            final int b = forming.point(from.get(next), out);
            final int c = forming.point(to.get(next), out);
            final int d = forming.point(to.get(k), out);
            forming.faced(a, b, c);
            forming.faced(a, c, d);
        }
    }

    /** An end, the edge of its walls, facing {@code out}. */
    private void ended(final Forming forming, final List<Vec3> outside, final List<Vec3> inside, final Vec3 out) {
        for (int k = 0; k < outside.size(); k++) {
            final int next = (k + 1) % outside.size();
            final int a = forming.point(outside.get(k), out);
            final int b = forming.point(outside.get(next), out);
            final int c = forming.point(inside.get(next), out);
            final int d = forming.point(inside.get(k), out);
            forming.faced(a, b, c);
            forming.faced(a, c, d);
        }
    }

    private Vec3 at(final Place place) {
        return new Vec3(place.across(), place.up(), place.along());
    }
}
