package melons.innocent.plants.bench;

import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.Impostors;
import melons.innocent.plants.walk.Pictures;
import melons.innocent.plants.leaf.Leaves;
import melons.innocent.plants.tree.Tree;
import melons.innocent.plants.walk.LeafageDrawn;
import melons.innocent.plants.walk.LeavesDrawn;
import melons.innocent.plants.walk.TwigCardsDrawn;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * The bench's view, on the card: what is on show standing on level ground, drawn by the plants lab's own wood
 * ({@link WoodDrawn}), so a stage looks on the bench as it does in a wood. The bench's six grown trees are sent once,
 * when the view is made, at every stage; what is on show is planted afresh whenever it changes, which sends nothing.
 * The trees cast shadows on the ground and on each other when shadows are asked for; their clumps, being seen
 * through, cast none. Closed, all of it is gone from the card.
 */
public final class PlantsView implements AutoCloseable {

    /** How many pixels wide and tall the sun's picture is, and how much ground it covers, in centimetres. */
    private static final int PIXELS = 4096;
    private static final double SHADED = 9_000;
    private static final double METRE = 100;
    /** How much further than a tree gives way to its impostor it goes before it does, once it is a tree. */
    private static final double BACK = 1.1;
    /** How high the leaves' middle is shown: where the bench looks. */
    private static final double LEAVES = 700;
    private static final int MANY = 100;

    private final Laid laid;
    private final WoodDrawn wood;
    private final Cast cast;
    private final Shaded shadows;
    private final OneMesh oneMesh;
    private final LeavesDrawn leaves;
    private final Map<Integer, LeafageDrawn> leafage = new HashMap<>();
    private final Map<Integer, TwigCardsDrawn> carded = new HashMap<>();
    private final List<Runnable> closing = new ArrayList<>();
    /** What is planted now; and of what is on show as impostors, which are trees yet, being too near. */
    private OnShow planted;
    private Set<Integer> near = Set.of();
    private final Card card;
    private Optional<Impostors> impostors = Optional.empty();
    private List<WoodDrawn.Planted> pictured = List.of();

