package melons.innocent.grounds.winter;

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
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Needled;
import melons.innocent.plants.tree.Pruned;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.Barks;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What is solid in the mass of a land's woods: each tree's trunk, and a pine's needles, at the coarsest a tree is
 * drawn, as copies of a few trees; and the looks they are drawn in. They stand for no ray.
 */
final class WinterSolids implements AutoCloseable {

    private static final Vec3 WHITE = new Vec3(1, 1, 1);

    private final Card card;
    private final Laid laid;
    private final List<Kind> kinds;
    private final List<AutoCloseable> closing = new ArrayList<>();
    private final List<Shaped> trunks = new ArrayList<>();
    private final Map<Kind, Looked> barks = new EnumMap<>(Kind.class);
    /** The needles of each grown tree that has any, by its number; and what they are drawn in. */
    private final Map<Integer, Shaped> needles = new HashMap<>();
    private final Looked foliage;

    WinterSolids(final Card card, final Laid laid, final List<WoodDrawn.Grown> grown) {
        this.card = card;
        this.laid = laid;
        this.kinds = grown.stream().map(WoodDrawn.Grown::kind).toList();
        for (int which = 0; which < grown.size(); which++) {
            final WoodDrawn.Grown one = grown.get(which);
            trunks.add(kept(new Shaped(card, laid, new Pruned(one.tree(), Stage.WHOLE).wood(), false)));
            barks.computeIfAbsent(one.kind(), kind -> kept(new Looked(card, new Look(laid, new Shades().of(new Barks()
                    .of(kind))))));
            if (one.kind().evergreen()) {
                needles.put(which, kept(new Shaped(card, laid, new Needled(one.tree(), Stage.WHOLE).formed(), false)));
            }
        }
        this.foliage = kept(new Looked(card, new Look(laid, new Shades().of(new Materials.PineNeedles()))));
    }

    private <T extends AutoCloseable> T kept(final T one) {
        closing.add(one);
        return one;
    }

    /** Whether {@code tree} has needles. */
    boolean needled(final WoodDrawn.Planted tree) {
        return needles.containsKey(tree.grown());
    }

    /** {@code all} as copies of each grown tree about {@code middle}. */
    WinterCell.Copied copied(final Vec3 middle, final List<WoodDrawn.Planted> all) {
        final Map<Integer, Copies> copies = new HashMap<>();
        for (int which = 0; which < trunks.size(); which++) {
            final int one = which;
            final int many = (int) all.stream().filter(tree -> tree.grown() == one).count();
            if (many > 0) {
                copies.put(which, kept(card.copies(laid, many).standing(false)));
            }
        }
        final WinterCell.Copied copied = new WinterCell.Copied(middle, copies);
        filled(copied, all, placed(middle, all));
        return copied;
    }

    /** Each of {@code trees} as a copy about {@code middle}. */
    List<Filling> placed(final Vec3 middle, final List<WoodDrawn.Planted> trees) {
        final Mat4 back = new Mat4(middle.times(-1));
        return trees.stream().map(tree -> laid.copied(back.times(tree.placed()))).toList();
    }

    /** {@code copied} made to be {@code some} of what it was made of, each {@code placed} so, and no more. */
    void filled(final WinterCell.Copied copied, final List<WoodDrawn.Planted> some, final List<Filling> placed) {
        final Map<Integer, List<Filling>> each = new HashMap<>();
        for (int tree = 0; tree < some.size(); tree++) {
            each.computeIfAbsent(some.get(tree).grown(), any -> new ArrayList<>()).add(placed.get(tree));
        }
        copied.copies().forEach((which, copies) -> copies.filled(each.getOrDefault(which, List.of())));
    }

    /** The trunks of {@code these}. */
    void trunks(final Pass pass, final WinterCell.Copied these, final Camera camera) {
        these.copies().forEach((which, copies) -> {
            if (copies.count() > 0) {
                barks.get(kinds.get(which)).drawn(pass, trunks.get(which), new Mat4(these.middle()), camera, 1, WHITE,
                        copies);
            }
        });
    }

    /** The needles of {@code these}, which all have some. */
    void needles(final Pass pass, final WinterCell.Copied these, final Camera camera) {
        these.copies().forEach((which, copies) -> {
            if (copies.count() > 0) {
                foliage.drawn(pass, needles.get(which), new Mat4(these.middle()), camera, 1, WHITE, copies);
            }
        });
    }

    /** {@code shape} drawn as if it were of bark: for what is to stand for a ray and is itself seen through. */
    void barked(final Pass pass, final Shaped shape, final Mat4 stands, final Camera camera) {
        barks.get(kinds.getFirst()).drawn(pass, shape, stands, camera, 1);
    }

    @Override
    public void close() {
        new Closing(closing).closed();
    }
}
