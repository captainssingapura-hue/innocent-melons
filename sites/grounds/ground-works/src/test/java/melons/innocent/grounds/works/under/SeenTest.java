package melons.innocent.grounds.works.under;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Slant;
import melons.innocent.grounds.core.Strip;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a bank is covered with, on level land all of one ground. */
class SeenTest {

    /** Land at no height, of one ground where it is gentle and of rock where it is steep. */
    private record Level(Ground of) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 0;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return upward < 0.6 ? Ground.ROCK : of;
        }
    }

    /** What the sheets of a bank three metres high are of, its sides going down so much for as much as they go out. */
    private List<Node> of(final Ground land, final double steep) {
        final Strip bed = new Strip(List.of(new Spot(0, 300, 0), new Spot(0, 300, 2_000)), List.of(new Spot(800, 300,
                0), new Spot(800, 300, 2_000)));
        return new Seen(new Relief(new Level(land), 20_000, 20_000, 10_000, 1_000)).of(bed.flats(), new Formed(bed,
                new Slant(-steep, 600)).sides(), new Spot(0, 0, 0)).sheets().stream().filter(sheet -> !sheet.patches()
                        .isEmpty()).map(Sheet::cover).map(cover -> cover.material()).toList();
    }

    @Test
    void itsBedIsOfGravelAndItsSidesAreAsTheLandBesideThemAtAnyTimeOfTheYear() {
        assertEquals(List.of(new Materials.Gravel(), new Materials.Turf()), of(Ground.GRASS, 0.667));
        assertEquals(List.of(new Materials.Gravel(), new Materials.DryTurf()), of(Ground.DRY_GRASS, 0.667));
        assertEquals(List.of(new Materials.Gravel(), new Materials.Snow()), of(Ground.SNOW, 0.667));
        assertEquals(List.of(new Materials.Gravel(), new Materials.ForestFloor()), of(Ground.FOREST, 0.667));
    }

    @Test
    void whereNothingGrowsAndWhereTheyAreTooSteepForItItsSidesAreOfGravelToo() {
        assertEquals(List.of(new Materials.Gravel()), of(Ground.SCREE, 0.667));
        assertEquals(List.of(new Materials.Gravel()), of(Ground.GRASS, 2));
    }
}
