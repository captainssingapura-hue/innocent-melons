package melons.innocent.extended.seats;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.parts.core.Apart;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Spot;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A car's front seat and its rear bench: every form closed, every piece at what it is joined to and none in another,
 * however the seat is slid and leans and however thick its sheet is; and what the American rules want of a front
 * seat's head rest and of its back.
 */
class CarSeatsTest {

    private static final double LEAST = 0.2;
    private static final double GLUE = 0.65;
    private static final double FINE = 0.2;
    private static final String FRONT = "front seat";
    private final CarSeatLines lines = new CarSeatLines(new Vec3(39, 53, -134), new CarSeatRoom(29, -165, -100));
    private final BenchMade bench = new BenchMade("rear seat", new BenchLines(new Vec3(0, 56, -205),
            new BenchRoom(38, -195, -232.2, 67, 13, 42), 132, 126));

    @Test
    void everyFormClosedAndFacingOut() {
        Stream.concat(seat(lines).pieces().stream(), bench.pieces().stream()).forEach(p -> {
            assertEquals(0, new Closing().open(p.form()), p.name());
            assertTrue(new Weighing().volume(p.form()) > 0, p.name());
        });
    }

    @Test
    void everyPieceAtWhatItIsJoinedTo() {
        assertEquals(List.of(), loose(seat(lines).pieces(), seat(lines).joints()));
        assertEquals(List.of(), loose(bench.pieces(), bench.joints()));
    }

    @Test
    void ofEveryKindACarsSeatIsMadeOf() {
        final Set<Leaf<?>> kinds = Stream.concat(seat(lines).pieces().stream(), bench.pieces().stream())
                .map(Piece::kind).collect(Collectors.toSet());
        assertEquals(Set.of(new SeatParts.SeatPan(), new SeatParts.SeatBackFrame(), new SeatParts.SeatCushion(),
                new SeatParts.BackCushion(), new SeatParts.SeatTrack(), new SeatParts.BackRecliner(),
                new SeatParts.HeadRest(), new SeatParts.HeadRestPosts(), new SeatParts.BenchFrame()), kinds);
    }

    /** Back and ahead along its tracks, more upright and lying back. */
    @ParameterizedTest
    @CsvSource({"0, 0", "-10, 0", "10, 0", "0, -3", "0, 15", "10, 40"})
    void noneInAnotherHoweverItIsSet(final double along, final double back) {
        assertEquals(List.of(), met(seat(lines.slid(along).reclined(back)).pieces()));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.06, 0.6})
    void noneInAnotherHoweverThick(final double thick) {
        final CarSeatWalls walls = new CarSeatWalls().with(new SeatParts.SeatPan(), thick)
                .with(new SeatParts.SeatBackFrame(), thick).with(new SeatParts.SeatTrack(), thick);
        assertEquals(List.of(), met(new CarSeatMade(FRONT, lines, walls).pieces()));
    }

    @Test
    void noneOfTheBenchInAnother() {
        assertEquals(List.of(), met(bench.pieces()));
    }

    /** The rule for head rests, 571.202a: its top 80 cm over the hips along the back, 17 cm wide, no gap over 6. */
    @Test
    void theHeadRestAsHighAndAsWideAsTheRuleWants() {
        final SeatLines seat = lines.seat();
        final Mesh rest = form(" head rest");
        final double top = rest.points().stream().mapToDouble(p -> p.minus(seat.sat()).dot(seat.up())).max()
                .orElseThrow();
        assertTrue(top >= 80, "its top " + top);
        assertTrue(lines.rest().wide() >= 17);
        final double under = rest.points().stream().mapToDouble(p -> p.minus(seat.sat()).dot(seat.up())).min()
                .orElseThrow();
        final double over = form(" back cushion").points().stream().mapToDouble(p -> p.minus(seat.sat())
                .dot(seat.up())).max().orElseThrow();
        assertTrue(under - over > 0 && under - over <= 6, "a gap of " + (under - over));
    }

    /** The rule for seats, 571.207: 373 N m about the hips, borne by the back's sheet and its two sides as one. */
    @Test
    void theBackHoldsWhatTheRuleWants() {
        for (double up = 2; up <= 16; up++) {
            final double most = 37_300 / modulus(up) / 100;
            assertTrue(most < Material.STEEL.yield(), "at " + up + " pulled at " + most);
        }
    }

    /** How stiff the frame is in bending so far up, cubic centimetres: a sheet across, and a side on either end. */
    private double modulus(final double up) {
        final double thick = new CarSeatWalls().of(new SeatParts.SeatBackFrame());
        final double deep = deep(new ReclinerMade(lines.seat(), lines.turn(), new CarSeatWalls()).side(), up);
        final double sheet = lines.seat().back().wide() * thick;
        final double sides = 2 * deep * thick;
        final double middle = sides * deep / 2 / (sheet + sides);
        final double second = sheet * middle * middle + 2 * thick * deep * deep * deep / 12
                + sides * (deep / 2 - middle) * (deep / 2 - middle);
        return second / (deep - middle);
    }

    /** How far ahead a side drawn like this goes so far up. */
    private double deep(final List<Spot> side, final double up) {
        double deepest = 0;
        for (int k = 0; k < side.size(); k++) {
            final Spot a = side.get(k);
            final Spot b = side.get((k + 1) % side.size());
            if (a.u() != b.u() && Math.min(a.u(), b.u()) <= up && up <= Math.max(a.u(), b.u())) {
                deepest = Math.max(deepest, a.v() + (b.v() - a.v()) * (up - a.u()) / (b.u() - a.u()));
            }
        }
        return deepest;
    }

    private CarSeatMade seat(final CarSeatLines of) {
        return new CarSeatMade(FRONT, of, new CarSeatWalls());
    }

    private Mesh form(final String of) {
        return seat(lines).pieces().stream().filter(p -> p.name().equals(FRONT + of)).findFirst().orElseThrow()
                .form();
    }

    private List<String> loose(final List<Piece> pieces, final List<Joint> joints) {
        return joints.parallelStream().map(j -> {
            final double apart = new Apart(form(pieces, j.carrier()), form(pieces, j.carried())).least();
            return apart < GLUE ? "" : String.format(Locale.ROOT, "%s, %s: %.2f", j.carrier(), j.carried(), apart);
        }).filter(s -> !s.isEmpty()).toList();
    }

    private Mesh form(final List<Piece> pieces, final String name) {
        return pieces.stream().filter(p -> p.name().equals(name)).findFirst().orElseThrow().form();
    }

    /** Which are in one another, but for foam moulded round the head rest's posts and their sockets. */
    private List<String> met(final List<Piece> pieces) {
        return pieces.parallelStream().flatMap(a -> pieces.subList(pieces.indexOf(a) + 1, pieces.size()).stream()
                .filter(b -> !moulded(a, b)).filter(b -> new Shared(a.form(), b.form(), FINE).volume() > LEAST)
                .map(b -> a.name() + " in " + b.name())).toList();
    }

    private boolean moulded(final Piece a, final Piece b) {
        final Set<Leaf<?>> both = new HashSet<>(List.of(a.kind(), b.kind()));
        return both.equals(Set.of(new SeatParts.BackCushion(), new SeatParts.HeadRestPosts()))
                || both.equals(Set.of(new SeatParts.HeadRest(), new SeatParts.HeadRestPosts()))
                || both.equals(Set.of(new SeatParts.BackCushion(), new SeatParts.SeatBackFrame()));
    }
}
