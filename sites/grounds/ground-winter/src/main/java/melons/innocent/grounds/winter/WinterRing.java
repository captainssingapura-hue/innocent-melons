package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.plants.walk.Impostors;
import melons.innocent.plants.walk.Pictures;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * The trees of a land's woods that are drawn as cards, between those drawn by themselves near the eye and the mass
 * further off ({@link Ring}): a draw to each cell, the furthest cell first and within it the furthest tree. Which trees
 * of a cell are cards, and their order, is found again as the eye moves, a few cells a picture, before it is drawn.
 *
 * <p>A card casts no shadow. In the cells that have trees drawn by themselves a plain form of each carded tree stands
 * for it where the sun is asked for; further off the mass says how light the ground is, though it draws no wood there.
 */
final class WinterRing implements AutoCloseable {

    private static final double METRE = 100;
    /** How far the eye goes before the trees near it are looked at again. */
    private static final double STEP = 500;
    /** From how far off a cell's cards are drawn the quicker way. */
    private static final double PLAINLY = 50_000;
    /** How long is spent a picture on finding trees again further off. */
    private static final long SPENT = 2_500_000L;

    private final Card card;
    private final Laid laid;
    private final Dial cards;
    private final Impostors impostors;
    private final List<Copies> casts = new ArrayList<>();
    /** Each cell's cards: found by its number. */
    private final Map<Long, Carded> cells = new HashMap<>();
    /** The mass's own trunks and pines, of which those that are cards are to be left out. */
    private final Map<WinterCell.Copied, Chosen> others = new java.util.IdentityHashMap<>();
    private final List<AutoCloseable> closing = new ArrayList<>();
    private Set<Long> close = Set.of();
    private Optional<Ring> last = Optional.empty();
    private Vec3 from = new Vec3(0, 0, 0);
    private Vec3 spot = new Vec3(0, 0, 0);
    private int waiting;
    /** The longest finding them again has taken in a picture since that was last said, in thousandths of a second. */
    private double longest;

    /** A cell's cards, on the card and as they are chosen. */
    private record Carded(Chosen chosen, Copies copies) {
    }

    WinterRing(final Card card, final Laid laid, final List<WoodDrawn.Grown> grown, final double metres) {
        this.card = card;
        this.laid = laid;
        this.cards = new Dial("Trees as cards within, metres", 0, 9_000, metres).ofFineness();
        this.impostors = new Impostors(card, laid, grown, new Pictures());
        closing.add(impostors);
        for (int one = 0; one < grown.size(); one++) {
            casts.add(card.copies(laid, 16));
        }
        closing.addAll(casts);
    }

    Dial dial() {
        return cards;
    }

    /** The two distances now, trees being drawn by themselves within so many metres. */
    Ring now(final double near) {
        return new Ring(near * METRE, cards.value() * METRE);
    }

    /** The trees of the cell called {@code key}, about {@code middle}, to be cards while they are that far off. */
    void cell(final long key, final Vec3 middle, final List<WoodDrawn.Planted> trees) {
        if (!trees.isEmpty()) {
            final Copies copies = card.copies(laid, 16).standing(false);
            closing.add(copies);
            final Mat4 back = new Mat4(middle.times(-1));
            final List<Filling> each = trees.stream().map(tree -> impostors.carded(tree, back)).toList();
            cells.put(key, new Carded(new Chosen(middle, trees, Ring.As.CARD, true, some -> copies.filled(Arrays.stream(
                    some).mapToObj(each::get).toList())), copies));
        }
    }

    /** {@code these}, of {@code trees}, to be only those of them the mass has. */
    void massed(final WinterSolids solids, final WinterCell.Copied these, final List<WoodDrawn.Planted> trees) {
        if (!trees.isEmpty()) {
            final List<Filling> each = solids.placed(these.middle(), trees);
            others.put(these, new Chosen(these.middle(), trees, Ring.As.MASS, false, some -> solids.filled(these,
                    Arrays.stream(some).mapToObj(trees::get).toList(), Arrays.stream(some).mapToObj(each::get)
                            .toList())));
        }
    }

    /** The cell called {@code key} to have no cards any more: its trees are others now. */
    void uncelled(final long key) {
        final Carded was = cells.remove(key);
        if (was != null) {
            was.copies().filled(List.of());
        }
    }

