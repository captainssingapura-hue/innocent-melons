package melons.innocent.grounds.stated;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.umbrella.AtWork;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A frozen lake gone about on: its top at 3 m over a level bed, 80 m each way. */
class IceWalkedTest {

    private static final double TICK = 1.0 / 120;
    private static final double LEVEL = 300;
    private static final String ICE = "the ice of lake 1";

    private final Iced lake = new Iced(new SquareLake(20, LEVEL, LEVEL).lying(), 40, false);
    private final InScene setting = new InScene(new Scene());
    private final Standing standing = new Standing(setting, Set.of(), stated -> Map.of());

    /** Where the bot is after {@code script}, set down 10 m from the middle at so many metres. */
    private Spot after(final String script, final double metres) {
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Roaming going = new AtWork(setting, engines, scene -> { }, Map::of).told(new Flying((x, z) -> 0,
                String.format(Locale.ROOT, "-10,-10,0,%.2f", metres), new KeptOut(setting), engines)).roaming(
                new Scripted(script), Optional.empty(), new Skies(new Asked(0)));
        while (!going.over()) {
            going.stepped(TICK);
        }
        return setting.scene().frame(new Path(AtWork.FIGURE)).at();
    }

    @Test
    void theBotStandsOnTheIceAndWalksOverIt() {
        standing.iced(List.of(lake), Optional.empty());
        final Spot landed = after("CONTROL:0.6;:3", 3.2);
        assertEquals(LEVEL, landed.up(), 3, "on the ice: " + landed);
    }

    @Test
    void walkingItStaysOnItsTopFromPieceToPiece() {
        standing.iced(List.of(lake), Optional.empty());
        final Spot walked = after("CONTROL:0.6;:1;W:4", 3.2);
        assertEquals(LEVEL, walked.up(), 3, "still on it: " + walked);
        assertTrue(Math.hypot(walked.across() + 1_000, walked.along() + 1_000) > 400, "and further on: " + walked);
    }

    @Test
    void openWaterBearsNobody() {
        final Spot sunk = after("CONTROL:2;:3", 3.2);
        assertTrue(sunk.up() < 50, "down to the bed: " + sunk);
    }

    @Test
    void noIceComesOverWhoeverIsInTheWaterUntilThatOneIsOut() {
        standing.iced(List.of(lake), Optional.of(new Spot(0, 20, 0)));
        assertFalse(setting.scene().things().containsKey(ICE));
        standing.iced(List.of(lake), Optional.of(new Spot(0, 20, 5_000)));
        assertTrue(setting.scene().things().containsKey(ICE));
        final Scene as = setting.scene();
        standing.iced(List.of(lake), Optional.of(new Spot(0, 400, 0)));
        assertEquals(as, setting.scene(), "and is not put there again");
        standing.iced(List.of(), Optional.empty());
        assertFalse(setting.scene().things().containsKey(ICE), "thawed");
    }

    @Test
    void itIsOfIceOrOfTheSnowOnIt() {
        final Spot spot = new Spot(0, LEVEL, 0);
        assertEquals(Optional.of(new Materials.Ice()), new IceSheet(lake).madeOf(spot));
        assertEquals(Optional.of(new Materials.Snow()), new IceSheet(new Iced(lake.water(), 40, true)).madeOf(spot));
    }

    @Test
    void whoeverIsInAPieceIsBroughtOutUpwardsOrDownwardsAndNeverAside() {
        final Floe floe = new Floe(lake.water().pieces().getFirst().corners(), 60);
        final Spot first = lake.water().pieces().getFirst().corners().getFirst();
        final Form.Off top = floe.off(new Spot(first.across() + 1, LEVEL - 10, first.along() + 1));
        assertEquals(-10, top.far(), 1e-9);
        assertEquals(new Spot(0, 1, 0), top.out());
        final Form.Off low = floe.off(new Spot(first.across() + 1, LEVEL - 55, first.along() + 1));
        assertEquals(-5, low.far(), 1e-9);
        assertEquals(new Spot(0, -1, 0), low.out());
        assertEquals(30, floe.off(new Spot(first.across() + 1, LEVEL + 30, first.along() + 1)).far(), 1e-9);
        assertEquals(5, floe.off(new Spot(first.across() - 3, LEVEL + 4, first.along() + 1)).far(), 1e-9);
    }
}
