package melons.innocent.building.generic;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.spec.Finish;
import com.example.fxsuite.building.spec.PointBlockSpec;
import com.example.fxsuite.building.spec.SlabBlockSpec;
import com.example.fxsuite.building.spec.Walling;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import melons.innocent.forms.Tint;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Doors;
import melons.innocent.lifts.spec.Well;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The blocks of flats keep to what they say of their lift shafts, whatever their sizes, and have such lifts. */
class LiftShaftsTest {

    private Structure point(final int storeys, final double lobby) {
        return new GenericPointBlock().build(new PointBlockSpec<Civilization, CommonEras.Modern>(storeys, lobby));
    }

    private Structure slab(final double length, final int storeys, final double ground, final double storey) {
        return new GenericSlabBlock().build(new SlabBlockSpec<Civilization, CommonEras.Modern>(length, 1_205, 180,
                storeys, ground, storey, new Finish(Walling.BRICK, Optional.empty(), new Tint("#3c3f44"),
                new Tint("#6f8fa3"))));
    }

    @Test
    void aPointBlockHasTwoLiftsWhoseDoorsSlideToOneSideAndASlabBlockOneToACoreWhoseDoorsPart() {
        final List<Well> point = point(20, 900).wells();
        assertEquals(1, point.size());
        assertEquals(2, new Deriving(point.getFirst().bank()).lifts().size());
        assertEquals(Doors.ONE_SIDE, new Deriving(point.getFirst().bank()).lifts().getFirst().lift().doorway().doors());
        assertEquals("20", point.getFirst().bank().landings().getLast().name());
        final List<Well> slab = slab(13_440, 12, 360, 280).wells();
        assertEquals(2, slab.size());
        assertEquals(110, new Deriving(slab.getFirst().bank()).lifts().getFirst().lift().doorway().wide(), 1e-9);
        assertEquals(Doors.PARTING, new Deriving(slab.getFirst().bank()).lifts().getFirst().lift().doorway().doors());
    }

    @Test
    void whateverTheirSizeTheyAreAsTheySay() {
        for (final int storeys : new int[] {2, 3, 20, 40}) {
            for (final double lobby : new double[] {830, 900, 1_050, 1_200}) {
                assertEquals(List.of(), point(storeys, lobby).problems(), storeys + " storeys round " + lobby);
            }
        }
        for (final double length : new double[] {2_700, 6_000, 13_440, 25_000}) {
            for (final double storey : new double[] {280, 300, 360}) {
                assertEquals(List.of(), slab(length, 5, 400, storey).problems(), length + " long, " + storey);
            }
        }
    }
}
