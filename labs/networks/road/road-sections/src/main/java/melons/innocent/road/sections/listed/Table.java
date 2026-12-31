package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * A list of things that are all told alike, a line to each: what is told of them in the first line, and after it one
 * thing in each, with a tab between any two. It is read by people as well, in whatever shows a table.
 *
 * @param columns what is told of each
 * @param rows    each of them, as many words as there are columns
 */
public record Table(List<String> columns, List<List<String>> rows) implements Scalar {

    private static final char TAB = '\t';

    /** One of the things told. */
    public record Row(List<String> columns, List<String> words) implements Scalar {

        /** What is told in {@code column}. */
        public String said(final String column) {
            final int k = columns.indexOf(column);
            if (k < 0) {
                throw new IllegalArgumentException("no " + column + " is told, but " + columns);
            }
            return words.get(k);
        }
    }

    public Table {
        columns = List.copyOf(columns);
        rows = List.copyOf(rows);
        for (final List<String> row : rows) {
            if (row.size() != columns.size()) {
                throw new IllegalArgumentException(columns.size() + " words are told of each, and here " + row.size()
                        + ": " + row);
            }
            if (row.stream().anyMatch(word -> word.indexOf(TAB) >= 0 || word.indexOf('\n') >= 0)) {
                throw new IllegalArgumentException("a word goes on over neither a tab nor a line: " + row);
            }
        }
    }

    public List<Row> all() {
        return rows.stream().map(row -> new Row(columns, row)).toList();
    }

    public String text() {
        final StringBuilder text = new StringBuilder(String.join("\t", columns)).append('\n');
        rows.forEach(row -> text.append(String.join("\t", row)).append('\n'));
        return text.toString();
    }

    /** The one that is written in {@code lines}. */
    public Table(final List<String> lines) {
        this(new Words(lines.getFirst(), TAB).all(), lines.subList(1, lines.size()).stream().map(line -> new Words(line,
                TAB).all()).toList());
    }

    /** What stands in a line between any two of a mark; as many words as there are marks, and one more. */
    record Words(String line, char mark) implements Scalar {

        List<String> all() {
            final List<String> all = new ArrayList<>();
            int from = 0;
            for (int at = line.indexOf(mark); at >= 0; at = line.indexOf(mark, from)) {
                all.add(line.substring(from, at));
                from = at + 1;
            }
            all.add(line.substring(from));
            return all;
        }
    }
}
