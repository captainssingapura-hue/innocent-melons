package melons.innocent.grounds.walk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import melons.innocent.building.mocks.Housing;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Housed;
import org.junit.jupiter.api.Test;

/** The stand-in houses of a land as things met: on level ground, gone about on foot with no window. */
class HousesMetTest {

    /** Keys held for so many steps. */
    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W"), List.of(), 0, 0, false, 0, 0, false);
        }

        @Override
        public boolean over(final long taken) {
            return taken >= steps;
        }

        @Override
        public long length() {
            return steps;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /** Where a figure ends that runs ahead for five seconds from {@code along}, {@code house} being there. */
    private Vec3 run(final Housed house, final double along) {
        final InScene setting = new InScene(new Scene().changes().rooted(HousesInScene.NAME, new HousesInScene(List.of(
                house)), new Frame()).scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(0, 2, along);
        engines.sent(start, 0);
        final Flown flown = new Flown(new Ahead(600), Optional.empty(), Optional.empty(), new Underneath(setting, -1e5),
                new Bot(), new Aloft(start, 0, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        return flown.shown(1).feet();
    }

    @Test
    void aFigureRunningAtAHouseIsStoppedAtItsWallHoweverItIsTurnedAndSized() {
        final Vec3 square = run(new Housed(new Spot(0, 0, 0), 0, 1, Housing.COTTAGE), -1_500);
        assertTrue(square.z() < -500 && square.z() > -580, "at its gable: " + square);
        final Vec3 turned = run(new Housed(new Spot(0, 0, 0), 90, 1, Housing.COTTAGE), -1_500);
        assertTrue(turned.z() < -350 && turned.z() > -430, "at its long wall: " + turned);
        final Vec3 larger = run(new Housed(new Spot(0, 0, 0), 0, 1.4, Housing.COTTAGE), -1_500);
        assertTrue(larger.z() < -700 && larger.z() > -780, "a larger one's gable is nearer: " + larger);
    }

    @Test
    void ofManyHousesOnlyThoseAskedAboutAreFound() {
        final List<Housed> row = IntStream.range(0, 500).mapToObj(one -> new Housed(new Spot(3_000 * one, 0, 0), 30, 1,
                Housing.values()[one % Housing.values().length])).toList();
        final Umbrella houses = new HousesInScene(row);
        final Spot at = row.get(77).foot();
        final List<String> found = houses.parts(new Bounds(at, 200));
        assertEquals(1, found.size());
        assertEquals(at, houses.part(found.getFirst()).stands().at());
    }
}
