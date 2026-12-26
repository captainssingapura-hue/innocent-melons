package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A body's parts, postures and movements, each a tree whose kinds have generic leaves. Every kind that may be told
 * more finely is a branch with its generic, and each tree's root has one, so what is bound to a leaf is always
 * found somewhere: at the leaf, or at the generic of the nearest branch above it that has one. A parade step
 * nobody has said anything of is held as a march, then as a walk, then as any movement at all; and giving the
 * march a way of its own changes nothing for a walk, a run or a quick march that has its own already.
 */
@Tag("slow")
class DefaultsTest {

    private final Taxonomy parts = new BodyParts().tree();
    private final Taxonomy postures = new Postures().tree();
    private final Taxonomy movements = new Movements().tree();
    private final Defaults defaults = new Defaults(movements);

    @Test
    void eachTreeIsAsLargeAsItIsListed() {
        assertEquals(12, parts.leaves().size());
        assertEquals(28, parts.nodes().size());
        assertEquals(16, postures.leaves().size());
        assertEquals(36, postures.nodes().size());
        assertEquals(45, movements.leaves().size());
        assertEquals(93, movements.nodes().size());
        assertEquals("Upside down on its hands, its legs in the air.", postures.meaning(new Postures.OnItsHands()));
        assertEquals("The end of a leg, which bears.", parts.meaning(new BodyParts.Foot()));
    }

    @Test
    void everyRootHasItsGenericNoBranchHasTwoAndEveryKindUnderAGroupHasItsOwn() {
        assertEquals(List.of(), new Existences().ungeneric());
        for (final Taxonomy tree : List.of(parts, postures, movements)) {
            final Defaults of = new Defaults(tree);
            assertTrue(of.generic(tree.root()).isPresent(), tree.name());
            for (final Branch branch : tree.branches()) {
                // a group, straight under the root, only gathers kinds; every kind under one has its generic
                assertEquals(!(branch instanceof L1<?>), of.generic(branch).isPresent(), branch.title());
            }
        }
    }

    @Test
    void whatIsBoundToALeafIsLookedForAtItThenAtEachGenericAboveIt() {
        assertEquals(List.of(new Movements.ParadeStep(), new Movements.GenericMarch(), new Movements.GenericWalk(),
                new Movements.GenericMovement()), defaults.sought(new Movements.ParadeStep()));
        assertEquals(List.of(new Movements.GenericMarch(), new Movements.GenericWalk(),
                new Movements.GenericMovement()), defaults.sought(new Movements.GenericMarch()),
                "a generic is looked for at itself first, and not twice");
        assertEquals(List.of(new Movements.TuckedSomersault(), new Movements.GenericSomersault(),
                new Movements.GenericMovement()), defaults.sought(new Movements.TuckedSomersault()),
                "the whole body's group has no generic of its own and is passed over");
        assertEquals(List.of(new Movements.GenericMovement()), defaults.sought(new Movements.GenericMovement()));
        for (final Leaf<?> leaf : movements.leaves()) {
            assertEquals(new Movements.GenericMovement(), defaults.sought(leaf).getLast(), leaf.title());
        }
    }

    @Test
    void aNewKindIsHeldAsTheGenericAboveItUntilItIsGivenItsOwnAndNothingElseChanges() {
        final Map<Leaf<?>, String> bound = new LinkedHashMap<>();
        assertEquals(Optional.empty(), defaults.found(new Movements.ParadeStep(), bound), "nothing bound at all");
        bound.put(new Movements.GenericMovement(), "reached");
        bound.put(new Movements.GenericWalk(), "walked");
        bound.put(new Movements.QuickMarch(), "quick-marched");
        assertEquals(Optional.of("walked"), defaults.found(new Movements.ParadeStep(), bound));
        assertEquals(Optional.of("walked"), defaults.found(new Movements.GenericSneak(), bound));
        assertEquals(Optional.of("quick-marched"), defaults.found(new Movements.QuickMarch(), bound));
        assertEquals(Optional.of("reached"), defaults.found(new Movements.GenericRun(), bound),
                "a run is no walk: it is held as any movement is");
        assertEquals(Optional.of("reached"), defaults.found(new Movements.GenericHandWalk(), bound));
        // the march is given its own: the parade step takes it, and no other answer changes
        bound.put(new Movements.GenericMarch(), "marched");
        assertEquals(Optional.of("marched"), defaults.found(new Movements.ParadeStep(), bound));
        assertEquals(Optional.of("quick-marched"), defaults.found(new Movements.QuickMarch(), bound));
        assertEquals(Optional.of("walked"), defaults.found(new Movements.GenericWalk(), bound));
        assertEquals(Optional.of("walked"), defaults.found(new Movements.GenericSneak(), bound));
        assertEquals(Optional.of("reached"), defaults.found(new Movements.GenericRun(), bound));
    }

    @Test
    void aTreeWhoseRootHasNoGenericIsSaidToBeWrongAndItsLeavesAreLookedForAlone() {
        assertEquals(1, new Defaults(new Movers().tree()).problems().size(), "the movers have no generic leaves");
        assertFalse(new Defaults(new Movers().tree()).generic(new Movers.Wheeled()).isPresent());
        assertEquals(List.of(new Movers.Wagon()), new Defaults(new Movers().tree()).sought(new Movers.Wagon()),
                "and what is bound to one of their leaves is looked for at that leaf alone");
    }
}