    /** {@code these} to be kept up no more, being drawn no more. */
    void unmassed(final WinterCell.Copied these) {
        others.remove(these);
    }

    /** Every tree to be found again at the next readying, the trees being others than they were. */
    void stale() {
        last = Optional.empty();
    }

    /**
     * The trees found again as the eye is at {@code eye}: those of what {@code all} gives, every one that
     * stands in the cells {@code near}, that are to be drawn by themselves, where they may be others than they were. A
     * tree there too far off to be a card is drawn by itself too, there being no mass where it stands.
     */
    Optional<List<WoodDrawn.Planted>> readied(final Ring now, final Vec3 eye, final Set<Long> near, final
            Supplier<List<WoodDrawn.Planted>> all) {
        final long began = System.nanoTime();
        Optional<List<WoodDrawn.Planted>> themselves = Optional.empty();
        if (last.isEmpty() || !last.get().equals(now) || !near.equals(close) || eye.minus(from).length() > STEP) {
            close = new HashSet<>(near);
            from = eye;
            final List<WoodDrawn.Planted> trees = all.get();
            themselves = Optional.of(trees.stream().filter(tree -> now.as(tree, eye) != Ring.As.CARD).toList());
            cast(trees.stream().filter(tree -> now.as(tree, eye) == Ring.As.CARD).toList(), eye);
            near.stream().filter(cells::containsKey).forEach(cell -> cells.get(cell).chosen().found(now, eye));
        }
        further(now, eye, last.isEmpty());
        last = Optional.of(now);
        longest = Math.max(longest, (System.nanoTime() - began) / 1e6);
        return themselves;
    }

    private void further(final Ring now, final Vec3 eye, final boolean all) {
        final List<Chosen> stale = new ArrayList<>();
        cells.forEach((key, cell) -> {
            if (!close.contains(key) && cell.chosen().stale(now, eye)) {
                stale.add(cell.chosen());
            }
        });
        others.values().stream().filter(one -> one.stale(now, eye)).forEach(stale::add);
        stale.sort(Comparator.comparing(Chosen::blank).reversed().thenComparingDouble(one -> one.least(eye)));
        final long began = System.nanoTime();
        int done = 0;
        while (done < stale.size() && (all || System.nanoTime() - began < SPENT)) {
            stale.get(done++).found(now, eye);
        }
        waiting = stale.size() - done;
    }

    private void cast(final List<WoodDrawn.Planted> trees, final Vec3 eye) {
        spot = new Vec3(eye.x(), 0, eye.z());
        final Mat4 back = new Mat4(spot.times(-1));
        for (int which = 0; which < casts.size(); which++) {
            final int one = which;
            casts.get(which).filled(trees.stream().filter(tree -> tree.grown() == one).map(tree -> laid.copied(back
                    .times(tree.placed()))).toList());
        }
    }

    /** Whether every tree is as it ought to be, seen from where it was last readied for. */
    boolean settled() {
        return waiting == 0;
    }

    /** What stands for the cards near the eye where shadows are asked for. */
    void casting(final Pass pass, final Camera camera) {
        for (int one = 0; one < casts.size(); one++) {
            impostors.casting(pass, one, casts.get(one), spot, camera);
        }
    }

    /** All the cards in view, after everything that is not seen through and after the mass. */
    void seenThrough(final Pass pass, final Camera camera) {
        final Unseen unseen = new Unseen(camera);
        cells.values().stream().filter(cell -> cell.copies().count() > 0 && !unseen.of(cell.chosen().middle(),
                WinterSlabs.CELL)).sorted(Comparator.comparingDouble((Carded cell) -> -cell.chosen().middle().minus(
                        camera.eye()).length())).forEach(cell -> impostors.seenThrough(pass, cell.copies(), cell
                                .chosen().middle(), camera, cell.chosen().least(camera.eye()) > PLAINLY));
    }

    String said() {
        final double took = longest;
        longest = 0;
        final int[] many = cells.values().stream().mapToInt(cell -> cell.copies().count()).filter(some -> some > 0)
                .toArray();
        return String.format(Locale.ENGLISH, "%ncards within %.0f m: %,d trees in %d cells, %d waiting, %.1f ms at most"
                + " to find them; of %s", cards.value(), Arrays.stream(many).sum(), many.length, waiting, took,
                impostors.pictured());
    }

    @Override
    public void close() {
        new Closing(closing).closed();
    }
}
