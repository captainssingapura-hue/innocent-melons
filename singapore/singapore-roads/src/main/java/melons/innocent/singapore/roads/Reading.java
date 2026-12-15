package melons.innocent.singapore.roads;

import melons.innocent.road.spec.Arm;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Heights;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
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
 * says, and the real line it was made from, which ends it; a junction, on a road going {@code through} it or
 * {@code level}, and its arms; and one road {@code over} another. One reading, once.
 */
final class Reading {

    private final Carriageways carriageways = new Carriageways();
    private final List<Mapped> roads = new ArrayList<>();
    private final List<Junction> junctions = new ArrayList<>();
    private final List<Separation> separations = new ArrayList<>();
    private final List<Section> sections = new ArrayList<>();
    private final List<Stretch> carried = new ArrayList<>();
    private String[] road = {};

    Expressways read(final List<String> lines) {
        for (final String line : lines) {
            if (!line.startsWith("#") && !line.isBlank()) {
                said(line.split("\t"));
            }
        }
        return new Expressways(roads, junctions, separations);
    }

    private void said(final String[] line) {
        switch (line[0]) {
            case "road" -> {
                road = line;
                sections.clear();
                carried.clear();
            }
            case "section" -> sections.add(new Section(number(line[1]), carriageways.laid(Integer.parseInt(line[3]),
                    most())).bending(bend(number(line[2]))));
            case "carried" -> carried.add(new Stretch(number(line[1]), number(line[2]), line[3].equals("tunnel")
                    ? new Carrier.Tunnel() : new Carrier.Bridge()));
            case "real" -> roads.add(mapped(new Trace(Arrays.stream(line[1].split(" ")).map(this::place).toList())));
            case "through" -> junctions.add(new Junction(line[1], new Heights.Through(line[2], number(line[3])),
                    List.of(new Arm("none", 0))));
            case "level" -> junctions.add(new Junction(line[1], new Heights.Level(number(line[2]), number(line[3]), 0,
                    new Given.Derived<>()), List.of(new Arm("none", 0), new Arm("neither", 0))));
            case "arm" -> armed(new Arm(line[1], number(line[2])));
            case "over" -> separations.add(new Separation(line[1], line[2], line[3],
                    new Given.Stated<>(number(line[4])), new Given.Derived<>()));
            default -> throw new IllegalArgumentException("nothing here is a " + line[0]);
        }
    }

    /** The last junction read with {@code arm} too, in place of those it was begun with. */
    private void armed(final Arm arm) {
        final Junction junction = junctions.removeLast();
        final List<Arm> arms = new ArrayList<>(junction.arms());
        final int begun = arms.indexOf(new Arm("none", 0));
        final int next = arms.indexOf(new Arm("neither", 0));
        if (begun >= 0) {
            arms.set(begun, arm);
        } else if (next >= 0) {
            arms.set(next, arm);
        } else {
            arms.add(arm);
        }
        junctions.add(new Junction(junction.name(), junction.heights(), arms));
    }

    private Mapped mapped(final Trace real) {
        final Pose start = new Pose(number(road[4]), number(road[5]), 0, number(road[6]));
        return new Mapped(new Road(road[1], asked(road[2].split(" ")), new Given.Derived<>(), new Given.Derived<>(),
                carriageways.strips(most()), end(road[7], start), end(road[8], start), sections, List.of(), carried),
                start, real);
    }

    private CommonRoad asked(final String[] asked) {
        return asked[0].equals("slip") ? new CommonRoad.Slip(CommonRoad.Slip.Speed.valueOf(asked[1]))
                : new CommonRoad.Expressway(CommonRoad.Expressway.Speed.valueOf(asked[1]));
    }

    private End end(final String end, final Pose start) {
        final int gate = end.indexOf('/');
        return gate >= 0 ? new End.Gate(end.substring(0, gate), end.substring(gate + 1))
                : end.equals("placed") ? new End.Placed(start) : new End.Free();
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
