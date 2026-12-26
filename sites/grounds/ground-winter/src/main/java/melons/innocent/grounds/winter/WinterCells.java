package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.walk.Mantle;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * A land's bare woods cell by cell, on the card: each cell of 250 m with its slab, its trees and its pines, and the
 * trunks of each wider piece of ground drawn together. Where trees have been felled since, the cells and the pieces
 * that lost any are made again with those that are left, their slabs kept as they were: a slab is only room for the
 * mass, and how much wood there is in it is the woods' picture's to say.
 */
final class WinterCells implements AutoCloseable {

    /** How far across the ground is whose trunks are drawn together. */
    static final double TOGETHER = 50_000;

    private final Card card;
    private final Laid laid;
    private final Relief land;
    private final Wanted wanted;
    private final WinterSolids solids;
    private final Optional<WinterRing> ring;
    private final Map<Long, WinterCell> cells = new HashMap<>();
    private final Map<Long, WinterCell.Copied> standing = new HashMap<>();
    private final List<AutoCloseable> closing = new ArrayList<>();

    WinterCells(final Card card, final Laid laid, final Relief land, final Wanted wanted, final WinterSolids solids,
                final Optional<WinterRing> ring) {
        this.card = card;
        this.laid = laid;
        this.land = land;
        this.wanted = wanted;
        this.solids = solids;
        this.ring = ring;
    }

    private <T extends AutoCloseable> T kept(final T one) {
        closing.add(one);
        return one;
    }

    long key(final int column, final int row) {
        return row * 100_000L + column;
    }

    /** The cell a tree stands in. */
    long cell(final WoodDrawn.Planted tree) {
        return key((int) Math.floor((tree.placed().at(0, 3) + land.side() / 2) / WinterSlabs.CELL), (int) Math.floor(
                (tree.placed().at(2, 3) + land.deep() / 2) / WinterSlabs.CELL));
    }

    /** The wider piece of ground it stands on. */
    long piece(final WoodDrawn.Planted tree) {
        return key((int) Math.floor(tree.placed().at(0, 3) / TOGETHER), (int) Math.floor(tree.placed().at(2, 3)
                / TOGETHER));
    }

    Map<Long, WinterCell> cells() {
        return cells;
    }

    Map<Long, WinterCell.Copied> standing() {
        return standing;
    }

    /** All of it made, of the trees {@code planted}. */
    void made(final Mantle mantle, final List<WoodDrawn.Planted> planted) {
        final Map<Long, List<WoodDrawn.Planted>> gathered = new HashMap<>();
        planted.forEach(tree -> gathered.computeIfAbsent(cell(tree), any -> new ArrayList<>()).add(tree));
        final Map<Long, List<WoodDrawn.Planted>> wider = new HashMap<>();
        planted.forEach(tree -> wider.computeIfAbsent(piece(tree), any -> new ArrayList<>()).add(tree));
        wider.forEach((piece, all) -> standing.put(piece, massed(about(all.getFirst()), all)));
        final WinterSlabs slabs = new WinterSlabs(land, mantle, planted);
        for (int row = 0; row * WinterSlabs.CELL < land.deep(); row++) {
            for (int column = 0; column * WinterSlabs.CELL < land.side(); column++) {
                final Optional<WinterSlabs.Slabs> of = slabs.of(column, row);
                if (of.isPresent()) {
                    cells.put(key(column, row), cell(column, row, gathered.getOrDefault(key(column, row), List.of()),
                            of));
                }
            }
        }
    }

    /** The middle of the wider piece of ground a tree stands on. */
    private Vec3 about(final WoodDrawn.Planted tree) {
        return new Vec3((Math.floor(tree.placed().at(0, 3) / TOGETHER) + 0.5) * TOGETHER, 0, (Math.floor(tree.placed()
                .at(2, 3) / TOGETHER) + 0.5) * TOGETHER);
    }

    private WinterCell cell(final int column, final int row, final List<WoodDrawn.Planted> own,
                            final Optional<WinterSlabs.Slabs> slabs) {
        final Map<WinterSlabs.Way, Shaped> between = new EnumMap<>(WinterSlabs.Way.class);
        slabs.orElseThrow().between().forEach((way, mesh) -> between.put(way, kept(new Shaped(card, laid, mesh,
                false))));
        final WinterCell cell = new WinterCell(column, row, own, slabs, kept(new Shaped(card, laid, slabs.orElseThrow()
                .mesh(), wanted.hull())), between, massed(slabs.orElseThrow().corner(), own.stream().filter(
                        solids::needled).toList()));
        ring.ifPresent(cards -> cards.cell(key(column, row), cell.middle(), own));
        return cell;
    }

    /** {@code all} as copies for the mass, of which, where some are cards, only the others are drawn. */
    private WinterCell.Copied massed(final Vec3 middle, final List<WoodDrawn.Planted> all) {
        final WinterCell.Copied copied = solids.copied(middle, all);
        ring.ifPresent(cards -> cards.massed(solids, copied, all));
        return copied;
    }

    /**
     * The cells and the wider pieces named made again of the trees that are left, {@code planted} being all there
     * now are.
     */
    void felled(final List<WoodDrawn.Planted> planted, final Set<Long> lost, final Set<Long> pieces) {
        final Map<Long, List<WoodDrawn.Planted>> gathered = new HashMap<>();
        final Map<Long, List<WoodDrawn.Planted>> wider = new HashMap<>();
        for (final WoodDrawn.Planted tree : planted) {
            if (lost.contains(cell(tree))) {
                gathered.computeIfAbsent(cell(tree), any -> new ArrayList<>()).add(tree);
            }
            if (pieces.contains(piece(tree))) {
                wider.computeIfAbsent(piece(tree), any -> new ArrayList<>()).add(tree);
            }
        }
        for (final long key : lost) {
            final WinterCell was = cells.get(key);
            if (was != null) {
                final List<WoodDrawn.Planted> own = gathered.getOrDefault(key, List.of());
                ring.ifPresent(cards -> {
                    cards.unmassed(was.pines());
                    cards.uncelled(key);
                    cards.cell(key, was.middle(), own);
                });
                cells.put(key, new WinterCell(was.column(), was.row(), own, was.slabs(), was.shape(), was.between(),
                        massed(was.slabs().orElseThrow().corner(), own.stream().filter(solids::needled).toList())));
            }
        }
        for (final long piece : pieces) {
            final WinterCell.Copied was = standing.remove(piece);
            if (was != null) {
                ring.ifPresent(cards -> cards.unmassed(was));
                final List<WoodDrawn.Planted> all = wider.getOrDefault(piece, List.of());
                if (!all.isEmpty()) {
                    standing.put(piece, massed(was.middle(), all));
                }
            }
        }
    }

    @Override
    public void close() {
        new Closing(closing).closed();
    }
}
