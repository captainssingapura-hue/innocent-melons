package melons.innocent.glm.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.seats.CarSeatLines;
import melons.innocent.extended.seats.CarSeatMade;
import melons.innocent.extended.seats.CarSeatWalls;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The retro saloon's seats: two in front bolted to the floor, a bench behind; clear of the car round them wherever they
 * are slid; and with the room over heads that the original was sold as having, made as much larger as the car is.
 */
@Tag("slow")
class SantanaSeatsTest {

    /** How much larger the car is than the original, and an inch. */
    private static final double LARGER = 1.0608;
    private static final double INCH = 2.54;
    private final Santana car = new Santana();
    private final Assembled built = new Assembly(car.platform(null).platform()).assembled();
    private final SantanaSeats seats = new SantanaSeats(new ShellLines(new SantanaLines(), car.proportions()),
            new CarSeatWalls());
    private final Touching touching = new Touching();

    @Test
    void twoInFrontAndABenchBehindFixedToTheShell() {
        assertEquals(List.of(), built.problems(1e-6));
        assertEquals(20, built.placed().keySet().stream().filter(p -> p.part().group() == Group.SEATS).count());
        final List<Joining> fixed = car.platform(null).platform().connections().stream()
                .filter(c -> c.carrier().name().equals("underbody") && c.carried().group() == Group.SEATS)
                .map(c -> c.joining()).toList();
        assertEquals(List.of(Joining.BOLTED, Joining.BOLTED, Joining.SEATED, Joining.SEATED), fixed);
        final double all = built.placed().keySet().stream().filter(p -> p.part().group() == Group.SEATS)
                .mapToDouble(p -> new Weighing().kilograms(p.part())).sum();
        assertTrue(all > 25 && all < 50, "all of them " + all + " kg");
    }

    /** All but the tracks, that stand on the floor's members. */
    @Test
    void clearOfTheCarRoundThem() {
        final List<PartAt> all = built.placed().keySet().stream().filter(p -> p.side() != Side.LEFT).toList();
        assertEquals(List.of(), all.parallelStream().filter(p -> p.part().group() == Group.SEATS
                        && !p.part().name().endsWith("tracks"))
                .flatMap(p -> met(p.part().name(), p.shape().form(), built.at(p)).stream()).toList());
    }

    /** The front ones at either end of their tracks, the back leaning further back on the way ahead. */
    @ParameterizedTest
    @ValueSource(doubles = {-10, 10})
    void clearWhereverTheyAreSlid(final double along) {
        final CarSeatLines slid = seats.front().slid(along).reclined(Math.max(0, along));
        assertEquals(List.of(), new CarSeatMade("slid", slid, new CarSeatWalls()).pieces().parallelStream()
                .filter(p -> !p.name().endsWith("tracks"))
                .flatMap(p -> met(p.name(), p.form(), new Vec3(0, 0, 0)).stream()).toList());
    }

    /** 38 in in front and 37 behind, from 4 in under the hips up, 8 degrees back from upright. */
    @Test
    void asMuchRoomOverHeadsAsItWasSoldAsHaving() {
        assertEquals(38 * INCH * LARGER, over(seats.front().rested().hip()), 3);
        assertEquals(37 * INCH * LARGER, over(seats.bench().hip().plus(new Vec3(33, 0, 0))), 3);
    }

    private double over(final Vec3 hip) {
        final double turn = Math.toRadians(8);
        final Vec3 way = new Vec3(0, Math.cos(turn), -Math.sin(turn));
        for (double up = 60; up < 120; up++) {
            final Vec3 head = hip.plus(way.times(up));
            final Mesh dot = new Shapes(6).drum(head, head.plus(way), 1);
            if (!met("a head", dot, new Vec3(0, 0, 0)).isEmpty()) {
                return up + 4 * INCH;
            }
        }
        throw new AssertionError("no roof");
    }

    /** What of the car, but for its seats, {@code form} at {@code at} touches. */
    private List<String> met(final String name, final Mesh form, final Vec3 at) {
        return built.placed().keySet().stream().filter(q -> q.part().group() != Group.SEATS && q.side() != Side.LEFT)
                .filter(q -> touching.touch(form, at, q.shape().form(), built.at(q)))
                .map(q -> name + " meets " + q.said()).toList();
    }
}
