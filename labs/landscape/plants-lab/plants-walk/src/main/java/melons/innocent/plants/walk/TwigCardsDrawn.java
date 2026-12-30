package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.bake.Order;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Baked;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Level;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Plane;
import melons.innocent.plants.leaf.Blade;
import melons.innocent.plants.leaf.LeafDesign;
import melons.innocent.plants.tree.Foliated;
import melons.innocent.plants.tree.Tree;

import java.util.ArrayList;
import java.util.List;

/**
 * A tree's leaves as twig cards: one spray of leaves, a level twig's worth, pictured once from over it by the baker;
 * and along each stretch of the tree's leafy wood a flat card wearing that picture, cut to the leaves' own outline,
 * its upper side toward the sky as the leaves' are, and a second square to it; both lit as leaves that face the sky
 * are, whichever side is seen. Two cards stand for a score of leaves in two faces a side each. The
 * picture is taken of the very leaves the tree hangs, and kept on the shelf of baked pictures.
 *
 * <p>A card's own frame is a leaf's: the stretch's beginning at nothing, up along it, its pictured side toward
 * along, centimetres.
 */
public final class TwigCardsDrawn implements AutoCloseable {

    /** How long a stretch a spray is, how wide its card, and how far the card reaches beyond the stretch's ends. */
    private static final double LONG = 40;
    private static final double WIDE = 30;
    private static final double BEYOND = 8;
    private static final double THROUGH = 14;
    /** How many points the picture has across and along. */
    private static final int ACROSS = 128;
    private static final int ALONG = 256;
    private static final int FINE = 40;
    /**
     * How much of its pictured colour a card shows: leaves on a twig turn every way and shade one another, where a
     * card is lit all over as one leaf facing the sky. By eye, against the tree with every leaf.
     */
    private static final double SHADED = 0.6;

    private final Looked look;
    private final Shaped sheet;
    private final Print worn;
    private final Copies copies;

    /** The leaves of {@code tree}, each of {@code design}, as cards on {@code card}. */
    public TwigCardsDrawn(final Card card, final Laid laid, final Tree tree, final LeafDesign design) {
        final Foliated foliated = new Foliated(tree, design.sheet());
        final Plane over = new Plane(new Vec3(0, LONG / 2, 0), new Vec3(-1, 0, 0), new Vec3(0, 1, 0), WIDE,
                LONG + 2 * BEYOND, THROUGH, THROUGH);
        final Bake bake = new Baker(card, new BakeShelf()).baked(new Order("a spray of " + design.sheet().name()
                + " " + design + ", tree " + tree.number() + ", " + LONG + " long", over, ACROSS, ALONG,
                List.of(Fact.values()), THROUGH, false), () -> List.of(new Stood(
                        new Shades().of(new Materials.LeafBlade()), design.sheet().tint(),
                        new Blade(design).formed(FINE), new Mat4(), true, sprayed(foliated))));
        final Laid pictured = laid.picturing(true);
        final Point at = new Seen().at();
        final Baked read = new Baked(List.of(Fact.values()), at.across(), at.up());
        this.look = new Looked(card, new Look(pictured, new Surface(read.colour().scaled(new Real(SHADED)),
                List.of(), new Colour(0.1, 0.1, 0.1), 20).facing(new Level().out())
                .onlyWhere(read.share(Share.COVER))), bake.afar());
        this.worn = card.print(bake.worn());
        this.sheet = new Shaped(card, pictured, sheeted());
        final List<Filling> hung = new ArrayList<>();
        for (final Foliated.Spray spray : foliated.sprays(LONG)) {
            final Vec3 across = spray.along().cross(spray.faces());
            hung.add(pictured.copied(placed(spray.at(), across, spray.along(), spray.faces(), spray.times()),
                    worn.place()));
            // and the same card again square to it, so that from no side is a spray seen as a line
            hung.add(pictured.copied(placed(spray.at(), spray.faces().times(-1), spray.along(), across,
                    spray.times()), worn.place()));
        }
        // a card is solid to a ray all over, its picture's gaps too, so cards that stood would shade each other
        // black: they stand for no ray, and cast no shadow by rays until they have a plain solid to cast it by
        this.copies = card.copies(pictured, hung.size()).standing(false).filled(hung);
    }

    /** Where each leaf of the spray is, in the card's frame: the level twig runs up it, and the sky is toward along. */
    private List<Mat4> sprayed(final Foliated foliated) {
        final List<Mat4> leaves = new ArrayList<>();
        for (final Foliated.Hung leaf : foliated.spray(LONG)) {
            final Vec3 along = turned(leaf.along());
            final Vec3 faces = turned(leaf.faces());
            leaves.add(placed(turned(leaf.at()), along.cross(faces), along, faces, leaf.times()));
        }
        return leaves;
    }

    /** A way said along a level twig, up and aside, as the card's frame has it: aside, along the twig, up. */
    private Vec3 turned(final Vec3 level) {
        return new Vec3(level.z(), level.x(), level.y());
    }

    private Mat4 placed(final Vec3 at, final Vec3 across, final Vec3 along, final Vec3 faces, final double by) {
        return new Mat4(new double[] {
            across.x() * by, along.x() * by, faces.x() * by, at.x(),
            across.y() * by, along.y() * by, faces.y() * by, at.y(),
            across.z() * by, along.z() * by, faces.z() * by, at.z(),
            0, 0, 0, 1});
    }

    /** The card: an oblong seen from both sides, each point saying where in the spray's picture it is. */
    private Mesh sheeted() {
        final Forming forming = new Forming(new Vec3(0, LONG / 2, 0));
        for (int side = 0; side < 2; side++) {
            final Vec3 faces = new Vec3(0, 0, side == 0 ? 1 : -1);
            final int[] corners = new int[4];
            for (int corner = 0; corner < 4; corner++) {
                final double right = corner % 2;
                final double down = corner / 2;
                corners[corner] = forming.point(new Vec3((0.5 - right) * WIDE, LONG + BEYOND - down
                        * (LONG + 2 * BEYOND), 0), faces, new Vec3(right, down, 0));
            }
            forming.faced(corners[0], corners[1], corners[2]);
            forming.faced(corners[1], corners[3], corners[2]);
        }
        return forming.formed();
    }

    /** How many cards there are. */
    public String said() {
        return copies.count() + " twig cards of 4 faces each";
    }

    /** All of them, the tree standing as {@code stands} says. */
    public void drawn(final Pass pass, final Camera camera, final Mat4 stands) {
        look.drawn(pass, sheet, stands, camera, 1, new Vec3(1, 1, 1), copies);
    }

    @Override
    public void close() {
        copies.close();
        sheet.close();
        worn.close();
        look.close();
    }
}
