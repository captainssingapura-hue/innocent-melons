package melons.innocent.building.scenes;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.testkit.umbrella.Stand;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A block of flats of twenty storeys gone about with no window, as on the bench, by the bot and by the robot dog: in
 * under it from the street, up its stair from storey to storey, and at a flat's front door, which is opened and gone in
 * at.
 */
@Tag("slow")
class BlockWalkedTest {

    /** Where the lobby is crossed, the stair's two flights, and its half landing, in the block's own frame. */
    private static final double LOBBY = 330;
    private static final double UP = 196;
    private static final double BACK = 349;
    private static final double LANDING = -150;

    /** Steps that walk a figure from spot to spot over the ground, and work what is at hand at some of them. */
    private static final class Along implements Source {

        private final Frame stands;
        private final List<Spot> spots;
        private final Set<Integer> worked;
        private Spot feet;
        private double yaw;
        private int next = 1;
        private int waits;

        Along(final Frame stands, final List<Spot> spots, final Set<Integer> worked, final double yaw) {
            this.stands = stands;
            this.spots = spots;
            this.worked = worked;
            this.feet = stands.outward(spots.getFirst());
            this.yaw = yaw;
        }

        private double toward(final Spot spot) {
            final Spot way = stands.outward(spot).minus(feet);
            return Math.toDegrees(Math.atan2(way.across(), way.along()));
        }

        @Override
        public Step step(final long step, final int left) {
            if (step < 90) {
                return new Step(Set.of("CONTROL"), step == 0 ? List.of("F") : List.of(), 0, 0, false, 0, 0, step == 0);
            }
            if (waits > 0) {
                waits--;
                return new Step();
            }
            if (next < spots.size()) {
                final Spot to = stands.outward(spots.get(next)).minus(feet);
                if (Math.hypot(to.across(), to.along()) < 15) {
                    next++;
                    if (worked.contains(next - 1)) {
                        waits = 180;
                        return new Step(Set.of(), List.of("T"), 0, 0, false, 0, 0, false);
                    }
                }
            }
            if (next >= spots.size()) {
                return new Step();
            }
            final double off = ((toward(spots.get(next)) - yaw) % 360 + 540) % 360 - 180;
            final double turn = Math.clamp(off, -4, 4);
            yaw += turn;
            return new Step(Math.abs(off) > 20 ? Set.of("SHIFT") : Set.of("W", "SHIFT"), List.of(), turn, 0, false, 0,
                    0, false);
        }

        @Override
        public boolean over(final long taken) {
            return next >= spots.size();
        }

        @Override
        public long length() {
            return 0;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /**
     * Gone by {@code spots} of the block's own frame, working what is at hand at {@code worked}; where it ends there.
     */
    private Spot gone(final Frame stands, final int figure, final List<Spot> spots, final Set<Integer> worked) {
        final Stand stand = new Stand(new BuildingScenes().subjects().getLast());
        stand.standing(stands);
        final InScene setting = new InScene(stand.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Spot begun = stands.outward(spots.getFirst());
        final Spot way = stands.outward(spots.get(1)).minus(begun);
        final double yaw = Math.toDegrees(Math.atan2(way.across(), way.along()));
        final Along along = new Along(stands, spots, worked, yaw);
        final Roaming going = new AtWork(stand, setting, engines).told(new Flying((x, z) -> 0,
                String.format(Locale.ENGLISH, "%.6f,%.6f,%.6f,0.3", begun.across() / 100, begun.along() / 100, yaw),
                new KeptOut(setting), engines)).roaming(along, Optional.empty(), new Skies(new Asked(0)));
        final long began = System.nanoTime();
        int steps = 0;
        double most = 0;
        while (!going.over() && steps < 120 * 240) {
            final long one = System.nanoTime();
            going.stepped(1.0 / 120);
            most = steps > 600 ? Math.max(most, (System.nanoTime() - one) / 1e3) : 0;
            along.feet = going.motion().orElseThrow().at();
            along.yaw = going.yaw(1);
            steps++;
        }
        final Spot ended = stands.inward(along.feet);
        System.out.printf("BLOCK %s by %d of %d spots, %.0f s, to %s in %s, %d open, %.0f us a step, %.0f at most: %s%n",
                figure == 0 ? "the bot" : "the dog", along.next, spots.size(), steps / 120.0, ended,
                stand.scene().space(along.feet.plus(new Spot(0, 50, 0))), stand.scene().stated().size(),
                (System.nanoTime() - began) / 1e3 / steps, most, engines.said().replace('\n', '|'));
        assertEquals(spots.size(), along.next, "it came to every spot, and is at " + ended);
        return ended;
    }

    /** From the street under the block and up so many storeys, by its stair. */
    private List<Spot> up(final int storeys) {
        final List<Spot> spots = new ArrayList<>(List.of(new Spot(2_400, 0, -295), new Spot(LOBBY, 0, -295)));
        for (int storey = 0; storey < storeys; storey++) {
            spots.addAll(List.of(new Spot(LOBBY, 0, UP), new Spot(LANDING, 0, UP), new Spot(LANDING, 0, BACK),
                    new Spot(LOBBY - 40, 0, BACK)));
        }
        return spots;
    }

    @Test
    void fromTheStreetUpItsStairAndInAtAFlatsDoor() {
        for (final Frame stands : List.of(new Frame(), new Frame(new Spot(700, 0, -300), 30))) {
            for (int figure = 0; figure < 2; figure++) {
                final List<Spot> spots = up(1);
                spots.add(new Spot(LOBBY, 0, 260));
                spots.add(new Spot(295, 0, 365));
                final int door = spots.size() - 1;
                spots.add(new Spot(295, 0, 900));
                final Spot in = gone(stands, figure, spots, Set.of(door));
                assertEquals(360, in.up(), 0.5, "on the first storey of flats: " + in);
            }
        }
    }

    @Test
    void upTenStoreys() {
        for (int figure = 0; figure < 2; figure++) {
            final Spot high = gone(new Frame(), figure, up(10), Set.of());
            assertEquals(360 + 9 * 280, high.up(), 0.5, "ten storeys up: " + high);
        }
    }
}
