package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.form.Layers;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.walk.Strewn;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.LongSupplier;

/**
 * A land's woods kept up with ground being cleared while they are looked at. Whoever clears ground counts each time
 * it does; when the count is another than the woods were last made for, the trees still standing and the woods'
 * picture of them are worked out again away from the card's thread, one working at a time, and handed over once
 * ready, with which cells and wider pieces of ground lost trees.
 */
final class WinterFelled {

    /** What was worked out: the trees left, their picture, and the cells and wider pieces that lost any. */
    record Worked(List<WoodDrawn.Planted> planted, Layers picture, Set<Long> cells, Set<Long> pieces) {
    }

    private final LongSupplier counted;
    private final WinterTrees stand;
    private final Strewn strewn;
    private final Relief land;
    private long seen;
    private List<WoodDrawn.Planted> planted = List.of();
    private Optional<CompletableFuture<Worked>> working = Optional.empty();

    WinterFelled(final LongSupplier counted, final WinterTrees stand, final Strewn strewn, final Relief land) {
        this.counted = counted;
        this.stand = stand;
        this.strewn = strewn;
        this.land = land;
        this.seen = counted.getAsLong();
    }

    /** The trees the woods are made of now. */
    void of(final List<WoodDrawn.Planted> all) {
        planted = all;
    }

    /** What has been worked out since it was last asked, if anything is ready; and a working begun where one is due. */
    Optional<Worked> ready(final WinterCells cells) {
        Optional<Worked> ready = Optional.empty();
        if (working.isPresent() && working.get().isDone()) {
            ready = Optional.of(working.get().join());
            planted = ready.get().planted();
            working = Optional.empty();
        }
        final long now = counted.getAsLong();
        if (working.isEmpty() && now != seen) {
            seen = now;
            final List<WoodDrawn.Planted> before = planted;
            working = Optional.of(CompletableFuture.supplyAsync(() -> worked(before, cells)));
        }
        return ready;
    }

    private long key(final WoodDrawn.Planted tree) {
        return Math.round(tree.placed().at(0, 3)) * 4_000_037L + Math.round(tree.placed().at(2, 3));
    }

    private Worked worked(final List<WoodDrawn.Planted> before, final WinterCells cells) {
        final List<WoodDrawn.Planted> left = stand.planted();
        final Set<Long> standing = new HashSet<>();
        left.forEach(tree -> standing.add(key(tree)));
        final Set<Long> lost = new HashSet<>();
        final Set<Long> pieces = new HashSet<>();
        for (final WoodDrawn.Planted tree : before) {
            if (!standing.contains(key(tree))) {
                lost.add(cells.cell(tree));
                pieces.add(cells.piece(tree));
            }
        }
        return new Worked(left, strewn.picture(left, land::high), lost, pieces);
    }
}
