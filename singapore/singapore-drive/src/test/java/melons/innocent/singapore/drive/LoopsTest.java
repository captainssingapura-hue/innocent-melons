package melons.innocent.singapore.drive;

import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;
import melons.innocent.glm.testdrive.GlmChassis;
import melons.innocent.glm.testdrive.GlmDrive;
import melons.innocent.road.tiles.Roads;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Right round the island, by one expressway after another and back to the first, and round again: the engine's own car
 * driven over each place where one road is left for the next, what is between them being driven elsewhere
 * ({@link DrivenTest}).
 */
class LoopsTest {

    private static final double STEP = 1 / 120.0;
    private static final double KMH = 100 / 3.6;
    private static final double KM = 100_000;
    /** How far before a turn it is begun, and how far after it is ended. */
    private static final double ROUND = 0.45 * KM;

    /** Each begins and ends on the same road. */
    private static final List<List<String>> LOOPS = List.of(
            // round the whole of it: along the south, out to Changi, and back along the middle
            List.of("AYE 2", "MCE 2", "slip 3", "slip 215", "ECP 2", "slip Changi", "ECP 1", "slip 45", "PIE 1",
                    "slip Tuas link", "AYE 2"),
            // the middle: up the Central, over to the Bukit Timah and down
            List.of("CTE 2", "SLE 2", "slip 38", "slip 115", "BKE 2", "slip 102", "PIE 2", "slip 343", "slip 24",
                    "CTE 2"),
            // the east: the Tampines, the Kallang-Paya Lebar and under the bay
            List.of("PIE 1", "TPE 1", "slip 46", "slip 272", "KPE 1", "MCE 1", "AYE 1", "slip Tuas", "AYE 2",
                    "slip 112", "slip 491", "slip 136", "PIE 2", "slip 35", "ECP 2", "slip Changi", "ECP 1",
                    "slip 45", "PIE 1"),
            // the west: the Kranji both ways, down to the bay and back by the south
            List.of("PIE 2", "KJE 2", "slip 4", "BKE 1", "slip Woodlands", "BKE 2", "slip 2", "slip 244", "KJE 1",
                    "PIE 1", "slip Tuas link", "AYE 2", "MCE 2", "slip 3", "slip 7", "MCE 1", "AYE 1",
                    "slip Tuas", "AYE 2", "slip 112", "slip 491", "slip 136", "PIE 2"),
            // down the Central and back up by the bay, the Kallang-Paya Lebar, the Tampines, the Seletar and Woodlands
            List.of("CTE 1", "AYE 1", "slip Tuas", "AYE 2", "MCE 2", "KPE 2", "slip 27", "TPE 1", "SLE 2", "slip 32",
                    "BKE 1", "slip Woodlands", "BKE 2", "slip 109", "slip 129", "SLE 1", "CTE 1"));

    private final Roads roads = new Kept().roads();
    private final GlmChassis chassis = new GlmDrive(false).chassis();

    @Test
    void everyTurnOfEveryLoop() {
        final Set<List<Guide.Leg>> turns = new HashSet<>();
        double far = 0;
        for (final List<String> loop : LOOPS) {
            assertEquals(loop.getFirst(), loop.getLast());
            final List<Guide.Leg> legs = new Way(roads.layout()).along(loop, 0);
            assertTrue(legs.getLast().from() <= legs.getFirst().to(), loop + " comes back too late to go round again");
            far += legs.stream().limit(legs.size() - 1).mapToDouble(leg -> leg.to() - leg.from()).sum();
            for (int k = 1; k < legs.size(); k++) {
                turns.add(turn(legs, k));
            }
        }
        assertTrue(far > 250 * KM, "only " + far / KM + " km of loops");
        assertEquals("", turns.parallelStream().map(this::driven).filter(said -> !said.isEmpty()).sorted()
                .collect(Collectors.joining("\n")));
    }

    /** From a little before the road of {@code legs} that is {@code k}th is come onto to a little after. */
    private List<Guide.Leg> turn(final List<Guide.Leg> legs, final int k) {
        final List<Guide.Leg> turn = new ArrayList<>();
        final Guide.Leg before = legs.get(k - 1);
        turn.add(new Guide.Leg(before.road(), Math.max(before.from(), before.to() - ROUND), before.to()));
        double left = ROUND;
        for (int on = k; on < legs.size() && left > 0; on++) {
            final Guide.Leg after = legs.get(on);
            turn.add(new Guide.Leg(after.road(), after.from(), Math.min(after.to(), after.from() + left)));
            left -= after.to() - after.from();
        }
        return turn;
    }

    /** What is wrong with how the car goes along {@code legs}; nothing, if nothing is. */
    private String driven(final List<Guide.Leg> legs) {
        final Guide guide = new Guide(roads, legs);
        final double[] start = guide.start();
        Lift car = new Lift(-1, chassis.chassis(), new Place(start[0], start[1], start[2] + chassis.ride(), start[3]),
                0, 0, 0, true, true, 0, 0, 0, 0);
        final Underfoot under = new Underfoot(roads);
        Obstacles world = under.at(start[0], start[1]);
        double saidX = start[0];
        double saidZ = start[1];
        double off = 0;
        double over = 0;
        for (int step = 0; step < 120 * 180 && !guide.over(); step++) {
            final Place at = car.place();
            if (Math.hypot(at.x() - saidX, at.z() - saidZ) > 5_000) {
                saidX = at.x();
                saidZ = at.z();
                world = under.at(saidX, saidZ);
            }
            car = car.step(new Controls(car.ahead() < 60 * KMH ? 1 : 0, guide.wheel(at.x(), at.z(), at.yaw(),
                    car.ahead()), 0, 0, true, false, 0, List.of()), STEP, world, List.of());
            off = Math.max(off, guide.off(car.place().x(), car.place().z()));
            over = Math.max(over, Math.abs(car.place().height() - chassis.ride() - roads.row(guide.road(),
                    guide.along()).up()));
        }
        return guide.over() && off < 250 && over < 30 ? "" : String.format(
                "%s to %s: %s at %.0f m of %s, %.1f m off its lane, %.2f m off its surface", legs.getFirst().road(),
                legs.getLast().road(), guide.over() ? "there" : "stopped", guide.along() / 100, guide.road(), off / 100,
                over / 100);
    }
}
