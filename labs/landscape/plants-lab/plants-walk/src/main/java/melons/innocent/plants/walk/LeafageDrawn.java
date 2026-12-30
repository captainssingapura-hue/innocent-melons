package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.leaf.Blade;
import melons.innocent.plants.leaf.LeafDesign;
import melons.innocent.plants.tree.Foliated;
import melons.innocent.plants.tree.Tree;

import java.util.ArrayList;
import java.util.List;

/**
 * A tree's leaves on the card, every one: one leaf made plainly, once, and a copy of it wherever a leaf hangs, all
 * in one draw, in the lab's leaf blade and the leaf's own green. The wood is whoever draws the tree's.
 */
public final class LeafageDrawn implements AutoCloseable {

    /** How finely the one leaf is made: plainly, there being thousands of it. */
    private static final int FINE = 16;

    private final LeafDesign design;
    private final Looked look;
    private final Shaped leaf;
    private final Copies copies;
    private final int faces;

    /** The leaves of {@code tree}, each of {@code design}, on {@code card}. */
    public LeafageDrawn(final Card card, final Laid laid, final Tree tree, final LeafDesign design) {
        this.design = design;
        final var made = new Blade(design).formed(FINE);
        this.look = new Looked(card, new Look(laid, new Shades().of(new Materials.LeafBlade())));
        this.leaf = new Shaped(card, laid, made);
        final List<Filling> hung = new ArrayList<>();
        for (final Foliated.Hung one : new Foliated(tree, design.sheet()).leaves()) {
            hung.add(laid.copied(placed(one)));
        }
        // every leaf standing for rays is tens of thousands of things gathered each frame: -Dplants.leaves.stand=false
        // has them cast no shadow by rays
        this.copies = card.copies(laid, hung.size())
                .standing(Boolean.parseBoolean(System.getProperty("plants.leaves.stand", "true"))).filled(hung);
        this.faces = made.triangles();
    }

    /** What takes the one leaf from its own frame to where {@code one} hangs. */
    private Mat4 placed(final Foliated.Hung one) {
        final double by = one.times();
        final Vec3 across = one.along().cross(one.faces());
        return new Mat4(new double[] {
            across.x() * by, one.along().x() * by, one.faces().x() * by, one.at().x(),
            across.y() * by, one.along().y() * by, one.faces().y() * by, one.at().y(),
            across.z() * by, one.along().z() * by, one.faces().z() * by, one.at().z(),
            0, 0, 0, 1});
    }

    /** How many leaves there are, and how many faces they come to. */
    public String said() {
        return copies.count() + " leaves of " + faces + " faces each, " + (long) copies.count() * faces + " in all";
    }

    /** All of them, the tree standing as {@code stands} says. */
    public void drawn(final Pass pass, final Camera camera, final Mat4 stands) {
        look.drawn(pass, leaf, stands, camera, 1, design.sheet().tint(), copies);
    }

    @Override
    public void close() {
        copies.close();
        leaf.close();
        look.close();
    }
}
