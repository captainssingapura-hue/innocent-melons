package melons.innocent.tenancies.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.shophouses.core.Lettered;
import melons.innocent.shophouses.core.Signs;

import java.util.ArrayList;
import java.util.List;

/**
 * A tenancy's front, set a little back within its room from the face toward the least along: on its lowest floor
 * glass each side of its way in, a steel post at each side of the gap, and a fascia over them with its board before
 * it, its name written on the board; on each floor above, glass from its floor to a spandrel under the floor or
 * ceiling over it.
 */
record Glazing(Room room, Levels levels, Front front, Signs.Board sign) {

    /** How far back the glass stands from the room's front, how thick it is, and how deep a fascia or a post is. */
    private static final double BACK = 8;
    private static final double PANE = 4;
    private static final double FASCIA = 20;
    private static final double POST = 6;
    /** How high a spandrel is, and how far a board keeps within its fascia. */
    private static final double SPANDREL = 80;
    private static final double MARGIN = 10;
    /** How wide a board is at the most, and how much it leaves of the front each side. */
    private static final double BOARD = 900;
    private static final double SIDE = 50;

    private double face() {
        return room.box().least().along();
    }

    /** How high the floor or ceiling over floor {@code level} is underneath. */
    private double over(final int level) {
        return level + 1 < levels.tops().size() ? levels.tops().get(level + 1) - Renovation.SLAB
                : room.box().most().up();
    }

    List<Work> works() {
        final List<Work> all = new ArrayList<>(lowest());
        for (int level = 1; level < levels.tops().size(); level++) {
            final double low = levels.tops().get(level);
            final double high = over(level);
            all.add(work("the glass of floor " + (level + 1), glass(), x0(), x1(), low, high - SPANDREL));
            all.add(new Work("the spandrel of floor " + (level + 1), new Panel(box(x0(), x1(), high - SPANDREL, high,
                    face() + BACK, face() + BACK + FASCIA), render())));
        }
        return all;
    }

    private List<Work> lowest() {
        final double low = levels.tops().getFirst();
        final double head = low + front.head();
        final double left = front.at() - front.door() / 2;
        final double right = front.at() + front.door() / 2;
        final List<Work> all = new ArrayList<>();
        all.add(work("the glass left of the way in", glass(), x0(), left - POST, low, head));
        all.add(work("the glass right of the way in", glass(), right + POST, x1(), low, head));
        all.add(new Work("the post left of the way in", new Panel(box(left - POST, left, low, head, face() + BACK
                - POST, face() + BACK + PANE + POST), steel())));
        all.add(new Work("the post right of the way in", new Panel(box(right, right + POST, low, head, face() + BACK
                - POST, face() + BACK + PANE + POST), steel())));
        all.add(new Work("the fascia", new Panel(box(x0(), x1(), head, over(0), face() + BACK, face() + BACK
                + FASCIA), render())));
        all.add(new Work("the board", new Panel(board(), new Cover(new Materials.GlossPaint(), sign.red(),
                sign.green(), sign.blue(), false))));
        return all;
    }

    /** The board on the fascia, before it, in the middle of the front. */
    private Bounds board() {
        final double middle = (x0() + x1()) / 2;
        final double half = Math.min(BOARD, x1() - x0() - 2 * SIDE) / 2;
        final double head = levels.tops().getFirst() + front.head();
        return box(middle - half, middle + half, head + MARGIN, over(0) - MARGIN, face(), face() + BACK);
    }

    /** The name on the board, as glowing strokes just before it. */
    List<Sheet> sheets() {
        return List.of(new Lettered(sign, board(), false).sheet());
    }

    private Work work(final String name, final Cover cover, final double from, final double to, final double low,
                      final double high) {
        return new Work(name, new Panel(box(from, to, low, high, face() + BACK, face() + BACK + PANE), cover));
    }

    private double x0() {
        return room.box().least().across();
    }

    private double x1() {
        return room.box().most().across();
    }

    private Cover glass() {
        return new Cover(new Materials.Glass(), 1, 1, 1, true);
    }

    private Cover steel() {
        return new Cover(new Materials.BrushedSteel());
    }

    private Cover render() {
        return new Cover(new Materials.Render(), 0.93, 0.91, 0.86, false);
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(Math.min(x0, x1), Math.min(y0, y1), Math.min(z0, z1)), new Spot(Math.max(x0, x1),
                Math.max(y0, y1), Math.max(z0, z1)));
    }
}
