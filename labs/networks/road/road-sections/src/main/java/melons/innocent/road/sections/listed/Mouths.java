package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Mouth;
import melons.innocent.road.spec.Given;

import java.util.ArrayList;
import java.util.List;

/**
 * The junctions of a map as they are written: every mouth of each, one after another round it, and the roads that lead
 * through any.
 *
 * @param mouths the mouths
 * @param leads  the roads that lead
 */
record Mouths(Table mouths, Table leads) implements Scalar {

    private static final String IN = "in";
    private static final String OUT = "out";

    /** Those of {@code junctions}. */
    Mouths(final List<JunctionSection> junctions) {
        this(new Writing(junctions).mouths(), new Writing(junctions).leads());
    }

    /** The junction called {@code name}. */
    JunctionSection junction(final String name) {
        final Figures figures = new Figures();
        return new JunctionSection(name, mouths.all().stream().filter(row -> row.said("junction").equals(name)).map(
                row -> new Mouth(row.said("mouth"), row.said("of"), row.said("way").equals(IN), figures.end(row, figures
                        .lanes(row.said("across"))), figures.centimetres(row.said("corner")))).toList(), leads.all()
                                .stream().filter(row -> row.said("junction").equals(name)).map(row ->
                                        new JunctionSection.Lead(row.said("comes"), row.said("goes"))).toList(),
                new Given.Derived<>());
    }

    /** Junctions put into lists. */
    private record Writing(List<JunctionSection> junctions) implements Scalar {

        Table mouths() {
            final Figures figures = new Figures();
            final List<String> columns = new ArrayList<>(List.of("junction", "mouth", "of", "way", "across"));
            columns.addAll(Figures.END);
            columns.add("corner");
            final List<List<String>> rows = new ArrayList<>();
            for (final JunctionSection junction : junctions) {
                if (junction.ways().stated().isPresent()) {
                    throw new IllegalArgumentException(junction.name() + " states its ways, and there is no list of"
                            + " those yet");
                }
                for (final Mouth mouth : junction.mouths()) {
                    final List<String> row = new ArrayList<>(List.of(junction.name(), mouth.name(), mouth.street(),
                            mouth.in() ? IN : OUT, figures.lanes(mouth.end().lanes())));
                    row.addAll(figures.end(mouth.end()));
                    row.add(figures.metres(mouth.corner()));
                    rows.add(row);
                }
            }
            return new Table(columns, rows);
        }

        Table leads() {
            return new Table(List.of("junction", "comes", "goes"), junctions.stream().flatMap(junction -> junction
                    .leads().stream().map(lead -> List.of(junction.name(), lead.comes(), lead.goes()))).toList());
        }
    }
}
