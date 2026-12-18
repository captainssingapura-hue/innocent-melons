package melons.innocent.towers.core;

import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.Function;

/**
 * What closes a tower in, bay by bay and storey by storey, as far as it is closed in; with the panes that are broken
 * left out. Whatever the envelope, a cell is laid out as one standing before it has it, so no envelope knows which
 * side it is on.
 */
record Skin(Skeleton skeleton, Envelope envelope, Progress progress, Wear wear) {

    /** One bay of one storey of one side. */
    private record Cell(Skeleton skeleton, Side side, int bay, int storey, double from, double foot, double wide,
                        double high) {

        /** A piece of it: so far along from its edge, up from its floor, and out. */
        Panel at(final Function<Bounds, Panel> of, final double u0, final double u1, final double v0, final double v1,
                 final double d0, final double d1) {
            return of.apply(side.box(skeleton, from + u0, from + u1, foot + v0, foot + v1, d0, d1));
        }
    }

    List<Panel> panels() {
        final List<Panel> panels = new ArrayList<>();
        for (final Side side : Side.values()) {
            final List<Double> lines = side.across() ? skeleton.across() : skeleton.along();
            for (int storey = 0; storey < progress.closed(); storey++) {
                final double foot = skeleton.levels().get(storey);
                for (int bay = 0; bay + 1 < lines.size(); bay++) {
                    panels.addAll(filled(new Cell(skeleton, side, bay, storey, lines.get(bay), foot,
                            lines.get(bay + 1) - lines.get(bay), skeleton.levels().get(storey + 1) - foot)));
                }
            }
        }
        return panels;
    }

    /** Whether the pane of that cell is whole. */
    private boolean whole(final Cell cell) {
        return new SplittableRandom(wear.seed() * 31 + cell.side().ordinal() * 7_919L + cell.bay() * 104_729L
                + cell.storey() * 1_299_709L).nextDouble() >= wear.broken();
    }

    private List<Panel> filled(final Cell cell) {
        final Made made = new Made();
        final double w = cell.wide();
        final double h = cell.high();
        final List<Panel> panels = new ArrayList<>();
        final List<Panel> glass = new ArrayList<>();
        switch (envelope) {
            case Envelope.CurtainWall wall -> {
                panels.add(cell.at(made::steel, 0, w, 0, 90, 0, 6));
                panels.add(cell.at(made::steel, 0, 8, 90, h, 0, 12));
                glass.add(cell.at(made::glass, 8, w, 90, h, 2, 4));
            }
            case Envelope.Banded banded -> {
                panels.add(cell.at(made::concrete, 0, w, 0, 130, 0, 20));
                panels.add(cell.at(made::concrete, 0, w, h - 40, h, 0, 20));
                glass.add(cell.at(made::glass, 0, w, 130, h - 40, 6, 8));
            }
            case Envelope.Punched punched -> {
                panels.add(cell.at(made::brick, 0, w, 0, 100, 0, 25));
                panels.add(cell.at(made::brick, 0, w, h - 80, h, 0, 25));
                panels.add(cell.at(made::brick, 0, w * 0.25, 100, h - 80, 0, 25));
                panels.add(cell.at(made::brick, w * 0.75, w, 100, h - 80, 0, 25));
                glass.add(cell.at(made::glass, w * 0.25, w * 0.75, 100, h - 80, 8, 10));
            }
            case Envelope.Finned finned -> {
                panels.add(cell.at(made::concrete, 0, w, 0, 60, 0, 10));
                panels.add(cell.at(made::bronze, 0, 12, 0, h, 0, 60));
                glass.add(cell.at(made::glass, 12, w, 60, h, 0, 2));
            }
        }
        if (whole(cell)) {
            panels.addAll(glass);
        }
        return panels;
    }
}
