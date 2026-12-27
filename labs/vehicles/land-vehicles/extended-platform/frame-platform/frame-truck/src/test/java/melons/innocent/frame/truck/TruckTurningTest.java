package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.PartAt;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A truck's chassis made, all of it fitting; and what of it turns, every shaft in it the way its crank goes. */
@Tag("slow")
class TruckTurningTest {

    private static final List<Lifted> LEVEL = List.of(new Lifted(0, 0), new Lifted(0, 0), new Lifted(0, 0));

    private final TruckChassis.Made made = new TruckChassis().made();
    private final TruckTurning turning = made.truck().turning();

    @Test
    void allOfItFits() {
        assertEquals(List.of(), made.assembled().problems(1e-6));
        final List<Overlapping.Pair> found = made.overlaps();
        assertEquals(List.of(), found.stream().map(p -> p.one().said() + " in " + p.other().said() + " " + p.volume())
                .toList());
    }

    @Test
    void whatTurnsIsItsOwnAboutItsOwnMiddle() {
        final Map<String, PartAt> parts = made.assembled().placed().keySet().stream()
                .collect(Collectors.toMap(PartAt::said, p -> p));
        for (final Spinning one : turning.spinning()) {
            assertTrue(parts.containsKey(one.part()), one.part());
            final Turns half = new Turns(Map.of(one.shaft(), 0.5 / Math.abs(one.per())));
            final List<Vec3> all = parts.get(one.part()).shape().form().points().stream()
                    .map(p -> p.plus(made.assembled().at(parts.get(one.part())))).toList();
            final Vec3 middle = middle(all);
            assertEquals(0, one.moved(half).of(middle).minus(middle).length(), 4, one.part() + " about its middle");
        }
        assertEquals(turning.spinning().size(), turning.spinning().stream().map(Spinning::part).distinct().count());
        assertTrue(turning.fans(1_000) > 200 && turning.fans(1_000) < 500, "fan " + turning.fans(1_000));
    }

    private Vec3 middle(final List<Vec3> all) {
        final Vec3 low = new Vec3(least(all, 0), least(all, 1), least(all, 2));
        final Vec3 high = new Vec3(-least(all.stream().map(p -> p.times(-1)).toList(), 0),
                -least(all.stream().map(p -> p.times(-1)).toList(), 1),
                -least(all.stream().map(p -> p.times(-1)).toList(), 2));
        return low.plus(high).times(0.5);
    }

    private double least(final List<Vec3> all, final int which) {
        return all.stream().mapToDouble(p -> which == 0 ? p.x() : which == 1 ? p.y() : p.z()).min().orElseThrow();
    }

    /** A little of a turn: the top of each shaft, and of what it is bolted to on each axle, gone to the left. */
    @Test
    void everyShaftTheWayTheCrankGoes() {
        final Turns some = new Turns(Map.of(TruckTurning.SHAFT, 0.01, TruckTurning.CRANK, 0.01));
        final Posture was = turning.shafts(LEVEL, new Turns());
        final Posture now = turning.shafts(LEVEL, some);
        assertEquals(3, now.parts().size());
        for (final String shaft : now.parts().keySet()) {
            final List<Vec3> before = was.parts().get(shaft).form().orElseThrow().points();
            final List<Vec3> after = now.parts().get(shaft).form().orElseThrow().points();
            // its tube is as round as before; of its yokes, the higher a point, the further to the left it goes
            final int[] moved = IntStream.range(0, before.size()).filter(k -> after.get(k).minus(before.get(k))
                    .length() > 1e-6).toArray();
            final double line = Arrays.stream(moved).mapToDouble(k -> before.get(k).y()).average().orElseThrow();
            double with = 0;
            double all = 0;
            for (final int k : moved) {
                final double gone = (after.get(k).x() - before.get(k).x()) * (before.get(k).y() - line);
                with += gone;
                all += Math.abs(gone);
            }
            assertTrue(with < -0.3 * all && all > 1, shaft + " " + with + " of " + all);
        }
        for (final Spinning one : turning.spinning()) {
            if (one.part().endsWith("through shaft") || one.part().endsWith("crank pulley")) {
                final Vec3 top = one.about().at().plus(new Vec3(0, 5, 0));
                assertTrue(one.moved(some).of(top).x() < top.x() - 0.1, one.part());
            }
        }
    }

    /** One wheel up and the other down on both axles at once: the shafts are drawn from flange to flange still. */
    @Test
    void whatIsPosedIsItsOwn() {
        final Posture posed = made.truck().posed(List.of(new Lifted(5, -5), new Lifted(6, -6), new Lifted(-6, 6)));
        final List<String> parts = made.assembled().placed().keySet().stream().map(PartAt::said).toList();
        posed.parts().keySet().forEach(name -> assertTrue(parts.contains(name), name));
        assertTrue(posed.parts().keySet().containsAll(List.of(TruckShafts.MIDSHIP, TruckShafts.MAIN)));
    }
}
