package melons.innocent.grounds.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What is fitted to a pitch of a size, as it is made, each in its own frame: its lines, painted on its grass, which are
 * the pitch's own frame's; and a goal, which stands on the middle of its goal line and looks along the pitch. The
 * measures are the game's, in centimetres, each made to fit where a pitch is smaller than the game's own.
 */
record Marked(PitchSize size) {

    private static final double LINE = 12;
    private static final double PAINT = 0.5;
    private static final double GOAL_WIDE = 732;
    private static final double GOAL_HIGH = 244;
    private static final double POST = 12;
    private static final double GOAL_DEEP = 200;

    private Panel painted(final double x0, final double x1, final double z0, final double z1) {
        return new Panel(new Bounds(new Spot(Math.min(x0, x1), 0, Math.min(z0, z1)), new Spot(Math.max(x0, x1), PAINT,
                Math.max(z0, z1))), new Cover(new Materials.RoadPaint()));
    }

    /** A rectangle's four lines, from so far across to so far, and so far along to so far. */
    private List<Panel> boxed(final double x0, final double x1, final double z0, final double z1) {
        return List.of(painted(x0, x1, z0, z0 + LINE), painted(x0, x1, z1 - LINE, z1), painted(x0, x0 + LINE, z0, z1),
                painted(x1 - LINE, x1, z0, z1));
    }

    /** Its lines: round it, across its middle, its two penalty areas and its two goal areas, and its three spots. */
    List<Panel> lines() {
        final double across = size.width() / 2;
        final double along = size.length() / 2;
        final List<Panel> lines = new ArrayList<>(boxed(-across, across, -along, along));
        lines.add(painted(-across, across, -LINE / 2, LINE / 2));
        lines.add(painted(-LINE, LINE, -LINE, LINE));
        final double penalty = Math.min(1_650, size.length() / 6);
        final double area = Math.min(2_016, across * 0.6);
        final double six = Math.min(550, size.length() / 18);
        final double small = Math.min(916, across * 0.27);
        final double spot = Math.min(1_100, size.length() / 9);
        for (final int end : new int[] {-1, 1}) {
            lines.addAll(boxed(-area, area, Math.min(end * along, end * (along - penalty)), Math.max(end * along,
                    end * (along - penalty))));
            lines.addAll(boxed(-small, small, Math.min(end * along, end * (along - six)), Math.max(end * along,
                    end * (along - six))));
            lines.add(painted(-LINE, LINE, end * (along - spot) - LINE, end * (along - spot) + LINE));
        }
        return lines;
    }

    /** How wide a goal is on this pitch. */
    private double mouth() {
        return Math.min(GOAL_WIDE, size.width() * 0.3);
    }

    /** A goal: two posts, a crossbar, and behind them two stays and a back bar, the field of play being ahead of it. */
    List<Panel> goal() {
        final double half = mouth() / 2;
        final double high = Math.min(GOAL_HIGH, mouth() / 3);
        final List<Panel> goal = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double x = side * (half + POST / 2);
            goal.add(white(x - POST / 2, x + POST / 2, 0, high, -POST / 2, POST / 2));
            goal.add(white(x - POST / 3, x + POST / 3, 0, POST / 2, -GOAL_DEEP, -POST / 2));
        }
        goal.add(white(-half - POST, half + POST, high, high + POST, -POST / 2, POST / 2));
        goal.add(white(-half - POST, half + POST, 0, POST / 2, -GOAL_DEEP - POST / 2, -GOAL_DEEP));
        return goal;
    }

    private Panel white(final double x0, final double x1, final double y0, final double y1, final double z0,
                        final double z1) {
        return new Panel(new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1)), new Cover(new Materials.GlossPaint()));
    }
}
