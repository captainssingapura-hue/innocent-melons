package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.bake.Allsides;
import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.BakeShelf;
import com.example.fxsuite.vulkan.bake.Baker;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.tree.Needled;
import melons.innocent.plants.tree.Pruned;
import melons.innocent.plants.tree.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Trees each drawn as its impostor: one flat card, turned to the eye, that shows the tree as it was pictured from the
 * three ways nearest the eye's own ({@link com.example.fxsuite.vulkan.term.Allround}). Each grown tree is pictured
 * once from every way there is ({@link Impostor}), when this is made, or found where such pictures are kept; and every
 * tree planted as it, however turned and whatever its size, is a card that wears the one sheet.
 *
 * <p>All the bare trees are one draw. They are seen through, each point of a card hiding as much as the twigs there do,
 * so a card behind another shows through it: they are drawn after everything solid, the furthest tree first, each over
 * what is behind it. All the evergreens are another, solid
 * unless it is said otherwise ({@link #cut}): a card is there or not at each point, and where two of them
 * overlap the nearer hides the further, each being as far off as its tree's middle is and no point of it further.
 *
 * <p>A card casts no shadow. What stands for each tree in what the sun is asked of is a plain form of it, {@link
 * #SHADED} for a bare one and its coarsest for an evergreen; and no card is asked whether the sun reaches it but from
 * out past its own tree, whose own shade the pictures have.
 */
public final class Impostors implements AutoCloseable {

    /** The stage of a bare tree that stands for it where shadows are asked for. */
    private static final Stage SHADED = Stage.BOUGHS;
    private static final Vec3 WHITE = new Vec3(1, 1, 1);
    /** A tree's number, in the low bits of what it is sorted by. */
    private static final long NUMBERED = 0xfffffL;
    /** Within so many centimetres every tree is drawn, in view or not. */
    private static final double KEPT = 3_000;

    /** One grown tree: its sheet on the card, where its middle is and how far it reaches, and its plain forms. */
    private record Kept(boolean solid, Print print, Vec3 middle, double reaches, List<Shaped> plain, Copies casts) {
    }

    private final Laid laid;
    private final Allsides sides;
    private final List<Kept> kept = new ArrayList<>();
    private final List<Runnable> closing = new ArrayList<>();
    private final Shaped card;
    private final Looked through;
    private final Looked plainly;
    private final Looked solid;
    private final Looked plain;
    private final Copies bare;
    private final Copies evergreen;
    private final double seconds;
    private final int baked;
    private List<WoodDrawn.Planted> planted = List.of();
    private List<Filling> fillings = List.of();
    private Vec3 middle = new Vec3(0, 0, 0);
    private Optional<Camera> last = Optional.empty();
    /** Whether an evergreen's card is cut out, and not seen through as a bare tree's is. */
    private boolean cut = true;

    /** Every one of {@code grown} pictured as {@code asked} says, on {@code card}; none planted yet. */
    public Impostors(final Card card, final Laid laid, final List<WoodDrawn.Grown> grown, final Pictures asked) {
        final long began = System.nanoTime();
        this.laid = laid;
        this.sides = asked.sides();
        try {
            final Baker baker = new Baker(card, new BakeShelf());
            grown.forEach(tree -> kept.add(made(card, tree, baker)));
            this.baked = baker.made();
            this.card = closing(new Shaped(card, laid, sides.card(), false));
            final Laid turning = laid.picturing(true).turning(true);
            final Bake none = new Bake(1, 1, sides.sheet().facts(), sides.sheet().facts().stream().map(fact ->
                    new int[1]).toList(), 0);
            this.through = closing(new Looked(card, new Look(turning, asked.surface(false)), none.worn()));
            this.plainly = closing(new Looked(card, new Look(turning, asked.plainly().surface(false)), none.worn()));
            this.solid = closing(new Looked(card, new Look(turning, asked.surface(true)), none.worn()));
            this.plain = closing(new Looked(card, new Look(laid, new Surface(new Tint().colour(), List.of(),
                    new Colour(0, 0, 0), 8))));
            this.bare = closing(card.copies(laid, 16).standing(false));
            this.evergreen = closing(card.copies(laid, 16).standing(false));
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
        this.seconds = (System.nanoTime() - began) / 1e9;
    }

    private <T extends AutoCloseable> T closing(final T one) {
        closing.add(() -> {
            try {
                one.close();
            } catch (final RuntimeException refused) {
                throw refused;
            } catch (final Exception never) {
                throw new IllegalStateException(never);
            }
        });
        return one;
    }

    private Kept made(final Card on, final WoodDrawn.Grown tree, final Baker baker) {
        final Impostor impostor = new Impostor(tree, sides);
        final Bake bake = baker.baked(impostor.order(), impostor::pieces);
        final boolean green = tree.kind().evergreen();
        final Stage stage = green ? Stage.WHOLE : SHADED;
        final List<Shaped> forms = new ArrayList<>(List.of(closing(new Shaped(on, laid, new Pruned(tree.tree(),
                stage).wood()))));
        if (green) {
            forms.add(closing(new Shaped(on, laid, new Needled(tree.tree(), stage).formed())));
        }
        return new Kept(green, closing(on.print(bake.worn())), impostor.middle(), impostor.reaches(), forms,
                closing(on.copies(laid, 16)));
    }

    /** The trees that are drawn so from now on: {@code trees}, each one of the grown by its number. */
    public void replanted(final List<WoodDrawn.Planted> trees) {
        this.planted = List.copyOf(trees);
        this.middle = trees.stream().map(this::foot).reduce(new Vec3(0, 0, 0), Vec3::plus).times(1.0 / Math.max(1,
                trees.size()));
        final Mat4 back = new Mat4(middle.times(-1));
        this.fillings = trees.stream().map(tree -> {
            final Kept of = kept.get(tree.grown());
            return sides.copied(laid, back.times(tree.placed()), of.middle(), of.reaches(), of.print().place());
        }).toList();
        for (int which = 0; which < kept.size(); which++) {
            final int one = which;
            kept.get(one).casts().filled(trees.stream().filter(tree -> tree.grown() == one).map(tree ->
                    laid.copied(back.times(tree.placed()))).toList());
        }
        this.last = Optional.empty();
    }

    /**
     * Whether an evergreen's card is {@code cut} out from now on, solid where the tree is and not there where it is
     * not; or seen through, as a bare tree's is, which has its true thinness at its edges, and has to be drawn in
     * order.
     */
    public void cut(final boolean out) {
        if (cut != out) {
            cut = out;
            last = Optional.empty();
        }
    }

    private Vec3 foot(final WoodDrawn.Planted tree) {
        return new Vec3(tree.placed().at(0, 3), tree.placed().at(1, 3), tree.placed().at(2, 3));
    }

    /** Those in {@code camera}'s view put in order, the furthest first: once for a camera, before a frame is drawn. */
    public void readied(final Camera camera) {
        if (last.filter(camera::equals).isPresent()) {
            return;
        }
        last = Optional.of(camera);
        final InView view = new InView(camera, KEPT);
        final long[] keys = new long[planted.size()];
        int many = 0;
        for (int tree = 0; tree < planted.size(); tree++) {
            final WoodDrawn.Planted one = planted.get(tree);
            final Kept of = kept.get(one.grown());
            final Vec3 there = foot(one).plus(new Vec3(0, of.middle().y() * one.times(), 0));
            if (view.holds(there, of.reaches() * one.times())) {
                keys[many++] = Double.doubleToLongBits(there.minus(camera.eye()).length()) & ~NUMBERED | tree;
            }
        }
        Arrays.sort(keys, 0, many);
        final List<Filling> seenThrough = new ArrayList<>();
        final List<Filling> solidly = new ArrayList<>();
        for (int key = many - 1; key >= 0; key--) {
            final int tree = (int) (keys[key] & NUMBERED);
            (cut && kept.get(planted.get(tree).grown()).solid() ? solidly : seenThrough).add(fillings.get(tree));
        }
        bare.filled(seenThrough);
        evergreen.filled(solidly);
    }

    /** What stands for the trees where shadows are asked for: for such a pass alone. */
    public void casting(final Pass pass, final Camera camera) {
        for (final Kept one : kept) {
            if (one.casts().count() > 0) {
                one.plain().forEach(form -> plain.drawn(pass, form, new Mat4(middle), camera, 1, WHITE, one.casts()));
            }
        }
    }

    /** The evergreens, as {@link #readied} last put them. */
    public void drawn(final Pass pass, final Camera camera) {
        if (evergreen.count() > 0) {
            solid.drawn(pass, card, new Mat4(middle), camera, 1, WHITE, evergreen);
        }
    }

    /** The bare trees, after everything that is not seen through. */
    public void seenThrough(final Pass pass, final Camera camera) {
        if (bare.count() > 0) {
            through.drawn(pass, card, new Mat4(middle), camera, 1, WHITE, bare);
        }
    }

    /** {@code tree} as a card among others about a spot, {@code back} being the way back from it to the world's own. */
    public Filling carded(final WoodDrawn.Planted tree, final Mat4 back) {
        final Kept of = kept.get(tree.grown());
        return sides.copied(laid, back.times(tree.placed()), of.middle(), of.reaches(), of.print().place());
    }

    /**
     * Cards that whoever asks keeps, each made by {@link #carded} about {@code spot} and filled the furthest first,
     * drawn after everything that is not seen through: evergreens and bare trees alike seen through. Those {@code far}
     * off are drawn the quicker way, their pictures' depths not gone by.
     */
    public void seenThrough(final Pass pass, final Copies cards, final Vec3 spot, final Camera camera,
                            final boolean far) {
        if (cards.count() > 0) {
            (far ? plainly : through).drawn(pass, card, new Mat4(spot), camera, 1, WHITE, cards);
        }
    }

    /** What stands for grown tree {@code grown} where shadows are asked for, at each of {@code trees} about a spot. */
    public void casting(final Pass pass, final int grown, final Copies trees, final Vec3 spot, final Camera camera) {
        if (trees.count() > 0) {
            kept.get(grown).plain().forEach(form -> plain.drawn(pass, form, new Mat4(spot), camera, 1, WHITE, trees));
        }
    }

    /** How many megabytes a tree's sheet takes, how long making or finding all of them took, and how many were made. */
    public String said() {
        return String.format(java.util.Locale.ENGLISH, "%d impostors of %s", planted.size(), pictured());
    }

    /** The same of the sheets alone, for whoever keeps the cards itself. */
    public String pictured() {
        return String.format(java.util.Locale.ENGLISH, "%d grown trees, %.1f MB each; %d pictured and"
                + " the rest found, all on the card in %.1f s", kept.size(), kept.stream().mapToDouble(
                        one -> one.print().megabytes()).average().orElse(0), baked, seconds);
    }

    /** How far off, in metres, a point of a picture is as wide as a pixel of a picture so many pixels high, usually. */
    public double calledFor(final int grown, final double fieldOfView, final int high) {
        final double point = 2 * kept.get(grown).reaches() * (1 + sides.margin()) * sides.ways().across() /
                sides.points();
        return point * high / (2 * Math.tan(Math.toRadians(fieldOfView) / 2)) / 100;
    }

    @Override
    public void close() {
        closing.reversed().forEach(Runnable::run);
        closing.clear();
    }
}
