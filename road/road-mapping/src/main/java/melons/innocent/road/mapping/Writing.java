package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.common.CommonRoad;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Writes the expressways as the text they are kept as ({@link Reading}), and a network of them that has been raised.
 *
 * @param called what they are
 * @param digits how exactly what is in centimetres is written: to how many digits after the point
 */
record Writing(String called, int digits) implements StatelessFunctionalObject {

    /** To a hundredth, as they are made from a map; what is raised is in many more and shorter lengths. */
    private static final int MADE = 2;
    private static final int RAISED = 5;
    /** What is written where something is not said, and left to be derived. */
    static final String UNSAID = "~";
    private static final String WHOSE = "# Map data (c) OpenStreetMap contributors, available under the Open Database"
            + " License (ODbL).";

    Writing(final String called, final boolean raised) {
        this(called, raised ? RAISED : MADE);
    }

    private List<String> headed() {
        return new ArrayList<>(List.of("# " + called + ", worked out from OpenStreetMap.", WHOSE));
    }

    List<String> written(final MappedRoads made) {
        final List<String> lines = headed();
        for (final Mapped mapped : made.roads()) {
            lines.addAll(road(mapped.road()));
            lines.add(line("real", mapped.real().places().stream().map(p -> String.format(Locale.ROOT, "%.0f,%.0f",
                    p.x(), p.z())).collect(Collectors.joining(" "))));
        }
        lines.addAll(between(made.forks(), made.separations()));
        made.names().said().forEach(one -> lines.add(line("name", one.section().road(), number(one.section().from()),
                number(one.section().to()), one.value())));
        made.junctions().forEach(junction -> lines.addAll(junction(junction)));
        return lines;
    }

    /** A network of them, its sections rising and falling, with nothing of the real roads they were made from. */
    List<String> written(final Network network) {
        final List<String> lines = headed();
        for (final Road road : network.roads()) {
            lines.addAll(road(road));
            lines.add("end");
        }
        lines.addAll(between(network.forks(), network.separations()));
        network.junctions().forEach(junction -> lines.addAll(junction(junction)));
        return lines;
    }

    private List<String> between(final List<Fork> forks, final List<Separation> separations) {
        final List<String> lines = new ArrayList<>();
        for (final Fork fork : forks) {
            lines.add(line("fork", fork.name(), fork.road(), number(fork.at()), fork.side().name()));
        }
        for (final Separation over : separations) {
            lines.add(line("over", over.name(), over.upper(), over.lower(), number(over.near().or(0.0))));
        }
        return lines;
    }

    private List<String> junction(final Junction junction) {
        final String plain = line("junction", junction.name(), number(junction.x()), number(junction.z()), number(
                junction.up()));
        final List<String> lines = new ArrayList<>(List.of(junction.round().stated().map(round -> line(plain, number(
                round.x()), number(round.z()), number(round.radius()))).orElse(plain)));
        for (final Arm arm : junction.arms()) {
            lines.add(line("arm", arm.name(), number(arm.corner().or(0.0))));
            arm.mouths().forEach(mouth -> lines.add(line("mouth", mouth.name(), number(mouth.x()), number(mouth.z()),
                    String.format(Locale.ROOT, "%.9f", mouth.facing()))));
        }
        return lines;
    }

    private List<String> road(final Road road) {
        final List<String> lines = new ArrayList<>(List.of(line("road", road.name(), asked(road.asked()
                instanceof CommonRoad common ? common : null), "" + (road.strips().count() - 2), end(road.start()),
                end(road.finish()))));
        // only where it is not as wide as on most such roads
        final Carriageways most = new Carriageways(road.strips().lined() == Side.RIGHT ? Side.LEFT : Side.RIGHT,
                (CommonRoad) road.asked());
        final double outer = most.outer(road.sections().getFirst());
        if (outer != most.outer()) {
            lines.set(0, line(lines.getFirst(), "shoulder " + number(outer)));
        }
        for (final Section section : road.sections()) {
            final String laid = line("section", number(section.length().or(0.0)), String.format(Locale.ROOT, "%.12e",
                    section.bend().curvature()), "" + (section.laid().stream().filter(l -> l.wide() > 0).count() - 2));
            // a slope only where it is stated and not level, or left to be derived; how high, only where that is said
            final String slope = section.slope().stated().map(grade -> String.format(Locale.ROOT, "%.9f", grade
                    .percent())).orElse(UNSAID);
            final boolean high = section.start().stated().isPresent() || section.end().stated().isPresent();
            lines.add(high ? line(laid, slope, up(section.start()), up(section.end()))
                    : section.slope().stated().filter(grade -> grade.percent() == 0).isPresent() ? laid
                    : line(laid, slope));
        }
        for (final Stretch stretch : road.carried()) {
            lines.add(line("carried", number(stretch.from()), number(stretch.to()),
                    stretch.carrier() instanceof Carrier.Tunnel ? "tunnel" : "bridge"));
        }
        return lines;
    }

    private String asked(final CommonRoad road) {
        return switch (road) {
            case CommonRoad.Expressway expressway -> "expressway " + expressway.at();
            case CommonRoad.Slip slip -> "slip " + slip.at();
            case CommonRoad.Street street -> "street " + street.at();
            case CommonRoad.Lane lane -> "lane " + lane.at();
            case null, default -> throw new IllegalArgumentException("not a road written here: " + road);
        };
    }

    private String end(final End end) {
        return switch (end) {
            case End.Gate(final String piece, final String gate) -> piece + "/" + gate;
            case End.Free free -> "free";
            case End.Placed(final Pose at) -> "at " + number(at.x()) + " " + number(at.z()) + String.format(Locale.ROOT,
                    " %.9f", at.heading()) + (at.up() == 0 ? "" : " " + number(at.up()));
            case End.Round round -> "round";
        };
    }

    /** How high a section is said to be, or that it is not said. */
    private String up(final Given<Elevation> said) {
        return said.stated().map(elevation -> number(elevation.up())).orElse(UNSAID);
    }

    private String number(final double number) {
        return String.format(Locale.ROOT, "%." + digits + "f", number);
    }

    private String line(final String... parts) {
        return String.join("\t", parts);
    }
}
