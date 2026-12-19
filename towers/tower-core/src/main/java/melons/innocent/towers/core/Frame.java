package melons.innocent.towers.core;

import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.List;

/**
 * What holds a tower up, as far as it is built: its floors, the columns round its edge, the walls of its core; and,
 * while it is being built, the crane beside it.
 */
record Frame(Skeleton skeleton, Progress progress) {

    /** A crane: how far off the tower its mast stands, how thick mast and jib are, how high over the top, how long. */
    private static final double OFF = 350;
    private static final double MAST = 180;
    private static final double OVER = 1_400;
    private static final double JIB = 4_500;

    List<Panel> panels() {
        final Made made = new Made();
        final List<Panel> panels = new ArrayList<>();
        final double wide = skeleton.wide();
        final double deep = skeleton.deep();
        for (int floor = 0; floor <= progress.frame(); floor++) {
            final double top = skeleton.levels().get(floor);
            // the lowest is what it is joined to its groundwork by
            final double thick = floor == 0 ? new Glue().thick() : Skeleton.SLAB;
            panels.add(made.concrete(made.box(-wide, wide, top - thick, top, -deep, deep)));
        }
        final double half = Skeleton.COLUMN / 2;
        if (progress.frame() > 0) {
            for (final double across : skeleton.across()) {
                for (final double along : skeleton.along()) {
                    if (Math.abs(across) == wide || Math.abs(along) == deep) {
                        final double x = Math.clamp(across, -wide + half, wide - half);
                        final double z = Math.clamp(along, -deep + half, deep - half);
                        panels.add(made.concrete(made.box(x - half, x + half, 0, progress.top() - Skeleton.SLAB,
                                z - half, z + half)));
                    }
                }
            }
        }
        panels.addAll(core(made));
        if (progress.building()) {
            panels.addAll(crane(made));
        }
        return panels;
    }

    private List<Panel> core(final Made made) {
        final double x = skeleton.core().most().across();
        final double z = skeleton.core().most().along();
        final double top = progress.coreTop();
        final double wall = Skeleton.WALL;
        return List.of(made.concrete(made.box(-x, x, 0, top, z - wall, z)),
                made.concrete(made.box(-x, x, 0, top, -z, -z + wall)),
                made.concrete(made.box(-x, -x + wall, 0, top, -z + wall, z - wall)),
                made.concrete(made.box(x - wall, x, 0, top, -z + wall, z - wall)));
    }

    /** The room the crane's mast takes. */
    Bounds mast() {
        final double x = skeleton.wide() + OFF;
        return new Made().box(x, x + MAST, 0, progress.coreTop() + OVER, -MAST / 2, MAST / 2);
    }

    /** The room its jib takes, out over the tower. */
    Bounds jib() {
        final double out = skeleton.wide() + OFF + MAST;
        final double top = progress.coreTop() + OVER;
        return new Made().box(out - JIB, out, top - MAST, top, -MAST / 3, MAST / 3);
    }

    private List<Panel> crane(final Made made) {
        return List.of(made.painted(mast(), 1, 0.78, 0.1), made.painted(jib(), 1, 0.78, 0.1));
    }
}