    /** The view, on {@code card}, its layouts as {@code laid} says, with {@code first} planted to begin with. */
    public PlantsView(final Card card, final Laid laid, final OnShow first) {
        this.laid = laid;
        this.card = card;
        try {
            this.wood = new WoodDrawn(card, laid, first.kinds().grown(), first.planted());
            closing.add(wood::close);
            this.cast = new Cast(card, laid);
            closing.add(cast::close);
            this.shadows = new Shaded(card, laid, PIXELS);
            closing.add(shadows::close);
            this.oneMesh = new OneMesh(card, laid, first.kinds().grown());
            closing.add(oneMesh::close);
            this.leaves = new LeavesDrawn(card, laid, new Leaves().all());
            closing.add(leaves::close);

        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The ways its shadows can be found, on the card it draws on. */
    public List<Shadowing> offered() {
        return shadows.offered();
    }

    /**
     * One frame drawn on {@code target}: {@code shown}, seen by {@code camera} in {@code time}'s light and under its
     * sky; with shadows, found {@code by} that way, where {@code shadowed}.
     */
    public void drawn(final Target target, final OnShow shown, final Camera camera, final Daylight time,
                      final boolean shadowed, final Shadowing by) {
        planted(shown, camera);
        final List<WoodDrawn.Planted> leafed = shown.subject() == Subject.IN_LEAF ? shown.planted() : List.of();
        made(shown, leafed);
        oneMesh.wanted(shown);
        oneMesh.readied();
        final boolean one = !shown.joined().apart();
        final Optional<Impostors> cards = shown.joined().pictured() ? impostors : Optional.empty();
        cards.ifPresent(trees -> trees.cut(shown.joined() == Joined.IMPOSTOR));
        cards.ifPresent(trees -> trees.readied(camera));
        final double aspect = (double) target.width() / target.height();
        final Framed framed = new Framed(laid, camera, time.light());
        final Consumer<Pass> casting = pass -> {
            wood.drawn(pass, camera);
            leaved(pass, camera, shown, leafed);
            if (shown.subject() == Subject.LEAVES) {
                leaves.drawn(pass, camera, new Mat4(new Vec3(0, LEAVES - leaves.reach().y() / 2, 0)));
            }
            if (one) {
                oneMesh.drawn(pass, camera, shown.where());
            }
        };
        final Consumer<Pass> shading = pass -> {
            casting.accept(pass);
            cards.ifPresent(trees -> trees.casting(pass, camera));
        };
        final Consumer<Pass> all = pass -> {
            cast.ground(pass, camera);
            casting.accept(pass);
            cards.ifPresent(trees -> trees.drawn(pass, camera));
            cards.ifPresent(trees -> trees.seenThrough(pass, camera));
            wood.seenThrough(pass, camera);
            if (one) {
                oneMesh.seenThrough(pass, camera, shown.where());
                oneMesh.massed(pass, camera, shown.where(), shadowed);
            }
        };
        if (shadowed) {
            final Beam beam = new Beam(new Vec3(0, 0, 0), time.light().sunTowards(), SHADED, SHADED);
            shadows.drawn(target, time.sky(), framed, by, beam, shading, all);
        } else {
            target.drawn(time.sky(), framed.filling(aspect), all);
        }
    }

    /**
     * What is {@code shown} planted, where it is not yet; and of what is shown as impostors, each tree nearer the eye
     * than gives way to one, planted as a tree: and one that is a tree stays so until it is a tenth further.
     */
    /** The leaves of each of {@code leafed} put on the card, if not there: the first's each, the rest's as cards. */
    private void made(final OnShow shown, final List<WoodDrawn.Planted> leafed) {
        for (int which = 0; which < leafed.size(); which++) {
            // made here, before any drawing: nothing is put on the card within a pass
            final WoodDrawn.Planted tree = leafed.get(which);
            final int key = shown.kinds().ordinal() * MANY + tree.grown();
            final Tree grown = shown.kinds().grown().get(tree.grown()).tree();
            if (which == 0) {
                leafage.computeIfAbsent(key, any -> {
                    final LeafageDrawn made = new LeafageDrawn(card, laid, grown, new Leaves().oak());
                    closing.add(made::close);
                    return made;
                });
            } else {
                carded.computeIfAbsent(key, any -> {
                    final TwigCardsDrawn made = new TwigCardsDrawn(card, laid, grown, new Leaves().oak());
                    closing.add(made::close);
                    return made;
                });
            }
        }
    }

    /** The first of {@code leafed} drawn with every leaf, and the same beside it by twig cards. */
    private void leaved(final Pass pass, final Camera camera, final OnShow shown,
                        final List<WoodDrawn.Planted> leafed) {
        for (int which = 0; which < leafed.size(); which++) {
            // the first with every leaf; the same beside it, by twig cards
            final WoodDrawn.Planted tree = leafed.get(which);
            final int key = shown.kinds().ordinal() * MANY + tree.grown();
            if (which == 0) {
                leafage.get(key).drawn(pass, camera, tree.placed());
            } else {
                carded.get(key).drawn(pass, camera, tree.placed());
            }
        }
    }

    private void planted(final OnShow shown, final Camera camera) {
        final boolean same = shown.equals(planted);
        if (!same) {
            pictured = shown.pictured();
        }
        final Set<Integer> now = new TreeSet<>();
        for (int tree = 0; tree < pictured.size(); tree++) {
            final Mat4 at = pictured.get(tree).placed();
            final double off = new Vec3(at.at(0, 3), at.at(1, 3), at.at(2, 3)).minus(camera.eye()).length() / METRE;
            if (off < shown.gives() * (same && near.contains(tree) ? BACK : 1)) {
                now.add(tree);
            }
        }
        if (same && now.equals(near)) {
            return;
        }
        near = now;
        planted = shown;
        wood.replanted(Stream.concat(shown.planted().stream(), now.stream().map(pictured::get)).toList());
        if (shown.joined().pictured()) {
            if (impostors.isEmpty()) {
                final Impostors made = new Impostors(card, laid, shown.kinds().grown(), new Pictures());
                closing.add(made::close);
                impostors = Optional.of(made);
            }
            impostors.get().replanted(IntStream.range(0, pictured.size()).filter(tree -> !now.contains(tree)).mapToObj(
                    pictured::get).toList());
        }
    }

    /** The ground alone, as {@code camera} sees it with nothing on it: what a wood hides so much of. */
    void nothing(final Target target, final Camera camera, final Daylight time) {
        target.drawn(time.sky(), new Framed(laid, camera, time.light()).filling((double) target.width() / target
                .height()), pass -> cast.ground(pass, camera));
    }

    /** What is drawn of {@code shown}, in a line: the stage on each side, or the one mesh. */
    public String said(final OnShow shown) {
        final String right = shown.joined().pictured() ? near.size() + " as trees, the rest cards: "
                + impostors.map(Impostors::said).orElse("none") : !shown.joined().apart() ? "as one mesh. " +
                        oneMesh.said()
                : stage(shown.beside() ? shown.planted().size() / 2 : 0);
        return "Drawn: " + (shown.beside() ? (shown.joined().massed() ? stage(0) : "as grown") + " on the left, " +
                right + " on the right" : right);
    }

    /** The stage tree number {@code tree} on show was last drawn at, in words. */
    private String stage(final int tree) {
        return wood.stages().size() <= tree ? "nothing"
                : wood.stages().get(tree).name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }

    /** The stage each tree on show was last drawn at, in the order planted: those as grown first, if beside. */
    public List<Stage> stages() {
        return wood.stages();
    }

    @Override
    public void close() {
        closing.reversed().forEach(Runnable::run);
        closing.clear();
    }
}
