package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The mocks, as meshes with no card: few faces each, as big as their sheets say, and fields with no seams. */
class PlantMockTest {

    private int triangles(final List<PlantMock.Part> parts) {
        return parts.stream().mapToInt(part -> part.mesh().triangles()).sum();
    }

    private double most(final List<PlantMock.Part> parts, final ToDoubleFunction<Vec3> far) {
        return parts.stream().flatMap(part -> part.mesh().points().stream()).mapToDouble(far).max().orElseThrow();
    }

    @Test
    void everyPlantHasFewFacesAndACropFarOffATenthOfThem() {
        for (final Growing plant : Growing.values()) {
            final PlantMock mock = new PlantMock(plant.sheet());
            final int near = triangles(mock.near());
            final int far = triangles(mock.far());
            System.out.println(plant + ": " + near + " triangles, far off " + far);
            assertTrue(near > 0 && near <= (plant.crop() ? 8_000 : 550), plant + " near by: " + near);
            assertTrue(plant.crop() ? far <= near / 10 : far == near, plant + " far off: " + far);
        }
    }

    @Test
    void aMockIsAsHighAsItsSheetSaysAndKeepsToItsPatch() {
        for (final Growing plant : Growing.values()) {
            final List<PlantMock.Part> near = new PlantMock(plant.sheet()).near();
            final double high = most(near, Vec3::y);
            assertEquals(plant.high(), high, plant.tree() ? 1e-9 : 0.35 * plant.high() + 20, plant + "'s height");
            if (plant.sheet() instanceof PlantSheet.Wild(final double aside, final List<Strewn> strewn)) {
                assertTrue(most(near, point -> Math.max(Math.abs(point.x()), Math.abs(point.z()))) <= aside * 1.05,
                        plant + " keeps to its patch");
            }
        }
    }

    @Test
    void aSpruceIsSlimmerThanALarchAndEitherThanABroadleafAsHigh() {
        final double spruce = wide(Growing.SPRUCE);
        final double larch = wide(Growing.LARCH);
        assertTrue(spruce < larch && larch < 0.6 * wide(Growing.BROADLEAF), spruce + " " + larch);
    }

    /** How far out one reaches, of how high it is. */
    private double wide(final Growing tree) {
        return most(new PlantMock(tree.sheet()).near(), point -> Math.hypot(point.x(), point.z())) / tree.high();
    }

    /** Laid side by side, or end for end, two patches of a field are one: their rows meet and none is left out. */
    @Test
    void aFieldHasNoSeams() {
        for (final Growing plant : Growing.values()) {
            if (plant.sheet() instanceof PlantSheet.Crop crop) {
                final double apart = crop.rows().apart();
                assertEquals(2 * PlantSheet.Crop.ASIDE, crop.rows().many() * apart, 1e-9);
                final double most = most(new PlantMock(crop).near(), Vec3::x);
                assertTrue(most > PlantSheet.Crop.ASIDE - apart / 2, plant + "'s last row is half a row from the edge");
                final Set<Long> begun = new HashSet<>();
                final Set<Long> ended = new HashSet<>();
                new PlantMock(crop).far().getFirst().mesh().points().stream().filter(point -> point.y() > crop.high()
                        / 2).forEach(point -> {
                            if (point.z() == -PlantSheet.Crop.ASIDE) {
                                begun.add(Math.round(point.x() * 10) * 100_000 + Math.round(point.y()));
                            } else if (point.z() == PlantSheet.Crop.ASIDE) {
                                ended.add(Math.round(point.x() * 10) * 100_000 + Math.round(point.y()));
                            }
                        });
                assertEquals(begun, ended, plant + "'s rows end as high as they begin");
            }
        }
    }

    @Test
    void aTreesTrunkGoesOnIntoItsCrownAtAnyTimeOfTheYear() {
        for (final Growing plant : Growing.values()) {
            for (final InLeaf leaf : InLeaf.values()) {
                if (plant.tree()) {
                    final List<PlantMock.Part> parts = new PlantMock(new Guise(plant, new Look(leaf, false)).sheet())
                            .near();
                    final double into = most(parts.subList(0, 1), Vec3::y) + most(parts.subList(1, 2), point -> -point
                            .y());
                    assertTrue(into > 5, plant + " " + leaf + ": its crown begins " + -into + " over its trunk");
                }
            }
        }
    }

    @Test
    void aTreeIsRunIntoAndNothingElseIs() {
        for (final Growing plant : Growing.values()) {
            assertEquals(plant.tree(), new PlantMock(plant.sheet()).solid().isPresent(), plant.title());
        }
        final var twice = new PlantMock(Growing.CONIFER.sheet()).solid(2).orElseThrow().bounds();
        assertEquals(44, twice.most().across(), 1e-9);
        assertEquals(2_000, twice.most().up(), 1e-9);
        assertEquals(-PlantMock.UNDER, twice.least().up(), 1e-9);
    }
}
