package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The kinds of section there are on a map, each by what it is called.
 *
 * @param classes what the classes of road are called
 * @param named   the kinds
 */
record Kinds(Classes classes, Map<String, Kind> named) implements Scalar {

    private static final List<String> COLUMNS = List.of("kind", "is", "class", "told along", "across in", "across out",
            "both ways", "branch on", "branch across", "branch fall", "nose");
    private static final String NONE = "-";
    private static final String ROAD = "road";
    private static final String JUNCTION = "junction";

    /** Those of {@code kinds}, each called by what tells it from the others. */
    Kinds(final Classes classes, final List<Kind> kinds) {
        this(classes, new Naming(classes).named(kinds));
    }

    String word(final Kind one) {
        return named.entrySet().stream().filter(entry -> entry.getValue().equals(one)).map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();
    }

    Kind of(final String word) {
        return Optional.ofNullable(named.get(word)).orElseThrow(() -> new IllegalArgumentException(
                "no kind of section is called " + word));
    }

    Table table() {
        final Figures figures = new Figures();
        final List<List<String>> rows = new ArrayList<>();
        named.forEach((word, kind) -> rows.add(switch (kind) {
            case Kind.Plain one -> List.of(word, ROAD, classes.word(one.asked()), said(one.along()), figures.lanes(one
                    .in()), figures.lanes(one.out()), one.both().map(figures::both).orElse(NONE), NONE, NONE, NONE,
                    NONE);
            case Kind.Fork one -> List.of(word, one.parts().name().toLowerCase(Locale.ROOT), classes.word(one.asked()),
                    NONE, figures.lanes(one.in()), figures.lanes(one.out()), one.both().map(figures::both).orElse(NONE),
                    said(one.side()), figures.lanes(one.branch()), figures.percent(one.banked().percent()), figures
                            .metres(one.nose()));
            case Kind.Junction one -> List.of(word, JUNCTION, classes.word(one.asked()), NONE, NONE, NONE, NONE, NONE,
                    NONE, NONE, NONE);
        }));
        return new Table(COLUMNS, rows);
    }

    private String said(final Side side) {
        return side.name().toLowerCase(Locale.ROOT);
    }

    /** Those that are written in {@code table}. */
    Kinds(final Classes classes, final Table table) {
        this(classes, new Reading(classes).kinds(table));
    }

    /** Kinds read from where they are written. */
    private record Reading(Classes classes) implements Scalar {

        Map<String, Kind> kinds(final Table table) {
            final Map<String, Kind> kinds = new LinkedHashMap<>();
            table.all().forEach(row -> kinds.put(row.said("kind"), kind(row)));
            return kinds;
        }

        private Kind kind(final Table.Row row) {
            final Figures figures = new Figures();
            final String is = row.said("is");
            final var asked = classes.of(row.said("class"));
            if (is.equals(JUNCTION)) {
                return new Kind.Junction(asked);
            }
            final Lanes in = figures.lanes(row.said("across in"));
            final Lanes out = figures.lanes(row.said("across out"));
            final var both = Optional.of(row.said("both ways")).filter(said -> !said.equals(NONE)).map(figures::both);
            return is.equals(ROAD) ? new Kind.Plain(asked, side(row.said("told along")), in, out, both) : new Kind.Fork(
                    asked, ForkSection.Kind.valueOf(is.toUpperCase(Locale.ROOT)), in, out, both, side(row.said(
                            "branch on")), figures.lanes(row.said("branch across")), new Crossfall(Double.parseDouble(
                                    row.said("branch fall"))), figures.centimetres(row.said("nose")));
        }

        private Side side(final String said) {
            return Side.valueOf(said.toUpperCase(Locale.ROOT));
        }
    }
}
