package melons.innocent.grounds.works;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.touch.Touches;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Clad;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.Conditions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is said of the ground under somebody: a slab of mud, one that says nothing of itself, and none. */
class StoodTest {

    private final Umbrella slab = new Plain(new Bounds(new Spot(-300, -20, -300), new Spot(300, 0, 300)));

    private String said(final Umbrella on, final Spot feet) {
        return said(on, feet, new Conditions.Dry());
    }

    private String said(final Umbrella on, final Spot feet, final Node state) {
        return new Stood(new Scene().changes().rooted("a slab", on, new Frame()).scene(), new Touches().table(),
                state).at(feet);
    }

    @Test
    void whatItIsOfWhichThingThatIsAndHowWellEachHoldsThere() {
        final String said = said(new Clad(slab, any -> Optional.of(new Materials.Mud())), new Spot(0, 1, 0));
        assertTrue(said.startsWith("On mud: a slab\n"), said);
        assertTrue(said.contains("a road tyre 25%, an off-road tyre 40%"), said);
    }

    @Test
    void itHoldsAsTheStateItIsInHasIt() {
        final Umbrella turf = new Clad(slab, any -> Optional.of(new Materials.Turf()));
        assertTrue(said(turf, new Spot(0, 1, 0)).contains("Holds, dry, "));
        assertTrue(said(turf, new Spot(0, 1, 0)).contains("an off-road tyre 88%"));
        final String wet = said(turf, new Spot(0, 1, 0), new Conditions.Wet());
        assertTrue(wet.contains("Holds, wet, ") && wet.contains("an off-road tyre 62%"), wet);
    }

    @Test
    void whatSaysNothingOfItselfHoldsAsConcrete() {
        final String said = said(slab, new Spot(0, 1, 0));
        assertTrue(said.startsWith("On nothing known: a slab\n"), said);
        assertTrue(said.contains("a road tyre 100%"), said);
        assertEquals("On nothing", said(slab, new Spot(0, 900, 0)));
    }
}
