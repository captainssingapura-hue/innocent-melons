package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every tree in every look: the same tree, in few faces, and by one rule of warmth and cold. */
class GuiseTest {

    private final Leafing leafing = new Leafing(100, 200, 100, 300);

    private List<Guise> trees() {
        return Stream.of(Growing.values()).filter(Growing::tree).flatMap(tree -> tree.guises().stream()).toList();
    }

    private Stream<Vec3> points(final Guise guise) {
        return new PlantMock(guise.sheet()).near().stream().flatMap(part -> part.mesh().points().stream());
    }

    @Test
    void howeverItLooksATreeHasFewFacesAndIsRunIntoAsEver() {
        for (final Guise one : trees()) {
            final PlantMock mock = new PlantMock(one.sheet());
            final int triangles = mock.near().stream().mapToInt(part -> part.mesh().triangles()).sum();
            assertTrue(triangles > 0 && triangles <= 200, one + ": " + triangles);
            assertEquals(new PlantMock(one.plant().sheet()).solid(1.3), mock.solid(1.3), one.toString());
        }
    }

    @Test
    void itIsAsHighAsEverButForTheSnowOnIt() {
        for (final Guise one : trees()) {
            final double high = points(one).mapToDouble(Vec3::y).max().orElseThrow();
            assertEquals(one.plant().high(), high, one.look().snowed() ? 40 : 1e-6, one.toString());
        }
    }

    @Test
    void onlyWhatDropsItsLeavesIsEverBareAndGrassIsDryThen() {
        assertEquals(List.of(InLeaf.FULL), Growing.SPRUCE.guises().stream().map(one -> one.look().leaf()).distinct()
                .toList());
        assertEquals(List.of(InLeaf.values()), Growing.LARCH.guises().stream().map(one -> one.look().leaf()).distinct()
                .toList());
        assertEquals(4, Growing.GRASS.guises().stream().map(Guise::look).distinct().count());
    }

    private PlantSheet.Wild wild(final Growing plant, final InLeaf leaf) {
        return (PlantSheet.Wild) new Guise(plant, new Look(leaf, false)).sheet();
    }

    @Test
    void grassDriesByWayOfHalfDryAndItsFlowersAreGoneBefore() {
        final double green = wild(Growing.GRASS, InLeaf.FULL).strewn().getFirst().tint().x();
        final double half = wild(Growing.GRASS, InLeaf.TURNING).strewn().getFirst().tint().x();
        final double dry = wild(Growing.GRASS, InLeaf.BARE).strewn().getFirst().tint().x();
        assertTrue(green < half && half < dry, green + " " + half + " " + dry);
        assertEquals(wild(Growing.GRASS, InLeaf.TURNING), wild(Growing.GRASS, InLeaf.OPENING));
        assertEquals(3, wild(Growing.FLOWERS, InLeaf.FULL).strewn().size());
        assertEquals(1, wild(Growing.FLOWERS, InLeaf.TURNING).strewn().size());
    }

    @Test
    void aPatchKeepsItsFormAsItDries() {
        for (final Growing plant : List.of(Growing.GRASS, Growing.SHRUBS, Growing.UNDERGROWTH)) {
            assertEquals(points(new Guise(plant, new Look())).toList(), points(new Guise(plant, new Look(InLeaf.BARE,
                    false))).toList());
        }
    }

    @Test
    void inFullLeafWithNoSnowItIsWhatItsSheetSays() {
        for (final Growing plant : Growing.values()) {
            assertEquals(plant.sheet(), new Guise(plant, new Look(InLeaf.FULL, false)).sheet());
        }
    }

    @Test
    void leavesComeWithWarmthAndGoWithCold() {
        assertEquals(InLeaf.BARE, leafing.after(false, 99, 400));
        assertEquals(InLeaf.OPENING, leafing.after(false, 100, 400));
        assertEquals(InLeaf.FULL, leafing.after(false, 200, 400));
        assertEquals(InLeaf.FULL, leafing.after(true, 900, 99));
        assertEquals(InLeaf.TURNING, leafing.after(true, 900, 100));
        assertEquals(InLeaf.BARE, leafing.after(true, 900, 300));
    }

    @Test
    void whereNoWinterIsColdEnoughLeavesStay() {
        assertEquals(InLeaf.FULL, leafing.after(false, 0, 299));
    }
}
