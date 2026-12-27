package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What is cast round one injector in a diesel's head, from its floor to its roof through the water, and round where its
 * fuel comes in to it from the head's side: a tube up, open on that side where the other tube meets it.
 *
 * @param plan where all is in the head
 * @param k    which cylinder's
 */
record InjectorWell(HeadPlan plan, int k) {

    private static final int ROUND = 24;

    /** Its forms. */
    List<Mesh> meshes() {
        final HeadCasting cast = plan.top().head();
        final HeadCasting.Injector well = cast.injector();
        final HeadCasting.Feed feed = well.feed();
        final double wall = Math.sqrt(well.boss() * well.boss() - feed.boss() * feed.boss());
        final double from = cast.half() - cast.walls().u();
        return List.of(up(cast.fire(), feed.high() - feed.hole()),
                up(feed.high() + feed.hole(), cast.high() - cast.roof()), open(), new Sleeve(
                plan.at(true, new Spot((from + wall) / 2, feed.high()), plan.figures().along(k)), new Vec3(1, 0, 0),
                from - wall, feed.boss(), feed.hole(), ROUND).mesh());
    }

    /** Where its injector goes in at the face, and where its fuel's rod does at the side. */
    List<Point> points() {
        final HeadCasting cast = plan.top().head();
        return List.of(new Point("injector " + (k + 1), plan.at(true, new Spot(0, 0), plan.figures().along(k))),
                new Point("fuel " + (k + 1), plan.at(true, new Spot(cast.half(), cast.injector().feed().high()),
                        plan.figures().along(k))));
    }

    private Mesh up(final double from, final double to) {
        final HeadCasting.Injector well = plan.top().head().injector();
        return new Sleeve(plan.at(true, new Spot(0, (from + to) / 2), plan.figures().along(k)), HeadPlan.UP, to - from,
                well.boss(), well.bore(), ROUND).mesh();
    }

    /** As much of the tube up as is beside where the fuel comes in: round from one side of that to the other. */
    private Mesh open() {
        final HeadCasting.Injector well = plan.top().head().injector();
        final double half = Math.asin(well.feed().hole() / well.bore());
        final List<Spot> outline = new ArrayList<>();
        for (final double radius : List.of(well.boss(), well.bore())) {
            final List<Spot> arc = new ArrayList<>();
            for (int i = 0; i <= ROUND; i++) {
                final double a = Math.PI + half + (2 * Math.PI - 2 * half) * i / ROUND;
                arc.add(new Spot(radius * Math.cos(a), radius * Math.sin(a)));
            }
            outline.addAll(radius == well.boss() ? arc : arc.reversed());
        }
        return new Plate(outline, List.of(), plan.at(true, new Spot(0, well.feed().high()), plan.figures().along(k)),
                new Vec3(1, 0, 0), HeadPlan.ALONG, 2 * well.feed().hole()).mesh();
    }
}
