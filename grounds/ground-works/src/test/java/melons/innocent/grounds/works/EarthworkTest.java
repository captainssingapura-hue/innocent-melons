package melons.innocent.grounds.works;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A groundwork filled as an earthwork is the piers it would be alone, with earth round them in a wall of stone: its
 * piers still reach the solid layer under everything the building bears on; it reaches an apron's width beyond the
 * building every way, and the land is cut for all of it; it is solid throughout; and what is seen of it is four
 * walls of stone and the earth they hold.
 */
class EarthworkTest {

    private final Shown shown = new Shown(new Rim().sited());
    private final Sited piers = shown.sited().get(0);
    private final Sited earth = shown.sited().get(3);

    @Test
    void itsPiersAreThosePiersAloneWouldBeAndStillReachTheSolidLayerUnderAllThatBears() {
        final Sited.Plot plot = earth.plots().getFirst();
        assertEquals("earth in a stone wall, piers within", shown.names().get(3));
        assertEquals(piers.anchors(piers.plots().getFirst()).piers(), earth.anchors(plot).piers());
        assertEquals(List.of(), new Borne(earth.bears(plot), earth.anchors(plot), earth.relief(), plot.site())
                .problems());
    }

    @Test
    void itReachesAnApronBeyondTheBuildingEveryWayAndTheLandIsCutForAllOfIt() {
        final Sited.Plot plot = earth.plots().getFirst();
        final Bounds alone = piers.block(piers.plots().getFirst());
        final Bounds walled = earth.block(plot);
        assertEquals(alone.least().across() - 150, walled.least().across(), 1e-6);
        assertEquals(alone.most().along() + 150, walled.most().along(), 1e-6);
        assertEquals(0, walled.most().up(), 1e-6, "its top is the building's foot");
        // on the apron, beyond the building's own side, the land is no higher than the earthwork's top
        final double beside = plot.site().across() + alone.most().across() + 100;
        assertTrue(earth.relief().high(beside, plot.site().along()) <= plot.site().foot() + 1e-6);
    }

    @Test
    void itIsSolidThroughoutAndSeenAsFourWallsOfStoneAndTheEarthTheyHold() {
        final Sited.Plot plot = earth.plots().getFirst();
        assertEquals(List.of(earth.block(plot)), earth.solid(plot));
        final List<Panel> seen = earth.faces(plot).panels();
        assertEquals(5, seen.size());
        assertEquals(4, seen.stream().filter(one -> one.cover().material().equals(new Materials.DressedStone()))
                .count());
        assertEquals(1, seen.stream().filter(one -> one.cover().material().equals(new Materials.Topsoil())).count());
    }
}
