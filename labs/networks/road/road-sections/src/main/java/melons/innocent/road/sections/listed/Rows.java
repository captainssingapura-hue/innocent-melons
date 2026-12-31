package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.spec.Requirement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sections read from a list, a row to each: which it is, its kind, what it is of, where it begins, and by so many
 * places along it how it bends, rises and falls across from there.
 *
 * @param kinds  the kinds of section there are
 * @param mouths the junctions' mouths
 */
record Rows(Kinds kinds, Mouths mouths) implements Scalar {

    static final List<String> COLUMNS = List.of("stretch", "section", "kind", "of", "east", "north", "up", "heading",
            "slope", "fall", "bend", "fall going", "bends", "slopes", "falls");

    private static final String NONE = "-";
    private static final String ROAD = "road ";
    private static final String INTERSECTION = "intersection ";

    Requirement asked(final Table.Row row) {
        return kinds.of(row.said("kind")).asked();
    }

    Owned.Owner owner(final Table.Row row) {
        final String of = row.said("of");
        return of.startsWith(ROAD) ? new Owned.Owner.OfRoad(of.substring(ROAD.length()))
                : new Owned.Owner.OfIntersection(of.substring(INTERSECTION.length()));
    }

    Section section(final Table.Row row) {
        final String name = new SectionId(row.said("stretch"), Integer.parseInt(row.said("section"))).name();
        return switch (kinds.of(row.said("kind"))) {
            case Kind.Plain one -> new PlainSection(name, from(row, one.in()), line(row), one.along(), one.out(), one
                    .both());
            case Kind.Fork one -> new ForkSection(name, one.parts(), from(row, one.in()), run(line(row)), one.out(), one
                    .side(), one.branch(), one.banked(), one.nose(), one.both());
            case Kind.Junction one -> mouths.junction(name);
        };
    }

    private End from(final Table.Row row, final Lanes lanes) {
        return new Figures().end(row, lanes);
    }

    private Line line(final Table.Row row) {
        final Figures figures = new Figures();
        return new Line(figures.bends(row.said("bends")), figures.percents(row.said("slopes")), figures.percents(row
                .said("falls")), figures.going(row.said("fall going")));
    }

    private Run run(final Line line) {
        return new Run(line.length(), new Curvature(line.bends().getLast().to()), new Grade(line.slopes().getLast()
                .to()),
                new Crossfall(line.falls().getLast().to()));
    }

    /** A section to be put into the list, and the class of road it is. */
    record Kinded(Section section, Requirement asked) implements Scalar {

        Kind kind() {
            return switch (section) {
                case PlainSection one -> new Kind.Plain(asked, one.along(), one.from().lanes(), one.lanes(), one
                        .both());
                case ForkSection one -> new Kind.Fork(asked, one.kind(), one.from().lanes(), one.main(), one.both(), one
                        .side(), one.branch(), one.banked(), one.nose());
                case JunctionSection one -> new Kind.Junction(asked);
            };
        }

        List<String> row(final Owned.Owner of, final Kinds kinds) {
            final SectionId id = new SectionId(section.name());
            final List<String> row = new ArrayList<>(List.of(id.stretch(), String.valueOf(id.number()), kinds.word(
                    kind()), switch (of) {
                        case Owned.Owner.OfRoad road -> ROAD + road.name();
                        case Owned.Owner.OfIntersection crossing -> INTERSECTION + crossing.name();
                    }));
            switch (section) {
                case PlainSection one -> row.addAll(told(one.from(), one.line()));
                case ForkSection one -> row.addAll(told(one.from(), new Line(one.run())));
                case JunctionSection one -> row.addAll(Collections.nCopies(COLUMNS.size() - row.size(), NONE));
            }
            return row;
        }

        private List<String> told(final End from, final Line line) {
            final Figures figures = new Figures();
            final List<String> told = new ArrayList<>(figures.end(from));
            told.addAll(List.of(figures.going(line.going()), figures.bends(line.bends()), figures.percents(line
                    .slopes()), figures.percents(line.falls())));
            return told;
        }
    }
}
