package melons.innocent.houses.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.tenancies.core.Cut;

import java.util.ArrayList;
import java.util.List;

/**
 * What fills one opening of a house's frame, in the opening's own frame: the wall, whole or cut for the way in or a
 * window; round the way in a surround of timber, which is met, and round a window one that is only drawn, the pane
 * filling all of what it stands in; and the pane.
 */
record Infilling(Opening opening, Infill infill, Doorway doorway, Windows windows) {

    /** How wide a surround is, how deep, and how thick the bars across a window are; and how thick glass is. */
    private static final double SURROUND = 6;
    private static final double DEEP = 15;
    private static final double BAR = 3;
    private static final double GLASS = 1.5;
    /** How much wall is left each side of an opening cut in it, at the least. */
    private static final double LEFT = 10;

    Fabric wall() {
        final double half = infill.thick() / 2;
        final Bounds whole = box(0, opening.wide(), 0, opening.high(), -half, half);
        final List<Panel> boxes = new ArrayList<>();
        final List<Panel> trim = new ArrayList<>();
        if (opening.door()) {
            final Bounds hole = held(doorway.wide() + 2 * SURROUND, 0, doorway.high() + SURROUND, "way in");
            cut(boxes, whole, hole);
            round(boxes, hole, false);
        } else if (opening.window()) {
            final Bounds hole = held(windows.wide(), windows.sill(), windows.sill() + windows.high(), "window");
            cut(boxes, whole, hole);
            round(trim, hole, true);
            final double middle = opening.wide() / 2;
            trim.add(timber(box(middle - BAR, middle + BAR, hole.least().up() + SURROUND, hole.most().up() - SURROUND,
                    -BAR, BAR)));
        } else {
            boxes.add(new Panel(whole, infill.cover()));
        }
        return new Fabric(boxes, List.of(), trim, List.of());
    }

    Fabric pane() {
        final Bounds hole = held(windows.wide(), windows.sill(), windows.sill() + windows.high(), "window");
        return new Fabric(List.of(new Panel(box(hole.least().across(), hole.most().across(), hole.least().up(),
                hole.most().up(), -GLASS / 2, GLASS / 2), new Cover(new Materials.Glass(), 1, 1, 1, true))),
                List.of());
    }

    /** The hole so wide in the opening's middle from {@code low} to {@code high}, right through. */
    private Bounds held(final double wide, final double low, final double high, final String what) {
        if (wide + 2 * LEFT > opening.wide() || high > opening.high()) {
            throw new IllegalArgumentException("a " + what + " " + wide + " cm wide and " + high + " cm up to its head"
                    + " does not go in an opening " + opening.wide() + " by " + opening.high());
        }
        final double from = (opening.wide() - wide) / 2;
        return box(from, from + wide, low, high, -DEEP / 2, DEEP / 2);
    }

    private void cut(final List<Panel> boxes, final Bounds whole, final Bounds hole) {
        new Cut().without(whole, List.of(hole)).forEach(piece -> boxes.add(new Panel(piece, infill.cover())));
    }

    /** The surround of a hole, within it: up each side, over it, and where it is {@code closed}, under it. */
    private void round(final List<Panel> all, final Bounds hole, final boolean closed) {
        final double x0 = hole.least().across();
        final double x1 = hole.most().across();
        final double y0 = hole.least().up();
        final double y1 = hole.most().up();
        final double half = DEEP / 2;
        all.add(timber(box(x0, x0 + SURROUND, y0, y1, -half, half)));
        all.add(timber(box(x1 - SURROUND, x1, y0, y1, -half, half)));
        all.add(timber(box(x0 + SURROUND, x1 - SURROUND, y1 - SURROUND, y1, -half, half)));
        if (closed) {
            all.add(timber(box(x0 + SURROUND, x1 - SURROUND, y0, y0 + SURROUND, -half, half)));
        }
    }

    private Panel timber(final Bounds box) {
        return new Panel(box, new Cover(new Materials.Timber()));
    }

    private Bounds box(final double x0, final double x1, final double y0, final double y1, final double z0,
                       final double z1) {
        return new Bounds(new Spot(x0, y0, z0), new Spot(x1, y1, z1));
    }
}
