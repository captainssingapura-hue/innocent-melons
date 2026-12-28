package melons.innocent.earth.regions.text;

import melons.innocent.earth.regions.Cells;

import java.util.Locale;

/**
 * Where a region is, to be written: how large it is, how far it goes, and the ways round it.
 *
 * @param cells  whose each cell is
 * @param whose  what its own cells are
 * @param box    where they lie
 * @param beside what the others are called
 */
record Shape(Cells cells, int whose, Box box, Beside beside) {

    /** It written under what is there. */
    void on(final Page page) {
        final Degrees degrees = new Degrees();
        page.line("  size", String.format(Locale.ROOT, "%,d cells, %,.0f km2", box.cells(), box.km2()));
        page.line("  from", degrees.north(cells.north() - box.top()) + " to " + degrees.north(cells.north() - box
                .bottom()) + ", " + degrees.east(cells.west() + box.left()) + " to " + degrees.east(cells.west() + box
                .right()));
        for (final Outline outline : new Tracing(cells, whose, box).outlines()) {
            page.line("  outline", "from " + degrees.north(cells.north() - outline.row()) + ' ' + degrees.east(cells
                    .west() + outline.column()));
            for (final Side side : outline.sides()) {
                page.line("    beside", beside.said(side.beside()));
                page.words("      ", side.steps().stream().map(step -> step.way().letter() + String.valueOf(step
                        .far())));
            }
        }
    }
}
