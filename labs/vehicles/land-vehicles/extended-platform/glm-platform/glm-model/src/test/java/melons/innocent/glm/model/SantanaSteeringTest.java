package melons.innocent.glm.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.controls.HandWheel;
import melons.innocent.extended.controls.SteeringLines;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.extended.seats.CarSeatLines;
import melons.innocent.extended.seats.CarSeatWalls;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What the retro saloon is steered by: on the left, held by the bulkhead, clear of the car, and where hands are. */
@Tag("slow")
class SantanaSteeringTest {

    private final Santana car = new Santana();
    private final Assembled built = new Assembly(car.platform(null).platform()).assembled();
    private final ShellLines shell = new ShellLines(new SantanaLines(), car.proportions());
    private final SteeringLines lines = new SantanaSteering(shell).figures();
    private final Touching touching = new Touching();

    private List<PartAt> steering() {
        return built.placed().keySet().stream().filter(p -> p.part().is(new ControlParts.SteeringControl())).toList();
    }

    @Test
    void nineOfThemOnTheLeftHeldByTheBulkhead() {
        assertEquals(List.of(), built.problems(1e-6));
        assertEquals(9, steering().size());
        steering().forEach(p -> {
            assertEquals(Side.MIDDLE, p.side(), p.said());
            assertTrue(p.shape().form().points().stream().allMatch(v -> v.x() + built.at(p).x() < 0), p.said());
        });
        assertEquals(List.of("column bracket"), car.platform(null).platform().connections().stream()
                .filter(c -> c.carrier().name().equals("bulkhead")).map(c -> c.carried().name())
                .filter(n -> !n.equals("bonnet")).toList());
    }

    @Test
    void clearOfTheCarRoundIt() {
        final List<PartAt> own = steering();
        assertEquals(List.of(), own.parallelStream().flatMap(p -> built.placed().keySet().stream()
                .filter(q -> !own.contains(q)).filter(q -> touching.touch(p.shape().form(), built.at(p),
                        q.shape().form(), built.at(q))).map(q -> p.said() + " meets " + q.said())).toList());
    }

    /** What turns with the wheel, turned as far as the front wheels go, meets nothing of the car, nor its own case. */
    @Test
    void clearAllTheWayRound() {
        final HandWheel wheel = car.steering();
        final List<PartAt> turning = steering().stream().filter(p -> wheel.turns(p.part())).toList();
        assertEquals(4, turning.size());
        final List<PartAt> still = built.placed().keySet().stream().filter(p -> !turning.contains(p)).toList();
        for (int round = 45; round < 360; round += 45) {
            final Mat4 by = wheel.turned(round / wheel.gears());
            for (final PartAt one : turning) {
                final Mesh form = one.shape().form();
                final Mesh at = new Mesh(form.points().stream().map(v -> moved(by, v.plus(built.at(one)))).toList(),
                        form.facings(), form.corners());
                assertEquals(List.of(), still.parallelStream().filter(q -> touching.touch(at, new Vec3(0, 0, 0),
                        q.shape().form(), built.at(q))).map(PartAt::said).toList(), one.said() + " turned " + round);
            }
        }
    }

    private Vec3 moved(final Mat4 by, final Vec3 point) {
        final Mat4 there = by.times(new Mat4(point));
        return new Vec3(there.at(0, 3), there.at(1, 3), there.at(2, 3));
    }

    /** Over their thighs, a forearm and a hand ahead of their body, and under what they look out over. */
    @Test
    void whereADriversHandsAre() {
        final CarSeatLines seat = new SantanaSeats(shell, new CarSeatWalls()).front();
        final Vec3 hip = seat.rested().hip();
        assertEquals(hip.x(), lines.middle().x(), 1e-9);
        final Vec3 low = lines.at(0, 0, -lines.wheel().round());
        final Vec3 high = lines.at(0, 0, lines.wheel().round());
        assertTrue(low.y() - hip.y() - 9 > 8, "over their thighs by " + (low.y() - hip.y() - 9));
        final double reach = lines.middle().minus(hip.plus(new Vec3(0, 45, -18))).length();
        assertTrue(reach > 40 && reach < 62, "from their shoulders " + reach);
        final Vec3 eyes = seat.eyes();
        final double down = Math.toDegrees(Math.atan2(eyes.y() - high.y(), high.z() - eyes.z()));
        assertTrue(down > 8, "they look over it " + down + " degrees down");
    }
}
