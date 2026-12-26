package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.List;

/**
 * What stands in for the trees of a cell of a wood, had from a bake of them taken straight down: what facts of them are
 * baked, the picture that is worn, the look that wears it, and the mesh it is worn on. Which cells are drawn so, when
 * each is baked and how long each is kept is the same for every one ({@link WoodsDrawn}); so to try another way of
 * showing a far wood, another of these is written and named in {@link WoodsShown}. No card is asked.
 */
interface WoodForm {

    /** A mesh, and where in the world it stands. */
    record Raised(Mesh mesh, Vec3 stands) {
    }

    /** What is baked of a cell. */
    List<Fact> facts();

    /** How many layers a cell's picture has. */
    int layers();

    /** {@code bake} as the one picture a cell wears. */
    Layers picture(Bake bake);

    /** What the mesh is of, read where each of its points says in the picture it is. */
    Surface surface();

    /**
     * {@code tree}, the surface of a tree drawn by itself, as dark as the picture its cell wears says it is there among
     * the others: of the sun's light, and where {@code sky} of the open sky's. Its points are said from the cell's least
     * corner ({@link com.example.fxsuite.vulkan.term.Stands}). As it is, for a form whose picture says nothing of that.
     */
    default Surface among(final Surface tree, final boolean sky) {
        return tree;
    }

    /** What the pictures of any wood come to from afar, more or less: what answers a ray that meets one. */
    Layers afar();

    /** What wears {@code had}, the bake {@code asked} came to: on a grid of {@code across} squares each way, if any. */
    Raised raised(WoodBake asked, TreesFormed formed, Bake had, int across);
}
