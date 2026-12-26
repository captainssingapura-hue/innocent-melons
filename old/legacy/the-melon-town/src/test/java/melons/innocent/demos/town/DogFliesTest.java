package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Doing;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The robot dog flown about the town with no window, landed on what is in it, and walked on from there. */
@Tag("slow")
class DogFliesTest {

    private static final int DOG = 1;
    private final Town town = new Town(new Flats());

    /** What it was doing, in turn, and where it came to. */
    private record Came(List<Doing> did, Vec3 feet) {
    }

    private Came flown(final double size, final Vec3 from, final double yaw, final String script) {
        final InScene setting = new InScene(new TownScene(town).scene());
        setting.sized(size);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(DOG);
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), new Aloft(from, yaw, 3), new KeptOut(setting), engines);
        final List<Doing> did = new ArrayList<>();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
            if (did.isEmpty() || did.getLast() != engines.doing()) {
                did.add(engines.doing());
            }
        }
        System.out.println("DOG " + did + " " + flown.shown(1).feet() + " " + engines.said().lines().findFirst()
                .orElse(""));
        return new Came(did, flown.shown(1).feet());
    }

    @Test
    void chosenInTheAirItFliesAndLandsOnARoofAndWalksThere() {
        final Came came = flown(1, new Vec3(5_300, 5_000, -42_500), 0, ":0.3;CONTROL:9;:0.8;W:0.5;:0.5");
        assertEquals(List.of(Doing.ON_ITS_JETS, Doing.ON_ITS_FEET), came.did());
        assertTrue(came.feet().y() > 4_000, "on the roof: " + came);
        assertTrue(came.feet().z() > -42_400, "and it walked: " + came);
    }

    @Test
    void walkedOffTheRoofItCatchesItselfBeforeTheGround() {
        final Came came = flown(1, new Vec3(5_300, 5_000, -42_500), 0, ":0.3;CONTROL:9;:0.8;W:10;:0.5");
        assertTrue(came.did().contains(Doing.FALLING), "off it: " + came);
        final Came caught = flown(1, new Vec3(5_300, 5_000, -38_000), 0, ":0.3;F;:0.9;F;:3");
        assertEquals(List.of(Doing.ON_ITS_JETS, Doing.FALLING, Doing.ON_ITS_JETS), caught.did());
        assertTrue(caught.feet().y() > 1_500, "caught: " + caught);
    }

    @Test
    void itLandsOnTheElevatedRoadASpiralRampAndTheGround() {
        final Came road = flown(1, new Vec3(300, 1_300, 0), 0, ":0.3;CONTROL:5;:0.8;W:1;:0.3");
        assertEquals(Doing.ON_ITS_FEET, road.did().getLast());
        assertTrue(road.feet().y() > 700, "on the deck: " + road);
        final Came ground = flown(1, new Vec3(5_300, 500, -46_200), 0, ":0.3;CONTROL:4;:0.8;W:1;:0.3;F;:3;SPACE:1");
        assertEquals(List.of(Doing.ON_ITS_JETS, Doing.ON_ITS_FEET, Doing.ON_ITS_JETS), ground.did());
        assertTrue(ground.feet().y() > 300, "and up again: " + ground);
        final Came spiral = flown(0.7, new Vec3(-6_600, 1_300, -30_000), 0, ":0.3;CONTROL:6;:0.8");
        assertEquals(Doing.ON_ITS_FEET, spiral.did().getLast());
        assertEquals(1_063, spiral.feet().y(), 5, "on the spiral's upper turn: " + spiral);
    }

    @Test
    void madeSmallItLandsOnAnAccessBalcony() {
        final Came came = flown(0.4, new Vec3(5_300, 1_320, -47_000), 0, ":0.3;W:6;S:0.6;:0.5;CONTROL:4;:0.8");
        assertEquals(Doing.ON_ITS_FEET, came.did().getLast());
        assertEquals(1_202, came.feet().y(), 1, "on that storey's floor");
    }

    @Test
    void theSameKeysAgainGiveTheSameFlight() {
        final String script = ":0.3;W@90:2;SPACE+D:1;W:3;CONTROL:2";
        final Vec3 from = new Vec3(5_300, 900, -47_500);
        assertEquals(flown(1, from, 0, script), flown(1, from, 0, script));
    }
}
