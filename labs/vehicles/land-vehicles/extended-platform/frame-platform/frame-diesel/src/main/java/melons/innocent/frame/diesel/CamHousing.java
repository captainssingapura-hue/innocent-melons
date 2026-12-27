package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.HalfRound;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What carries a diesel's two camshafts on its head: the frame, its wall across at each main bearing with a half
 * bearing in its top for each camshaft, those at its ends carried out to its faces; and over each wall a cap, one piece
 * across both camshafts, four bolts holding it down, a rocker shaft lying in a cradle on it over each side.
 *
 * @param plan where all is on the head
 */
record CamHousing(HeadPlan plan) {

    private static final int STEPS = 12;
    private static final int ROUND = 12;

    /** The frame. Its points: its foot; its top; each cap's place; and each camshaft's middle, half way along. */
    Part frame() {
        final HousingCasting cast = plan.top().housing();
        final int last = plan.figures().cylinders().count();
        final double end = plan.figures().length();
        final double half = cast.wide() / 2;
        final List<Mesh> made = new ArrayList<>();
        for (int j = 0; j <= last; j++) {
            final double from = j == last ? 0 : plan.figures().main(j) - half;
            final double to = j == 0 ? end : plan.figures().main(j) + half;
            made.add(across(wall(), (from + to) / 2, to - from));
        }
        for (final int side : List.of(1, -1)) {
            made.add(across(sided(side), end / 2, end));
        }
        final List<Point> points = new ArrayList<>(List.of(new Point("foot",
                new Vec3(0, plan.figures().face() + plan.top().head().high(), end / 2))));
        points.add(new Point("top", new Vec3(0, high(), end / 2)));
        for (int j = 0; j <= last; j++) {
            points.add(new Point("cap " + (j + 1), new Vec3(0, high(), plan.figures().main(j))));
        }
        for (final boolean in : List.of(true, false)) {
            points.add(new Point(in ? "inlet camshaft" : "exhaust camshaft", plan.at(in, cam(), end / 2)));
        }
        return new Part(plan.figures().name() + " camshaft housing", Group.ENGINE, false, points,
                new Shapes(ROUND).joined(made), cast.made()).as(new EngineParts.CamshaftHousing());
    }

    /**
     * The cap over main bearing {@code j}. Its points: its foot; where each rocker shaft's middle lies on it; and on
     * its top, over the exhausts' camshaft, "bar", and between the two, "valve".
     */
    Part cap(final int j) {
        final HousingCasting.Cap cap = plan.top().housing().cap();
        final double z = plan.figures().main(j);
        final Shapes shapes = new Shapes(6);
        final List<Mesh> made = new ArrayList<>(List.of(across(capped(), z, plan.top().housing().wide())));
        final List<Point> points = new ArrayList<>(List.of(new Point("foot", new Vec3(0, high(), z))));
        for (final boolean in : List.of(true, false)) {
            for (final double out : List.of(cap.bolts().u(), cap.bolts().v())) {
                final Vec3 at = plan.at(in, new Spot(out, cam().v() + cap.middle()), z);
                made.add(shapes.drum(at, at.plus(HeadPlan.UP.times(cap.head().v())), cap.head().u()));
            }
            points.add(new Point(in ? "inlet shaft" : "exhaust shaft", plan.at(in, pivot(), z)));
        }
        points.add(new Point("bar", plan.at(false, new Spot(plan.top().brake().post().u(),
                cam().v() + cap.over().u()), z)));
        points.add(new Point("valve", new Vec3(0, high() + cap.middle(), z)));
        return new Part(plan.figures().name() + " camshaft cap " + (j + 1), Group.ENGINE, false, points,
                shapes.joined(made), plan.top().housing().made()).as(new EngineParts.CamshaftCap());
    }

    /** How high the camshafts' middles are, where its caps part from it. */
    private double high() {
        return plan.figures().face() + cam().v();
    }

