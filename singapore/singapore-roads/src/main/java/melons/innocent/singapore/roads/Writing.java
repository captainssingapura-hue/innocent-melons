package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Heights;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/** Writes the expressways as the text they are kept as ({@link Reading}). In centimetres, to a hundredth. */
record Writing() implements StatelessFunctionalObject {

    List<String> written(final Expressways expressways) {
        final List<String> lines = new ArrayList<>(List.of("# Singapore's expressways, worked out from OpenStreetMap.",
                "# Map data (c) OpenStreetMap contributors, available under the Open Database License (ODbL)."));
        expressways.roads().forEach(road -> lines.addAll(road(road)));
        expressways.junctions().forEach(junction -> lines.addAll(junction(junction)));
        for (final Separation over : expressways.separations()) {
            lines.add(line("over", over.name(), over.upper(), over.lower(), number(over.near().or(0.0))));
        }
        return lines;
    }

    private List<String> road(final Mapped mapped) {
        final List<String> lines = new ArrayList<>(List.of(line("road", mapped.road().name(),
                asked(mapped.road().asked() instanceof CommonRoad road ? road : null), "" + (mapped.road().strips()
                        .count() - 2), number(mapped.start().x()), number(mapped.start().z()),
                String.format(Locale.ROOT, "%.9f", mapped.start().heading()), end(mapped.road().start()),
                end(mapped.road().finish()))));
        for (final Section section : mapped.road().sections()) {
            lines.add(line("section", number(section.length().or(0.0)), String.format(Locale.ROOT, "%.12e",
                    section.bend().curvature()), "" + (section.laid().stream().filter(l -> l.wide() > 0).count()
                    - 2)));
        }
        for (final Stretch stretch : mapped.road().carried()) {
            lines.add(line("carried", number(stretch.from()), number(stretch.to()),
                    stretch.carrier() instanceof Carrier.Tunnel ? "tunnel" : "bridge"));
        }
        lines.add(line("real", mapped.real().places().stream().map(p -> String.format(Locale.ROOT, "%.0f,%.0f", p.x(),
                p.z())).collect(Collectors.joining(" "))));
        return lines;
    }

    private List<String> junction(final Junction junction) {
        final List<String> lines = new ArrayList<>(List.of(switch (junction.heights()) {
            case Heights.Through through -> line("through", junction.name(), through.road(), number(through.at()));
            case Heights.Level level -> line("level", junction.name(), number(level.x()), number(level.z()));
        }));
        for (final Arm arm : junction.arms()) {
            lines.add(line("arm", arm.name(), String.format(Locale.ROOT, "%.3f", arm.bearing())));
        }
        return lines;
    }

    private String asked(final CommonRoad road) {
        return switch (road) {
            case CommonRoad.Expressway expressway -> "expressway " + expressway.at();
            case CommonRoad.Slip slip -> "slip " + slip.at();
            case null, default -> throw new IllegalArgumentException("not a road written here: " + road);
        };
    }

    private String end(final End end) {
        return switch (end) {
            case End.Gate(final String piece, final String gate) -> piece + "/" + gate;
            case End.Free free -> "free";
            case End.Placed placed -> "placed";
            case End.Round round -> "round";
        };
    }

    private String number(final double number) {
        return String.format(Locale.ROOT, "%.2f", number);
    }

    private String line(final String... parts) {
        return String.join("\t", parts);
    }
}
