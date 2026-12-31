package melons.innocent.demos.leaves;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.kept.KeptLeaves;
import melons.innocent.grounds.leaves.CropsKind;
import melons.innocent.grounds.leaves.Extent;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.Rock;
import melons.innocent.grounds.leaves.TreeTops;
import melons.innocent.grounds.leaves.WoodsKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land's leaves filled: what is known of it is said, and what was known is not lost for want of a file. */
class FillingTest {

    @TempDir
    private Path folder;

    private final NaturalLand land = new NaturalLand();
    private final Points points = new Points(0, 0, 100, 2, 2);
    private final LandLeaves bare = new LandLeaves(new Location(1, 2), new Extent("here", 9, 9), new PlaceCharacter(1,
            1, 1, Rock.UNSAID, WoodsKind.UNSAID, CropsKind.UNSAID)).with(land.ground(), new HeightGrid(points, 0,
                    new Figures(1, 2, 3, 4)));

    @Test
    void whatWasKnownIsNotLostForWantOfAFile() {
        final KeptLeaves kept = new KeptLeaves(folder);
        final Filling filling = new Filling(kept);
        assertEquals("here: location, extent, character, ground", filling.filled(() -> bare));
        final LandLeaves wooded = bare.with(land.trees(), new TreeTops(points, new Figures(1.4f, 2, 3, 4)));
        assertTrue(filling.filled(() -> wooded).endsWith(land.trees().name()));
        final LandLeaves whole = kept.leaves("here");
        assertEquals(1, whole.trees().over().at(0));
        final String refused = assertThrows(IllegalStateException.class, () -> filling.filled(() -> bare)).getMessage();
        assertTrue(refused.contains(land.trees().name()), refused);
        assertEquals(whole, kept.leaves("here"));
    }

    @Test
    void whatIsAsItWasStaysAndWhatCannotBeReadIsMadeAgain() throws IOException {
        final KeptLeaves kept = new KeptLeaves(folder);
        final Filling filling = new Filling(kept);
        filling.filled(() -> bare);
        assertEquals("here: as it was kept", filling.filled(() -> bare));
        Files.writeString(kept.of("here").resolve("land.txt"), "land-leaves 1\n");
        assertTrue(filling.filled(() -> bare).startsWith("here: location"));
        assertEquals(bare, kept.leaves("here"));
    }

    @Test
    void everyLandIsThereOnce() {
        assertEquals(8, new RealLands().all().size());
    }
}
