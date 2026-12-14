package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The sub-worlds and the sub-engines, and a pair of them looked for. Each tree is small, every kind with its
 * generic leaf. What is bound to a pair is found from the pair itself outward: a block of flats with a jetpack is
 * served by what is said of buildings with flying where nothing nearer is said; what is said of that very pair is
 * found before it; and a pair nothing is said of, however far out, finds nothing.
 */
class PairingTest {

    private final Taxonomy worlds = new SubWorlds().tree();
    private final Taxonomy engines = new SubEngines().tree();
    private final Pairing pairing = new Pairing(worlds, engines);

    @Test
    void eachTreeIsSmallEveryKindWithItsGenericLeaf() {
        assertEquals(6, worlds.leaves().size());
        assertEquals(15, worlds.nodes().size());
        assertEquals(5, engines.leaves().size());
        assertEquals(11, engines.nodes().size());
        assertEquals(List.of(), new Defaults(worlds).problems());
        assertEquals(List.of(), new Defaults(engines).problems());
        assertEquals("A building: walls, floors and a roof, with openings to go in and out by.",
                worlds.meaning(new SubWorlds.Building()));
    }

    @Test
    void aPairIsLookedForFromItselfOutwardTheSubWorldWeighingMore() {
        assertEquals(List.of(
                new Pairing.Pair(new SubWorlds.BlockOfFlats(), new SubEngines.Jetpack()),
                new Pairing.Pair(new SubWorlds.BlockOfFlats(), new SubEngines.GenericFlying()),
                new Pairing.Pair(new SubWorlds.BlockOfFlats(), new SubEngines.GenericSubEngine()),
                new Pairing.Pair(new SubWorlds.GenericBuilding(), new SubEngines.Jetpack()),
                new Pairing.Pair(new SubWorlds.GenericBuilding(), new SubEngines.GenericFlying()),
                new Pairing.Pair(new SubWorlds.GenericBuilding(), new SubEngines.GenericSubEngine()),
                new Pairing.Pair(new SubWorlds.GenericSubWorld(), new SubEngines.Jetpack()),
                new Pairing.Pair(new SubWorlds.GenericSubWorld(), new SubEngines.GenericFlying()),
                new Pairing.Pair(new SubWorlds.GenericSubWorld(), new SubEngines.GenericSubEngine())),
                pairing.sought(new SubWorlds.BlockOfFlats(), new SubEngines.Jetpack()));
    }

    @Test
    void whatIsSaidOfAKindInGeneralServesUntilTheVeryPairIsSaid() {
        final Pairing.Pair general = new Pairing.Pair(new SubWorlds.GenericBuilding(), new SubEngines.GenericFlying());
        final Pairing.Pair very = new Pairing.Pair(new SubWorlds.BlockOfFlats(), new SubEngines.Jetpack());
        assertEquals(Optional.of("through its openings"), pairing.found(new SubWorlds.BlockOfFlats(),
                new SubEngines.Jetpack(), Map.of(general, "through its openings")));
        assertEquals(Optional.of("this very pair"), pairing.found(new SubWorlds.BlockOfFlats(),
                new SubEngines.Jetpack(), Map.of(general, "through its openings", very, "this very pair")));
        assertEquals(Optional.empty(), pairing.found(new SubWorlds.GenericElevatedRoad(),
                new SubEngines.Jetpack(), Map.of(general, "through its openings")),
                "nothing is said of an elevated road, so whoever asks falls back on its plain blocks");
        assertEquals(Optional.empty(), pairing.found(new SubWorlds.BlockOfFlats(),
                new SubEngines.GenericWalking(), Map.of(general, "through its openings")),
                "and what is said of flying serves no walking");
    }
}
