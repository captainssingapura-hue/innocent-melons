package melons.innocent.core.moving;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A lift of a plate and nothing else, moved by a motion that only counts: who rides, what is in the way, what it is
 * told.
 */
class MachineryTest {

    private static final Path PLATE = new Path("the lift", "plate");
    private final Body somebody = new Body(List.of(box(-30, 30, 0, 180, -30, 30)), 80);
    private final Riders riders = new Riders();
    private final List<Felt> felt = new ArrayList<>();
    /** Up five centimetres a tick, to a metre and a half, unless it is barred. */
    private final Machinery machinery = new Machinery(Map.of("the lift", (before, is, seconds) -> {
        felt.add(is);
        final double now = before.map(state -> state.pose().of("plate")).orElse(0.0);
        return new Pose(Map.of("plate", is.barred().contains("plate") ? now : Math.min(150, now + 5)));
    }));

    private static Bounds box(final double left, final double right, final double low, final double high,
                              final double back, final double front) {
        return new Bounds(new Spot(left, low, back), new Spot(right, high, front));
    }

    private Scene lift() {
        return new Scene().changes().rooted("the lift", new Jointed(Map.of("plate", new Umbrella.Fitted(new Frame(),
                new Plain(box(-100, 100, 0, 10, -100, 100)))), Map.of("plate",
                new Freedom.Slides(new Spot(0, 1, 0), 0, 150))), new Frame(new Spot(500, 0, 0), 90)).scene();
    }

    private Scene ticked(final Scene scene, final int ticks) {
        Scene now = scene;
        for (int tick = 0; tick < ticks; tick++) {
            now = machinery.ticked(now, 1);
        }
        return now;
    }

    private Scene stood(final Scene scene, final String name, final double across, final double up,
                        final Optional<Path> on) {
        return riders.stood(scene, name, somebody, new Frame(new Spot(across, up, 0), 30), on);
    }

    @Test
    void whoeverIsAttachedToItGoesAlongAndItIsToldTheirWeightAndNoMore() {
        final Scene on = stood(lift(), "a rider", 520, 10, Optional.of(PLATE));
        final Scene now = ticked(on, 4);
        assertEquals(0, now.frame(new Path("a rider")).at().minus(new Spot(520, 30, 0)).length(), 1e-9);
        assertEquals(new Felt(java.util.Set.of(), Map.of("plate", 80.0)), felt.getLast());
        final Carried carried = riders.carried(on, now, "a rider").orElseThrow();
        assertEquals(20, carried.spot(new Spot(0, 0, 0)).up(), 1e-9);
        assertEquals(0, carried.degrees(), 1e-9);
        // off it again, and standing beside it, it goes without them
        final Scene off = ticked(stood(now, "a rider", 900, 0, Optional.empty()), 4);
        assertEquals(0, off.frame(new Path("a rider")).at().up(), 1e-9);
    }

    @Test
    void aRiderIsNotTakenIntoACeilingNorIsAnybodyLiftedFromUnderneath() {
        final Scene roofed = lift().changes().rooted("the roof", new Plain(box(400, 600, 260, 270, -100, 100)),
                new Frame()).scene();
        final Scene taken = ticked(stood(roofed, "a rider", 500, 10, Optional.of(PLATE)), 60);
        final double head = taken.frame(new Path("a rider")).at().up() + 180;
        assertTrue(head > 250 && head <= 260.02, "under the roof: " + head);
        // alone it goes on up, as far as it can
        assertEquals(150, ticked(roofed, 60).frame(PLATE).at().up(), 1e-9);
    }

    @Test
    void onceNothingMovesItIsTheVerySameScene() {
        final Scene up = ticked(lift(), 60);
        assertSame(up, machinery.ticked(up, 1));
    }
}
