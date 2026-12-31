package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Some short lists in one text, one after another, each under what it is called.
 *
 * @param tables each by that
 */
record Pages(Map<String, Table> tables) implements Scalar {

    /** What a line begins with that says what the list under it is called. */
    private static final String CALLED = "= ";

    Table of(final String name) {
        return Optional.ofNullable(tables.get(name)).orElseThrow(() -> new IllegalArgumentException("no list of " + name
                + " is written, but of " + tables.keySet()));
    }

    String text() {
        final StringBuilder text = new StringBuilder();
        tables.forEach((name, table) -> text.append(text.isEmpty() ? "" : "\n").append(CALLED).append(name).append('\n')
                .append(table.text()));
        return text.toString();
    }

    Pages(final String text) {
        this(new Reading(text).tables());
    }

    /** Lists read from where they are written. */
    private record Reading(String text) implements Scalar {

        Map<String, Table> tables() {
            final Map<String, List<String>> lines = new LinkedHashMap<>();
            String name = "";
            for (final String line : text.lines().filter(one -> !one.isBlank()).toList()) {
                if (line.startsWith(CALLED)) {
                    name = line.substring(CALLED.length());
                } else {
                    lines.computeIfAbsent(name, any -> new ArrayList<>()).add(line);
                }
            }
            final Map<String, Table> tables = new LinkedHashMap<>();
            lines.forEach((one, said) -> tables.put(one, new Table(said)));
            return tables;
        }
    }
}