    private Spot cam() {
        return plan.swinging(true).cam();
    }

    private Spot pivot() {
        return plan.swinging(true).pivot();
    }

    private double bearing() {
        return plan.top().cams().journal().u() + plan.top().housing().clear();
    }

    /** A wall across, between its sides, from the head's top up to the camshafts' middles. */
    private List<Spot> wall() {
        final HousingCasting cast = plan.top().housing();
        final double low = plan.top().head().high();
        final double in = cast.half() - cast.wall();
        final List<Spot> right = new ArrayList<>(List.of(new Spot(cast.foot().u(), low),
                new Spot(cast.foot().u(), low + cast.lip()), new Spot(in, low + cast.out()), new Spot(in, cam().v())));
        new HalfRound(bearing()).under().reversed().forEach(s -> right.add(new Spot(cam().u() + s.u(),
                cam().v() + s.v())));
        return both(right);
    }

    /** One of its sides: its foot on the head, out over the camshaft's lobes, and up. */
    private List<Spot> sided(final int side) {
        final HousingCasting cast = plan.top().housing();
        final double low = plan.top().head().high();
        final double in = cast.half() - cast.wall();
        return Stream.of(new Spot(cast.foot().u(), low), new Spot(cast.foot().v(), low),
                new Spot(cast.half(), low + cast.out() - cast.lip()), new Spot(cast.half(), cam().v()),
                new Spot(in, cam().v()), new Spot(in, low + cast.out()), new Spot(cast.foot().u(), low + cast.lip()))
                .map(s -> new Spot(side * s.u(), s.v())).toList();
    }

    /** A cap: over each camshaft in a half round, and a cradle for a rocker shaft on either side. */
    private List<Spot> capped() {
        final HousingCasting cast = plan.top().housing();
        final HousingCasting.Cap cap = cast.cap();
        final double foot = cam().v();
        final double out = cam().u() + cap.over().v();
        final double shaft = pivot().u();
        final List<Spot> right = new ArrayList<>();
        final List<Spot> over = new HalfRound(bearing()).over().reversed();
        over.forEach(s -> right.add(new Spot(cam().u() + s.u(), foot + s.v())));
        right.addAll(List.of(new Spot(cast.half(), foot), new Spot(cast.half(), foot + cap.middle()),
                new Spot(out, foot + cap.middle()), new Spot(out, foot + cap.over().u()),
                new Spot(shaft + cap.pedestal().u(), foot + cap.over().u()),
                new Spot(shaft + cap.pedestal().u(), foot + cap.pedestal().v())));
        right.addAll(cradle(foot + cap.pedestal().v()));
        right.addAll(List.of(new Spot(shaft - cap.pedestal().u(), foot + cap.pedestal().v()),
                new Spot(shaft - cap.pedestal().u(), foot + cap.middle())));
        return both(right);
    }

    /** Round under a rocker shaft, from its right to its left, as high as {@code top}. */
    private List<Spot> cradle(final double top) {
        final double radius = plan.top().rockers().shaft().outer() + plan.top().housing().clear();
        final double down = Math.asin((pivot().v() - top) / radius);
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i <= STEPS; i++) {
            final double a = down + (Math.PI - 2 * down) * i / STEPS;
            all.add(new Spot(pivot().u() + radius * Math.cos(a), pivot().v() - radius * Math.sin(a)));
        }
        return all;
    }

    /** {@code right} and the same on the left, as one outline. */
    private List<Spot> both(final List<Spot> right) {
        final List<Spot> all = new ArrayList<>(right);
        right.reversed().forEach(s -> all.add(new Spot(-s.u(), s.v())));
        return all;
    }

    private Mesh across(final List<Spot> section, final double z, final double thick) {
        return new Plate(section, List.of(), new Vec3(0, plan.figures().face(), z), new Vec3(1, 0, 0), HeadPlan.UP,
                thick).mesh();
    }
}
