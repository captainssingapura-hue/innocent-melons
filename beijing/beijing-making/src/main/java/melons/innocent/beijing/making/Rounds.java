package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.beijing.roads.Rings;
import melons.innocent.road.mapping.Carriageways;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.RoundOver;
import melons.innocent.road.tracing.Trace;
import melons.innocent.road.tracing.Traced;
import melons.innocent.road.tracing.Tracer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * The 2nd Ring's roundabouts over it, as photographs and maps have them, read from the text they are kept as: how large
 * each is, and which roads come to it where. In metres on the map.
 *
 * @param lines what it says, line by line
 */
record Rounds(List<String> lines) implements Scalar {

    private static final double METRE = 100;
    private static final String KEPT = "roundabouts.txt";
    /** The class of a bridge and of a road no map road was made of. */
    private static final CommonRoad.Street BRIDGE = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_30);
    private static final CommonRoad.Slip SLIP = new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_30);
    private static final CommonRoad.Street STREET = new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
            CommonRoad.Street.Speed.KMH_50);

    /** Them as they are kept. */
    Rounds() {
        this(new Text(KEPT).lines());
    }

    /** Text kept beside this, by its name. */
    private record Text(String name) {

        List<String> lines() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(Objects.requireNonNull(Rounds.class
                    .getResourceAsStream(name), name), StandardCharsets.UTF_8))) {
                return reader.lines().toList();
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /** Each, by what it is kept as, in the order they are said. */
    Map<String, Rounded> all() {
        final Map<String, List<String[]>> each = new LinkedHashMap<>();
        String round = null;
        for (final String line : lines) {
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            final String[] said = line.split("\t");
            round = said[0].equals("round") ? said[1] : round;
            each.computeIfAbsent(Objects.requireNonNull(round, "a roundabout is said first"), key -> new ArrayList<>())
                    .add(said);
        }
        final Map<String, Rounded> all = new LinkedHashMap<>();
        each.forEach((key, said) -> all.put(key, rounded(said)));
        return all;
    }

    /** The one kept as {@code key}. */
    Rounded one(final String key) {
        return Objects.requireNonNull(all().get(key), key);
    }

    private Rounded rounded(final List<String[]> said) {
        final String[] round = said.getFirst();
        final Carriageways across = new Carriageways(Rings.BEIJING.keeps(), BRIDGE);
        final int lanes = Integer.parseInt(round[10]);
        final RoundOver over = new RoundOver(round[2], new Pose(number(round[3]) * METRE, number(round[4]) * METRE,
                1.2 * METRE, number(round[5])), number(round[6]) * METRE, number(round[7]) * METRE, number(round[8])
                        * METRE, number(round[9]) * METRE, new RoundOver.Deck(BRIDGE, across.strips(lanes), across
                                .laid(lanes, lanes)), Rings.BEIJING.keeps(), number(round[12]) * METRE, Arrays.stream(
                                        round[11].split(",")).map(
                                        end -> side(end.strip())).collect(Collectors.toSet()));
        final Map<String, Double> room = new HashMap<>();
        said.stream().filter(line -> line[0].equals("under")).forEach(line -> room.put(line[1], number(line[2])));
        final List<Rounded.Come> comes = said.stream().filter(line -> line[0].equals("come")).map(line ->
                new Rounded.Come(side(line[1]), line[2], line[3], line[4].equals("in"), number(line[5]), number(
                        line[6]), line.length > 7 ? line[7] : line[3])).toList();
        final List<Rounded.Leave> leaves = said.stream().filter(line -> line[0].equals("leave")).map(line ->
                new Rounded.Leave(line[1], line[2], number(line[3]))).toList();
        final List<Rounded.Join> joins = said.stream().filter(line -> line[0].equals("join")).map(line ->
                new Rounded.Join(line[1], line[2])).toList();
        return new Rounded(over, comes, of(said, "gone"), of(said, "under"), leaves, joins, room, said.stream()
                .filter(line -> line[0].equals("missing")).map(this::missing).toList(), of(said, "also"));
    }

    private List<String> of(final List<String[]> said, final String what) {
        return said.stream().filter(line -> line[0].equals(what)).map(line -> line[1]).toList();
    }

    /** A road no map road was made of: one way, so many lanes, by the places said; a street, or a slip road. */
    private Road missing(final String[] line) {
        final int lanes = Integer.parseInt(line[2]);
        final CommonRoad asked = line.length > 4 && line[4].equals("slip") ? SLIP : STREET;
        final Carriageways across = new Carriageways(Rings.BEIJING.keeps(), asked);
        final Traced traced = new Tracer((one, other) -> one == other ? 0 : 1_000, METRE).traced(new Trace(Arrays
                .stream(line[3].split(" ")).map(place -> place.split(",")).map(place -> new Trace.Place(number(
                        place[0]) * METRE, number(place[1]) * METRE)).toList()));
        return new Road(line[1], asked, new Given.Derived<>(), new Given.Derived<>(), across.strips(lanes),
                new End.Placed(traced.start()), new End.Free(), traced.pieces().stream().map(piece -> new Section(
                        piece.length(), across.laid(lanes, lanes)).bending(piece.bend())).toList(), List.of(),
                List.of());
    }

    private Side side(final String end) {
        return end.equals("left") ? Side.LEFT : Side.RIGHT;
    }

    private double number(final String number) {
        return Double.parseDouble(number.strip());
    }

}
