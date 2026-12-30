package melons.innocent.grounds.real;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

/**
 * The files of one survey laid side by side as the sheets of a map are, so that there is no border where one ends and
 * the next goes on. Its border is that of all of them together, and of what is missing among them.
 */
final class SurveySheets {

    /** A sheet, its first point so many across and down from the first of all. */
    private record Sheet(SurveyFile file, int column, int row) {

        private boolean holds(final int across, final int down) {
            return across >= column && down >= row && across < column + file.width() && down < row + file.height();
        }
    }

    /** An oblong no sheet covers, from the last points round it that one does. */
    private record Missing(int left, int right, int top, int bottom) {

        /** How far off a spot is, in points; less than nothing, within it. */
        private double off(final double across, final double down) {
            final double aside = Math.max(left - across, across - right);
            final double over = Math.max(top - down, down - bottom);
            return aside <= 0 && over <= 0 ? Math.max(aside, over) : Math.hypot(Math.max(0, aside), Math.max(0, over));
        }
    }

    private final SurveyFile first;
    private final int left;
    private final int top;
    private final int columns;
    private final int rows;
    private final List<Sheet> sheets = new ArrayList<>();
    private final List<Missing> missing = new ArrayList<>();

    /** {@code files}, one at least, each beside the first. */
    SurveySheets(final List<SurveyFile> files) {
        this.first = files.getFirst();
        final Grid.On on = new Grid.On(0, 0);
        final int[] across = files.stream().mapToInt(file -> (int) Math.rint(first.across(on) - file.across(on)))
                .toArray();
        final int[] down = files.stream().mapToInt(file -> (int) Math.rint(first.down(on) - file.down(on))).toArray();
        this.left = IntStream.of(across).min().orElseThrow();
        this.top = IntStream.of(down).min().orElseThrow();
        for (int file = 0; file < files.size(); file++) {
            sheets.add(new Sheet(files.get(file), across[file] - left, down[file] - top));
        }
        this.columns = sheets.stream().mapToInt(sheet -> sheet.column() + sheet.file().width()).max().orElseThrow();
        this.rows = sheets.stream().mapToInt(sheet -> sheet.row() + sheet.file().height()).max().orElseThrow();
        final int[] aside = sheets.stream().flatMapToInt(sheet -> IntStream.of(sheet.column(), sheet.column() + sheet
                .file().width())).sorted().distinct().toArray();
        final int[] over = sheets.stream().flatMapToInt(sheet -> IntStream.of(sheet.row(), sheet.row() + sheet.file()
                .height())).sorted().distinct().toArray();
        for (int column = 1; column < aside.length; column++) {
            for (int row = 1; row < over.length; row++) {
                if (!covered(aside[column - 1], over[row - 1])) {
                    missing.add(new Missing(aside[column - 1] - 1, aside[column], over[row - 1] - 1, over[row]));
                }
            }
        }
    }

    private boolean covered(final int across, final int down) {
        return sheets.stream().anyMatch(sheet -> sheet.holds(across, down));
    }

    Grid grid() {
        return first.grid();
    }

    /** How many points across from the left of them all a spot of the grid is, and down from the top. */
    double across(final Grid.On on) {
        return first.across(on) - left;
    }

    double down(final Grid.On on) {
        return first.down(on) - top;
    }

    /** How far within what they cover it is so many points across and down, in metres; less than nothing, outside. */
    double within(final double across, final double down) {
        double within = Math.min(Math.min(across, columns - 1 - across), Math.min(down, rows - 1 - down));
        for (final Missing one : missing) {
            within = Math.min(within, one.off(across, down));
        }
        return within * first.apart();
    }

    /** How high it is between their points, in metres; it is to be within them. */
    double metres(final double across, final double down) {
        final int column = Math.clamp((int) across, 0, columns - 2);
        final int row = Math.clamp((int) down, 0, rows - 2);
        final double x = across - column;
        final double y = down - row;
        return (1 - y) * ((1 - x) * at(column, row) + x * at(column + 1, row)) + y * ((1 - x) * at(column, row + 1) + x
                * at(column + 1, row + 1));
    }

    /** How high it is at a point, by the first sheet it is on; no number, where one is missing. */
    private float at(final int across, final int down) {
        for (final Sheet sheet : sheets) {
            if (sheet.holds(across, down)) {
                return sheet.file().at(across - sheet.column(), down - sheet.row());
            }
        }
        return Float.NaN;
    }
}
