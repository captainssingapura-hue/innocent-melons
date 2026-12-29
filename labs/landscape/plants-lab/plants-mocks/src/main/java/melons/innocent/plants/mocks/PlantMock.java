package melons.innocent.plants.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.Optional;

/**
 * A plant in a few flat-faced meshes, each of one colour, made from its sheet and nothing else: a tree, a patch of
 * what grows wild, or a patch of a field. In centimetres, up its second number, its foot or its patch's middle at
 * nothing. No card is asked.
 *
 * @param sheet its sheet
 */
public record PlantMock(PlantSheet sheet) {

    /** How far under a tree's foot what is run into goes on, so that none hangs over falling ground. */
    public static final double UNDER = 150;

    /** One colour's part of it. */
    public record Part(Mesh mesh, Vec3 tint) {
    }

    /** It as it is seen from a few steps off: every plant of a field by itself. */
    public List<Part> near() {
        return switch (sheet) {
            case PlantSheet.Standing tree -> new Stood(tree).parts();
            case PlantSheet.Wild wild -> wild.strewn().stream().map(one -> new Strewing(wild.aside(), one).part())
                    .toList();
            case PlantSheet.Crop crop -> new Planted(crop).parts();
        };
    }

    /**
     * It as it is seen from the far side of a field, where a plant is no longer told from the next of its row: a crop
     * is its rows, in a tenth of the faces. Whatever else grows is as it is near by.
     */
    public List<Part> far() {
        return sheet instanceof PlantSheet.Crop crop ? new InRows(crop).parts() : near();
    }

    /** What of it is run into: a tree's trunk, up into its crown. What is no tree is pushed through or gone over. */
    public Optional<Umbrella> solid() {
        return solid(1);
    }

    /** The same of one {@code sized} times as big. */
    public Optional<Umbrella> solid(final double sized) {
        return sheet instanceof PlantSheet.Standing(final PlantSheet.Trunk trunk, final Crown crown)
                ? Optional.of(new Plain(new Bounds(new Spot(-trunk.out() * sized, -UNDER, -trunk.out() * sized),
                        new Spot(trunk.out() * sized, trunk.met() * sized, trunk.out() * sized)))) : Optional.empty();
    }
}
