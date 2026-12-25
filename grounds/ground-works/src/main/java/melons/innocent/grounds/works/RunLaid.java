package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Tube;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Relief;
import melons.innocent.road.runs.Followed;

import java.util.function.BiConsumer;

/**
 * A run that follows the land, laid on a land: its groomed snow, a sheet as wide as the run lying on the land as the
 * land lies, so far over it, with a side down to the ground along each edge; and its fences, posts and three rails
 * beyond each edge wherever the edge is the run's own. Nothing of the land is changed for it: the run's every height
 * is the land's at that spot.
 *
 * @param run  the run
 * @param land the land
 */
public record RunLaid(Followed run, Relief land) {

    private static final double METRE = 100;
    /** How deep the groomed snow lies over the land, and how far into the land its sides go, in centimetres. */
    private static final double DEEP = 22;
    private static final double UNDER = 60;
    /** How many pieces the snow is cut into across the run. */
    private static final int ACROSS = 8;
    /** A fence: how far beyond the snow's edge, how high its posts, how thick, and how high each of its rails. */
    private static final double BEYOND = 120;
    private static final double TALL = 135;
    private static final double POST = 3.5;
    private static final double RAIL = 2.6;
    private static final int ROUND = 6;

    /** Where everything of it is said from: its first place, on the land. */
    public Vec3 middle() {
        return on(run.along().getFirst().east(), run.along().getFirst().north(), 0);
    }

    private Vec3 on(final double east, final double north, final double over) {
        return new Vec3(east * METRE, land.high(east * METRE, north * METRE) + over, north * METRE);
    }

    /** A spot of the run: so far along its places, so far to its left of its middle as a share of half its width. */
    private Vec3 spot(final int at, final double aside, final double beyond, final double over) {
        final Followed.At place = run.along().get(at);
        final double[] left = run.left(at);
        final double out = aside * place.wide() / 2 + Math.signum(aside) * beyond / METRE;
        return on(place.east() + left[0] * out, place.north() + left[1] * out, over).minus(middle());
    }

    /** The groomed snow, about {@link #middle}. */
    public Mesh snow() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final int places = run.along().size();
        final int[][] top = new int[places][ACROSS + 1];
        double far = 0;
        for (int at = 0; at < places; at++) {
            far += at == 0 ? 0 : spot(at, 0, 0, 0).minus(spot(at - 1, 0, 0, 0)).length();
            for (int across = 0; across <= ACROSS; across++) {
                final double aside = 1 - 2.0 * across / ACROSS;
                final Vec3 here = spot(at, aside, 0, DEEP);
                final Vec3 along = spot(Math.min(places - 1, at + 1), aside, 0, DEEP).minus(spot(Math.max(0, at - 1),
                        aside, 0, DEEP));
                final Vec3 over = spot(at, Math.max(-1, aside - 0.25), 0, DEEP).minus(spot(at, Math.min(1, aside
                        + 0.25), 0, DEEP));
                final Vec3 facing = along.cross(over).unit();
                top[at][across] = forming.point(here, facing.y() < 0 ? facing.times(-1) : facing, new Vec3(aside
                        * run.along().get(at).wide() * METRE / 2, 0, far));
            }
        }
        for (int at = 1; at < places; at++) {
            for (int across = 0; across < ACROSS; across++) {
                forming.faced(top[at - 1][across], top[at][across], top[at][across + 1]);
                forming.faced(top[at - 1][across], top[at][across + 1], top[at - 1][across + 1]);
            }
            sided(forming, at, 1);
            sided(forming, at, -1);
        }
        return forming.formed();
    }

    /** The snow's side down into the ground along one edge, between two places. */
    private void sided(final Forming forming, final int at, final double aside) {
        final double[] left = run.left(at);
        final Vec3 out = new Vec3(left[0] * aside, 0, left[1] * aside);
        final int a = forming.point(spot(at - 1, aside, 0, DEEP), out);
        final int b = forming.point(spot(at, aside, 0, DEEP), out);
        final int c = forming.point(spot(at, aside, 0, -UNDER), out);
        final int d = forming.point(spot(at - 1, aside, 0, -UNDER), out);
        forming.faced(a, b, c);
        forming.faced(a, c, d);
    }

    /** The fences, about {@link #middle}: nothing, where the run has no edge of its own. */
    public Mesh fences() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final BiConsumer<Vec3, Vec3> bar = (from, to) -> new Tube(from, to, RAIL, ROUND).formed(forming);
        int spans = 0;
        for (int at = 1; at < run.along().size(); at++) {
            if (!run.along().get(at).edged() || !run.along().get(at - 1).edged()) {
                continue;
            }
            for (int side = -1; side <= 1; side += 2) {
                final Vec3 from = spot(at - 1, side, BEYOND, 0);
                final Vec3 to = spot(at, side, BEYOND, 0);
                new Tube(from.minus(new Vec3(0, 30, 0)), from.plus(new Vec3(0, TALL, 0)), POST, ROUND).formed(forming);
                for (final double high : new double[] {45, 88, 130}) {
                    bar.accept(from.plus(new Vec3(0, high, 0)), to.plus(new Vec3(0, high, 0)));
                }
                spans++;
            }
        }
        if (spans == 0) {
            new Tube(new Vec3(0, -50, 0), new Vec3(0, -40, 0), 1, 3).formed(forming);
        }
        return forming.formed();
    }
}
