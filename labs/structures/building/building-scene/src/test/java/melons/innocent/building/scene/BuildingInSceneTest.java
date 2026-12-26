package melons.innocent.building.scene;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.chinese.SongFarmhouse;
import com.example.fxsuite.building.spec.FarmhouseSpec;
import com.example.fxsuite.building.spec.HouseSpec;
import com.example.fxsuite.building.spec.Roofing;
import melons.innocent.building.generic.GenericHouse;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Standing;
import melons.innocent.core.scene.Umbrella;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Buildings as umbrella objects, each from what was built and nothing else: a house of two storeys, whose storeys,
 * rooms, stair and glass are where they were built; and a farmhouse under a thatched roof, whose slopes slope. Both
 * hold to the laws of an umbrella object.
 */
class BuildingInSceneTest {

    private final Structure house = new GenericHouse().build(new HouseSpec<>(900, 700, 2, 300, 3));
    private final Structure farm = new SongFarmhouse().build(new FarmhouseSpec<>(3, 330, 600, Roofing.THATCH, 800));

    private Scene scene(final Structure structure) {
        return new Scene().changes().rooted("it", new BuildingInScene(structure).umbrella(), new Frame()).scene();
    }

    @Test
    void theyHoldToTheLaws() {
        assertEquals(List.of(), new Laws(new BuildingInScene(house).umbrella(), 200).problems());
        assertEquals(List.of(), new Laws(new BuildingInScene(farm).umbrella(), 200).problems());
    }

    @Test
    void theHousesStoreysAndRoomsAreWhereTheyWereBuilt() {
        final Scene scene = scene(house);
        final Umbrella whole = scene.umbrella(new Path("it"));
        assertEquals(List.of("floor 1", "ground floor", "roof"), whole.parts(whole.bounds()));
        assertEquals(Optional.of(new Path("it", "ground floor", "room")), scene.space(new Spot(0, 100, 0)));
        assertEquals(Optional.of(new Path("it", "floor 1", "room")), scene.space(new Spot(0, 400, 0)));
        assertEquals(Optional.empty(), scene.space(new Spot(0, 700, 0)), "over its roof it is in none of it");
        assertEquals(280, scene.umbrella(new Path("it", "ground floor", "room")).bounds().most().up(), 1e-9);
    }

    @Test
    void itsDoorwayIsOpenAndItsGlassIsThere() {
        final Scene scene = scene(house);
        // in the front's middle the door was; beside it a window, its pane in the middle of the wall
        assertEquals(List.of(), named(scene, new Spot(0, 100, 340), 45));
        assertEquals(List.of("it / ground floor / front wall pane 2"), named(scene, new Spot(300, 150, 340), 0.5));
    }

    private List<String> named(final Scene scene, final Spot spot, final double distance) {
        return scene.solids(new Place(spot), distance).stream()
                .filter(path -> scene.off(path, spot).far() <= distance).map(Path::toString).toList();
    }

    /** The stair rises evenly, and a roof of thatch slopes and is not solid under its eaves. */
    @Test
    void whatSlopesIsFoundSloping() {
        final Standing stair = scene(house).standing(new Path("it", "ground floor", "stair"));
        final double low = stair.top(-380, -200, 400, 400).orElseThrow().high();
        final double high = stair.top(-380, -100, 400, 400).orElseThrow().high();
        assertEquals(100 / 1.6, high - low, 1);
        final Scene scene = scene(farm);
        final long sloping = scene.solids(new Place(scene.full(new Path("it"))), 0).stream()
                .map(scene::standing).filter(solid -> {
                    final Spot middle = solid.round().middle();
                    return solid.top(middle.across(), middle.along(), 5_000, 10_000)
                            .filter(top -> top.faces().up() < 0.95 && top.faces().up() > 0.3).isPresent();
                }).count();
        assertTrue(sloping > 0, "some of its roof slopes");
    }
}
