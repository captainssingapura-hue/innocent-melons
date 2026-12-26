package melons.innocent.grounds.roofs;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Surface;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A garden installed on a tower's roof and a full football pitch on a lower one's, with no window: the garden tower
 * stands 60 m to the left and 90 m ahead, its roof 47.4 m up; the pitch tower 60 m to the right, its roof 16.2 m up.
 */
@Tag("slow")
class RoofsTest {

    private final Roofs roofs = new Roofs();

    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W", "SHIFT"), List.of(), 0, 0, false, 0, 0, false);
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

    private Vec3 walked(final Scene scene, final Vec3 start, final double seconds, final boolean dog) {
        final InScene setting = new InScene(scene);
        final Engines engines = new Engines(setting, List.of(dog ? new FourWalk(setting) : new SurfaceWalk(setting)));
        engines.sent(start, 0);
        final Flown flown = new Flown(new Ahead((int) (120 * seconds)), Optional.empty(), Optional.empty(),
                (x, z) -> 0, new Bot(), new Aloft(start, 0, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        return flown.shown(1).feet();
    }

    @Test
    void eachFixtureIsInstalledOnItsRoofAttachedToItsTowerAndStandingOnItsFloor() {
        final Scene scene = roofs.scene();
        assertEquals(Set.of("the garden tower", "the pitch tower"), scene.roots(),
                "the towers alone stand in the world");
        assertEquals(new Path("the garden tower"), scene.thing(Roofs.GARDEN).attached().parent().orElseThrow());
        assertEquals(new Path("the pitch tower"), scene.thing(Roofs.PITCH).attached().parent().orElseThrow());
        // the garden's soil is 3.5 m deep on a floor of 30 cm, so its ground's level is 3.8 m over the roof
        assertEquals(new Spot(-6_000, 4_740 + 380, 9_000), scene.frame(new Path(Roofs.GARDEN)).at());
        assertEquals(new Spot(6_000, 1_620 + 170, 9_000), scene.frame(new Path(Roofs.PITCH)).at());
    }

    @Test
    void whatDoesNotFitARoofIsRefusedInWordsBeforeAnythingIsSetDown() {
        final Install wrong = roofs.install(1, 0);
        assertEquals(List.of("the roof pitch is 76.5 m by 113.5 m and 1.7 m high, and the garden tower has room for"
                + " 43.8 m by 63.8 m and 30.0 m high"), wrong.problems(0, 0));
        assertThrows(IllegalArgumentException.class, () -> wrong.into(roofs.towers().scene(), 0, 0));
        assertEquals(List.of(), roofs.install(1, 1).problems(0, 0), "on the broad tower it fits");
        assertEquals(List.of(), roofs.install(0, 0).problems(0, 0));
        assertEquals(List.of("the roof garden would stand out of the room on the garden tower, set down 3.0 m across"
                + " and 0.0 m along"), roofs.install(0, 0).problems(300, 0));
        assertEquals(List.of(), roofs.install(0, 1).problems(-1_500, 2_000), "and the garden fits the broad roof too");
    }

    @Test
    void theGardenOnARoofIsTheGardenOfTheGroundWalkedAsItIsFortySevenMetresUp() {
        final Scene scene = roofs.scene();
        final melons.innocent.grounds.walk.Laid.Stood garden = roofs.fixtures().stood().get(0);
        final Surface top = roofs.fixtures().pieces(garden).all().getFirst().top().getFirst();
        final Spot at = scene.frame(new Path(Roofs.GARDEN)).at();
        for (final boolean dog : new boolean[] {false, true}) {
            double highest = 0;
            for (final double seconds : new double[] {1, 3, 5}) {
                final Vec3 feet = walked(scene, new Vec3(at.across() - 1_300, at.up() + 2, at.along() + 300), seconds,
                        dog);
                assertEquals(at.up() + top.high(feet.x() - at.across(), feet.z() - at.along()), feet.y(), dog ? 60 : 6,
                        (dog ? "the dog" : "the bot") + " is on its ground at " + feet);
                highest = Math.max(highest, feet.y() - at.up());
            }
            assertTrue(highest > 50, "over the shoulder of its hill: " + highest);
        }
    }

    @Test
    void theFullPitchOnTheLowTowerIsWalkedOnItsGrassAndOffItsEndOntoTheRoofAndOffTheRoof() {
        final Scene scene = roofs.scene();
        final Spot at = scene.frame(new Path(Roofs.PITCH)).at();
        final Vec3 on = walked(scene, new Vec3(at.across() + 1_500, at.up() + 2, at.along() - 2_000), 6, false);
        assertEquals(at.up(), on.y(), 0.6, "on its grass, " + on);
        // over its end it steps down onto the roof, and a moment later it is on the roof and off the grass
        final Vec3 down = walked(scene, new Vec3(at.across() + 1_500, at.up() + 2, at.along() + 5_500), 1.5, false);
        assertEquals(1_620, down.y(), 1, "on the roof beyond its end: " + down);
        // the roof has a coping and no parapet, so walking on takes it off the roof's edge and down to the ground
        final Vec3 off = walked(scene, new Vec3(at.across() + 1_500, at.up() + 2, at.along() + 5_500), 8, false);
        assertEquals(0, off.y(), 1, "on the ground: " + off);
        assertTrue(off.z() > at.along() + 6_000, "past the tower's far face");
    }

    @Test
    void bothAreDrawnEachByItsOwnMeshWhereTheSceneSaysItStands() {
        final Scene scene = roofs.scene();
        try (Card card = new Card(); Place place = new RoofsPlace(card, new Laid(), roofs, () -> scene,
                Optional.empty())) {
            System.out.println(place.said());
            assertTrue(place.said().contains("the roof garden on the garden tower, the roof pitch on the pitch tower"),
                    place.said());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
