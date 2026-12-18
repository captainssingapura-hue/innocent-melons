package melons.innocent.road.mapping;

import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Reads the expressways from the text they are kept as: a {@code road}, its sections, what carries it where the map
 * says, and the real line it was made from, or only its {@code end}, which ends it; a {@code fork}, where one road
 * leaves another or joins it; one road {@code over} another; what a road is by {@code name}, from where to where
 * along it; and junctions ({@link Joints}). One reading, once.
 */
final class Reading {

    /** Which part of a road's line says how wide its shoulder is, if any does. */
    private static final int SHOULDERED = 6;

    private final Governed governed;
    private final List<Mapped> roads = new ArrayList<>();
    private final List<Road> raised = new ArrayList<>();
    private final List<Fork> forks = new ArrayList<>();
    private final List<Separation> separations = new ArrayList<>();
    private final List<Section> sections = new ArrayList<>();
    private final List<Stretch> carried = new ArrayList<>();
    private final Joints joints = new Joints();
    private final List<SectionValues.Said<String>> names = new ArrayList<>();
    private String[] road = {};

    /** Of roads that are {@code governed} so. */
    Reading(final Governed governed) {
        this.governed = governed;
    }

    MappedRoads read(final List<String> lines) {
        all(lines);
        return new MappedRoads(governed, roads, forks, separations, joints.all(), new SectionValues<>(names));
    }

    /** Roads that have been raised, which say nothing of the real ones. */
    Network raised(final List<String> lines) {
        all(lines);
        return new Network(governed, raised, joints.all(), forks, separations, List.of());
    }

    private void all(final List<String> lines) {
        for (final String line : lines) {
            if (!line.startsWith("#") && !line.isBlank()) {
                final String[] parts = line.split("\t");
                if (joints.of(parts)) {
                    joints.said(parts);
                } else {
                    said(parts);
                }
            }
        }
    }

    private void said(final String[] line) {
        switch (line[0]) {
            case "road" -> {
                road = line;
                sections.clear();
                carried.clear();
            }
            case "section" -> sections.add(section(line));
            case "carried" -> carried.add(new Stretch(number(line[1]), number(line[2]), line[3].equals("tunnel")
                    ? new Carrier.Tunnel() : new Carrier.Bridge()));
            case "real" -> roads.add(new Mapped(road(), new Trace(Arrays.stream(line[1].split(" ")).map(this::place)
                    .toList())));
            case "end" -> raised.add(road());
            case "fork" -> forks.add(new Fork(line[1], line[2], number(line[3]), Side.valueOf(line[4])));
            case "name" -> names.add(new SectionValues.Said<>(new RoadSection(line[1], number(line[2]), number(
                    line[3])), line[4]));
            case "over" -> separations.add(new Separation(line[1], line[2], line[3],
                    new Given.Stated<>(number(line[4])), new Given.Derived<>()));
            default -> throw new IllegalArgumentException("nothing here is a " + line[0]);
        }
    }

    /**
     * A section as a line says it: so long, bending so, so many lanes; so steep, level if it does not say, or left to
     * be derived; and so high where it begins and ends, where it says.
     */
    private Section section(final String[] line) {
        final Section section = new Section(number(line[1]), carriageways().laid(Integer.parseInt(line[3]), most()))
                .bending(bend(number(line[2])));
        final Section sloped = line.length > 4 && line[4].equals(Writing.UNSAID) ? section : section.rising(new Grade(
                line.length > 4 ? number(line[4]) : 0));
        final Section begun = line.length > 5 && !line[5].equals(Writing.UNSAID) ? sloped.from(new Elevation(number(
                line[5]))) : sloped;
        return line.length > 6 && !line[6].equals(Writing.UNSAID) ? begun.to(new Elevation(number(line[6]))) : begun;
    }

    private Road road() {
        return new Road(road[1], asked(road[2].split(" ")), new Given.Derived<>(), new Given.Derived<>(),
                carriageways().strips(most()), end(road[4]), end(road[5]), sections, List.of(), carried);
    }

    private Carriageways carriageways() {
        final Side keeps = governed.by().keeps();
        return road.length > SHOULDERED ? new Carriageways(keeps, number(road[SHOULDERED].split(" ")[1]))
                : new Carriageways(keeps, asked(road[2].split(" ")));
    }

    private CommonRoad asked(final String[] asked) {
        return switch (asked[0]) {
            case "slip" -> new CommonRoad.Slip(CommonRoad.Slip.Speed.valueOf(asked[1]));
            case "expressway" -> new CommonRoad.Expressway(CommonRoad.Expressway.Speed.valueOf(asked[1]));
            case "street" -> new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.valueOf(
                    asked[1]));
            case "lane" -> new CommonRoad.Lane(CommonRoad.Lane.Speed.valueOf(asked[1]));
            default -> throw new IllegalArgumentException("no road here is a " + asked[0]);
        };
    }

    private End end(final String end) {
        final int gate = end.indexOf('/');
        final String[] at = end.split(" ");
        return gate >= 0 ? new End.Gate(end.substring(0, gate), end.substring(gate + 1))
                : at[0].equals("at") ? new End.Placed(new Pose(number(at[1]), number(at[2]), at.length > 4
                        ? number(at[4]) : 0, number(at[3])))
                 : end.equals("round") ? new End.Round() : new End.Free();
    }

    private Bend bend(final double curvature) {
        return curvature == 0 ? new Bend.Straight() : new Bend.Curve(1 / Math.abs(curvature),
                curvature > 0 ? Side.RIGHT : Side.LEFT);
    }

    private Trace.Place place(final String place) {
        final int comma = place.indexOf(',');
        return new Trace.Place(number(place.substring(0, comma)), number(place.substring(comma + 1)));
    }

    private int most() {
        return Integer.parseInt(road[3]);
    }

    private double number(final String number) {
        return Double.parseDouble(number);
    }
}
