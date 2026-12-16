package melons.innocent.building.walk;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.building.chinese.SongFarmhouse;
import com.example.fxsuite.building.spec.FarmhouseSpec;
import com.example.fxsuite.building.spec.HouseSpec;
import com.example.fxsuite.building.spec.PointBlockSpec;
import com.example.fxsuite.building.spec.Roofing;
import melons.innocent.building.container.ContainerHouse;
import melons.innocent.building.container.ContainerHouseSpec;
import melons.innocent.building.container.Finish;
import melons.innocent.building.container.Size;
import melons.innocent.building.generic.GenericHouse;
import melons.innocent.building.generic.GenericPointBlock;
import melons.innocent.building.scene.BuildingInScene;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.testkit.umbrella.Subject;
import melons.innocent.testkit.umbrella.UmbrellaBench;

import java.io.IOException;
import java.util.List;

/**
 * Buildings on the bench for umbrella objects: a house with a table, a cup and a crate in it, a house of containers
 * raised over the ground, a farmhouse under a thatched roof, and a tall block of flats over its void deck. Each is made
 * such an object by the one adapter for all buildings. {@code -Dumbrella.subject=2} begins with the second.
 */
public final class BuildingScenes {

    BuildingScenes() {
    }

    /** What there is to work on. */
    List<Subject> subjects() {
        return List.of(house(), plain("the container house", new ContainerHouse().build(new ContainerHouseSpec<>(
                        Size.FORTY, 250, 500, Finish.CREAM, Finish.GUN_METAL, Finish.TITANIUM))),
                plain("the farmhouse", new SongFarmhouse().build(new FarmhouseSpec<>(3, 330, 600, Roofing.THATCH,
                        800))),
                plain("the point block", new GenericPointBlock().build(new PointBlockSpec<>(20, 900))));
    }

    private Subject plain(final String name, final Structure built) {
        return new Subject(name, new BuildingInScene(built).umbrella(), List.of());
    }

    private Umbrella box(final double wide, final double high, final double deep) {
        return new Plain(new Bounds(new Spot(-wide / 2, 0, -deep / 2), new Spot(wide / 2, high, deep / 2)));
    }

    /** The house, and things in it: on the ground slab, which the ground floor has no other floor than. */
    private Subject house() {
        final Path slab = new Path("the house", "ground floor", "ground slab");
        return new Subject("the house", new BuildingInScene(new GenericHouse().build(new HouseSpec<>(900, 700, 2, 300,
                3))).umbrella(), List.of(
                new Subject.Put("the table", box(140, 76, 80), slab, new Frame(new Spot(250, 0, -100), 12)),
                new Subject.Put("the cup", box(8, 10, 8), new Path("the table"), new Frame(new Spot(30, 76, 10), 15)),
                new Subject.Put("the crate", box(60, 60, 60), slab, new Frame(new Spot(330, 0, 200), 30))));
    }

    public static void main(final String[] args) throws IOException {
        new UmbrellaBench("Buildings on the bench: what the engine is told", new BuildingScenes().subjects(),
                "0,11,180,1").opened();
    }
}
