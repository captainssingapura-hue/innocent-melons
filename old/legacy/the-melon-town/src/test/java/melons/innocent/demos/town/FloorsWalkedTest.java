package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The town's figure on a block of flats' floors, flown and walked with no window. Landed on the ground and walked
 * north, it goes onto the block's ground floor between its columns and out the far side onto the ground again. Made
 * small enough to pass over a parapet, flown onto an access balcony and sunk, it lands on that storey's floor and
 * walks along it. And sunk from over the block, it lands on its roof and walks there.
 */
@Tag("slow")
class FloorsWalkedTest {

    private final Town town = new Town(new Flats());

    /** Every surface the figure was on, in turn, flown as {@code script} says from {@code first}. */
    private List<String> walked(final InScene setting, final Aloft first, final String script) {
        final SurfaceWalk walking = new SurfaceWalk(setting);
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), first, new KeptOut(setting), walking);
        final List<String> on = new ArrayList<>();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
            final String now = switch (walking.doing()) {
                case ON_ITS_JETS -> "its jets";
                case FALLING -> "the air";
                case CLIMBING -> "climbing";
                case ON_ITS_FEET -> on(walking.said());
            };
            if (on.isEmpty() || !on.getLast().equals(now)) {
                on.add(now);
            }
        }
        on.add(String.format(java.util.Locale.ENGLISH, "ending at %.1f, %.1f, %.1f m",
                flown.shown(1).feet().x() / 100, flown.shown(1).feet().y() / 100, flown.shown(1).feet().z() / 100));
        System.out.println("WALKED " + on);
        return on;
    }

    /** What the engine says the figure is on: its name, before how high it is. */
    private String on(final String said) {
        return said.replaceFirst("(?s)^The one flown is on its feet on (.*?), -?[0-9.]+ cm high.*", "$1");
    }

    private InScene setting() {
        return new InScene(new TownScene(town).scene());
    }

    /** Which of what it was on is the first whose name begins so; less than nothing, where none does. */
    private int first(final List<String> on, final String begins) {
        return on.indexOf(on.stream().filter(name -> name.startsWith(begins)).findFirst().orElse("nothing"));
    }

    @Test
    void walkedNorthItGoesOntoTheBlocksGroundFloorBetweenItsColumnsAndOutTheFarSide() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(5_300, 200, -44_200), 0, 3),
                ":0.3;CONTROL:1.2;W:6;:0.3");
        final int under = first(on, "block 45 / ground floor");
        assertTrue(under > 0, "onto the block's ground floor: " + on);
        assertTrue(on.subList(under, on.size()).contains("the ground"), "and out the far side: " + on);
    }

    @Test
    void madeSmallAndFlownOntoAnAccessBalconyItLandsOnThatStoreysFloorAndWalksAlongIt() {
        final InScene setting = new InScene(new TownScene(town).scene());
        setting.sized(0.4);
        final List<String> on = walked(setting, new Aloft(new Vec3(5_300, 1_320, -47_000), 0, 3),
                ":0.3;W:9;S:0.15;:0.3;CONTROL:1.5;D:2;:0.3");
        assertTrue(on.stream().anyMatch(name -> name.startsWith("block 45 / floor ")), "on a storey's floor: "
                + on);
    }

    @Test
    void sunkFromOverTheBlockItLandsOnItsRoofAndWalksThere() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(5_300, 5_000, -42_500), 0, 3),
                ":0.3;CONTROL:6;W:1;:0.3");
        assertTrue(first(on, "block 45 / roof") > 0, "on the roof: " + on);
    }

    @Test
    void walkedOffTheRoofsEdgeItFallsAndComesDownOnTheGround() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(5_300, 5_000, -42_500), 0, 3),
                ":0.3;CONTROL:6;W:6;:4");
        final int roof = first(on, "block 45 / roof");
        assertTrue(roof > 0, "on the roof first: " + on);
        assertTrue(on.subList(roof, on.size()).contains("the air"),
                "then off it, on nothing: " + on);
        assertTrue(on.get(on.size() - 2).equals("the ground") || on.get(on.size() - 2).startsWith("street"),
                "and down on the ground at last: " + on);
    }

    @Test
    void onItsFeetSpaceJumpsAndItComesDownAgainAndFTurnsItsJetsOnAndOffToFall() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(5_300, 200, -46_200), 0, 3),
                ":0.3;CONTROL:1.2;SPACE:0.8;:1.5;F;SPACE:1;F;:2");
        assertTrue(on.toString().startsWith("[its jets, the ground, the air, the ground, "
                + "its jets, the air, the ground"),
                "landed; jumped and down; jets on and up, off and fallen: " + on);
    }

    @Test
    void onTheViaductWalkedIntoItsParapetItClimbsOntoItAndOnOverTheSideFallsToTheGround() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(300, 1_000, 0), 90, 3),
                ":0.3;CONTROL:2;W:6;:3");
        final int deck = first(on, "elevated road 1 / ");
        assertTrue(deck > 0, "landed on the deck: " + on);
        final int climbing = on.indexOf("climbing");
        assertTrue(climbing > deck, "held by the parapet, it climbs: " + on);
        assertTrue(on.get(climbing + 1).startsWith("elevated road 1 / parapet"), "onto its top: " + on);
        assertTrue(on.subList(climbing, on.size()).contains("the ground"),
                "and over the side, down on the ground: " + on);
    }

    @Test
    void climbedOntoTheParapetAndSteppedBackOffItComesDownOnTheDeckAndIsNotLeftHangingByItsShoulder() {
        final List<String> on = walked(setting(), new Aloft(new Vec3(300, 1_000, 0), 90, 3),
                ":0.3;CONTROL:2;W:1.2;:1.5;SHIFT+S:1.2;:2");
        final int top = first(on, "elevated road 1 / parapet");
        assertTrue(top > 0, "climbed onto the parapet: " + on);
        assertTrue(on.get(on.size() - 2).matches("elevated road 1 / (lane|shoulder|.* line) .*"),
                "and back down on the deck: " + on);
    }
}
