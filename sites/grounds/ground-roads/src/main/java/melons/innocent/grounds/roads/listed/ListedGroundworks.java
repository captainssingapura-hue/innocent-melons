package melons.innocent.grounds.roads.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.sections.listed.Table;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The groundworks of a map of roads as they are written down and sent: one list, a row to each, told by the section it
 * is under, and so under all of that and nothing else. What is said of one is said as wherever groundworks are
 * written, but in one line, and piers that stand evenly are told together.
 *
 * @param text the list
 */
public record ListedGroundworks(String text) implements Scalar {

    private static final List<String> COLUMNS = List.of("stretch", "section", "kind", "said of it");
    private static final String SUPPORTS = "supports";
    private static final String BETWEEN = "; ";
    private static final double METRE = 100;
    private static final double FINE = 1_000;

    /** {@code works} written down, each under one section and called after that. */
    public ListedGroundworks(final List<Supporting> works) {
        this(new Table(COLUMNS, works.stream().map(work -> new Writing(work).row()).toList()).text());
    }

    /** What is written, under the sections of {@code map}. */
    public List<Supporting> under(final RoadMap map) {
        final Map<String, Section> sections = new HashMap<>();
        map.sections().stream().map(Owned::section).forEach(one -> sections.put(one.name(), one));
        return new Table(text.lines().toList()).all().stream().map(row -> {
            final SectionId id = new SectionId(row.said("stretch"), Integer.parseInt(row.said("section")));
            final String name = id.name();
            return read(row, id.under(), Optional.ofNullable(sections.get(name)).orElseThrow(() ->
                    new IllegalArgumentException("something is under " + name + ", and there is no such section")));
        }).toList();
    }

    private Supporting read(final Table.Row row, final String name, final Section on) {
        final StringBuilder said = new StringBuilder(row.said("kind")).append(' ').append(name).append('\n').append(
                SUPPORTS).append(' ').append(all(on)).append('\n');
        String rest = row.said("said of it");
        for (int at = rest.indexOf(BETWEEN); at >= 0; at = rest.indexOf(BETWEEN)) {
            new Piers(List.of(rest.substring(0, at))).each().forEach(line -> said.append(line).append('\n'));
            rest = rest.substring(at + BETWEEN.length());
        }
        new Piers(List.of(rest)).each().forEach(line -> said.append(line).append('\n'));
        return new SupportingText().read(said.toString());
    }

    /** All of a section, as what it lies on says that. */
    private String all(final Section on) {
        return switch (on.works()) {
            case Lengthwise along -> String.format(Locale.ROOT, "0 %.3f %s", Math.ceil(along.length() / METRE * FINE)
                    / FINE, on.name());
            default -> on.name();
        };
    }

    /** A groundwork put into the list. */
    private record Writing(Supporting work) implements Scalar {

        List<String> row() {
            final SectionId id = new SectionId(work.supports().getFirst().of());
            if (work.supports().size() != 1 || !work.name().equals(id.under())) {
                throw new IllegalArgumentException(work.name() + " is not called after the one section it is under");
            }
            // first what is said of it, and then what it is and what it is called
            final List<String> lines = new SupportingText().text(work, "written").lines().skip(1).map(this::plainly)
                    .toList();
            final String kind = lines.getFirst();
            return List.of(id.stretch(), String.valueOf(id.number()), kind.substring(0, kind.indexOf(' ')), String.join(
                    BETWEEN, new Piers(lines.stream().skip(1).filter(line -> !line.startsWith(SUPPORTS)).toList())
                            .together()));
        }

        /** With no more than one space anywhere. */
        private String plainly(final String line) {
            String said = line.strip();
            while (said.contains("  ")) {
                said = said.replace("  ", " ");
            }
            return said;
        }
    }
}
