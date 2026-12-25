package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Within;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.Mantle;
import melons.innocent.plants.walk.Strewn;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * A land's bare woods on the card, round a place that draws the rest of it. The land is taken in cells of 250 m. A cell
 * near the eye is its trees one by one, each at the stage its distance calls for; one further off is a piece of the one
 * mass all of the land's woods are ({@link Mantle}), with its trees' trunks in it while they are wide enough to be
 * seen, and nearer than that its pines whole, each a solid thing where a bare crown is not.
 * The pieces are seen through, and drawn after everything that is not, the furthest first.
 *
 * <p>Where it is asked, the trees between are cards, each with its picture on it ({@link WinterRing}): then a tree goes
 * from one to the next at a distance of its own, and the mass is there only as far as trees are its own.
 */
final class WinterDrawn extends Within {

    private static final double METRE = 100;
    /** How far across the ground is whose trunks are drawn together. */
    private static final double TOGETHER = 50_000;
    /** How far on the mass is followed from where it is come to, at the most. */
    private static final double THROUGH = 15_000;
    private static final Vec3 WHITE = new Vec3(1, 1, 1);

    private final Laid laid;
    private final Wanted wanted;
    private final Dial near;
    private final Dial trunked;
    private final Dial pined;
    private final Map<Long, WinterCell> cells = new HashMap<>();
    private final List<WinterCell.Copied> standing = new ArrayList<>();
    private final List<AutoCloseable> closing = new ArrayList<>();
    private final Map<Mantle.Apart, Looked> looks = new EnumMap<>(Mantle.Apart.class);
    private final Mantle mantle;
    private final WinterSolids solids;
    private final Print print;
    private final WoodDrawn wood;
    /** The trees that are cards, where any are to be; and what the mass is over where all of its trees are. */
    private final Optional<WinterRing> ring;
    private final Optional<Looked> shade;
    private final int trees;
    private final double made;
    /** The cells drawn tree by tree now, and those drawn as the mass, the furthest first. */
    private List<Long> close = List.of();
    private List<WinterCell> far = List.of();

    WinterDrawn(final Card card, final Laid laid, final Place around, final Relief land, final WinterTrees stand,
                final Wanted wanted) {
        super(around);
        final long began = System.nanoTime();
        this.laid = laid;
        this.wanted = wanted;
        this.near = new Dial("Bare trees twig by twig within, metres", 0, 1_000, wanted.near());
        this.trunked = new Dial("Trunks in the mass of a wood within, metres", 0, 8_000, wanted.trunks());
        this.pined = new Dial("Pines one by one in it within, metres", 0, 8_000, wanted.pines());
        final List<WoodDrawn.Planted> planted = stand.planted();
        final List<WoodDrawn.Grown> grown = stand.grown();
        this.trees = planted.size();
        this.wood = kept(new WoodDrawn(card, laid, grown, wanted.every() ? planted : List.of(), wanted.every() ?
                Optional.of(Stage.FINE) : Optional.empty()));
        this.solids = kept(new WinterSolids(card, laid, grown));
        final double most = new Highest(land).found();
        this.mantle = new Mantle(grown, stand.shares(planted), land.side(), land.deep(), most);
        final boolean carded = wanted.cards() > 0 && !wanted.every();
        final Laid reading = laid.picturing(true);
        for (final Mantle.Apart apart : Mantle.Apart.values()) {
            looks.put(apart, kept(new Looked(card, new Look(reading, carded ? mantle.beyond(apart, wanted.ruled()) :
                    mantle.surface(apart, wanted.ruled())), mantle.afar())));
        }
        this.shade = carded ? Optional.of(kept(new Looked(card, new Look(reading, mantle.shade()), mantle.afar()))) :
                Optional.empty();
        this.ring = carded ? Optional.of(kept(new WinterRing(card, laid, grown, wanted.cards()))) : Optional.empty();
        this.print = kept(card.print(new Strewn(grown, land.side(), land.deep(), most).picture(planted, land::high)));
        if (!wanted.every()) {
            celled(card, land, planted);
        }
        this.made = (System.nanoTime() - began) / 1e9;
    }

    private <T extends AutoCloseable> T kept(final T one) {
        closing.add(one);
        return one;
    }

    private long key(final int column, final int row) {
        return row * 100_000L + column;
    }

    private void celled(final Card card, final Relief land, final List<WoodDrawn.Planted> planted) {
        final Map<Long, List<WoodDrawn.Planted>> gathered = new HashMap<>();
        planted.forEach(tree -> gathered.computeIfAbsent(key((int) Math.floor((tree.placed().at(0, 3) + land.side() / 2)
                / WinterSlabs.CELL), (int) Math.floor((tree.placed().at(2, 3) + land.deep() / 2) / WinterSlabs.CELL)),
                any -> new ArrayList<>()).add(tree));
        final Map<Long, List<WoodDrawn.Planted>> wider = new HashMap<>();
        planted.forEach(tree -> wider.computeIfAbsent(key((int) Math.floor(tree.placed().at(0, 3) / TOGETHER), (int)
                Math.floor(tree.placed().at(2, 3) / TOGETHER)), any -> new ArrayList<>()).add(tree));
        wider.values().forEach(all -> standing.add(massed(new Vec3((Math.floor(all.getFirst().placed().at(0, 3)
                / TOGETHER) + 0.5) * TOGETHER, 0, (Math.floor(all.getFirst().placed().at(2, 3) / TOGETHER) + 0.5)
                        * TOGETHER), all)));
        final WinterSlabs slabs = new WinterSlabs(land, mantle, planted);
        for (int row = 0; row * WinterSlabs.CELL < land.deep(); row++) {
            for (int column = 0; column * WinterSlabs.CELL < land.side(); column++) {
                final Optional<WinterSlabs.Slabs> of = slabs.of(column, row);
                if (of.isPresent()) {
                    cells.put(key(column, row), cell(card, column, row, gathered.getOrDefault(key(column, row),
                            List.of()), of));
                }
            }
        }
    }

    private WinterCell cell(final Card card, final int column, final int row, final List<WoodDrawn.Planted> own,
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

    @Override
    public List<Dial> dials() {
        final List<Dial> all = new ArrayList<>(super.dials());
        all.add(near);
        all.add(trunked);
        all.add(pined);
        ring.ifPresent(cards -> all.add(cards.dial()));
        return all;
    }

    @Override
    public boolean settled() {
        return super.settled() && ring.map(WinterRing::settled).orElse(true);
    }

    @Override
    public void loaded(final Camera camera) {
        super.loaded(camera);
        if (wanted.every()) {
            return;
        }
        final double reach = near.value() * METRE * (ring.isPresent() ? 1 + Ring.SPREAD : 1);
        final List<Long> now = cells.entrySet().stream().filter(cell -> cell.getValue().away(camera.eye()) < reach *
                (close.contains(cell.getKey()) ? 1.1 : 1)).map(Map.Entry::getKey).sorted().toList();
        final boolean other = !now.equals(close);
        close = now;
        final Supplier<List<WoodDrawn.Planted>> about = () -> now.stream().flatMap(cell -> cells.get(cell).trees()
                .stream()).toList();
        if (ring.isPresent()) {
            ring.get().readied(ring.get().now(near.value()), camera.eye(), Set.copyOf(now), about).ifPresent(
                    wood::replanted);
        } else if (other) {
            wood.replanted(about.get());
        }
        far = cells.entrySet().stream().filter(cell -> !now.contains(cell.getKey())).map(Map.Entry::getValue).sorted(
                Comparator.comparingDouble((WinterCell cell) -> cell.away(camera.eye())).reversed()).toList();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        super.drawn(pass, camera);
        if (wanted.every() || !close.isEmpty()) {
            wood.drawn(pass, camera);
        }
        if (pass.gathers()) {
            ring.ifPresent(cards -> cards.casting(pass, camera));
            if (wanted.hull()) {
                // what is seen through stands for no ray, so it stands as if it were of bark
                far.forEach(cell -> solids.barked(pass, cell.shape(), new Mat4(cell.slabs().orElseThrow().corner()
                        .minus(new Vec3(0, wanted.lower() * METRE, 0))), camera));
            }
            return;
        }
        final Unseen unseen = new Unseen(camera);
        for (final WinterCell cell : far) {
            if (within(cell, camera, pined.value()) && !unseen.of(cell.middle(), WinterSlabs.CELL)) {
                solids.needles(pass, cell.pines(), camera);
            }
        }
        for (final WinterCell.Copied some : standing) {
            final Vec3 from = some.middle().minus(camera.eye());
            if (Math.hypot(from.x(), from.z()) < trunked.value() * METRE + TOGETHER / 2 && !unseen.of(some.middle(),
                    TOGETHER)) {
                solids.trunks(pass, some, camera);
            }
        }
    }

    /** Whether a cell is within so many metres of the eye, and near enough for its trunks to be drawn. */
    private boolean within(final WinterCell cell, final Camera camera, final double metres) {
        return cell.away(camera.eye()) < Math.min(metres, trunked.value()) * METRE;
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        super.seenThrough(pass, camera);
        final Unseen unseen = new Unseen(camera);
        final Optional<Ring> now = ring.map(cards -> cards.now(near.value()));
        final Vec3 told = now.map(some -> mantle.within(some.from(), some.to())).orElse(WHITE);
        for (final WinterCell cell : far) {
            if (!unseen.of(cell.middle(), WinterSlabs.CELL)) {
                final boolean none = now.isPresent() && cell.away(camera.eye()) + 2 * WinterSlabs.CELL + THROUGH < now
                        .get().from();
                final Looked look = none ? shade.orElseThrow() : looks.get(within(cell, camera, pined.value()) ?
                        Mantle.Apart.EVERGREENS : within(cell, camera, trunked.value()) ? Mantle.Apart.TRUNKS :
                                Mantle.Apart.NOTHING);
                final Mat4 stands = new Mat4(cell.slabs().orElseThrow().corner());
                cell.between().forEach((way, side) -> {
                    if (close.contains(key(cell.column() + way.column(), cell.row() + way.row()))) {
                        look.drawn(pass, side, stands, camera, 1, told, print.place());
                    }
                });
                look.drawn(pass, cell.shape(), stands, camera, 1, told, print.place());
            }
        }
        ring.ifPresent(cards -> cards.seenThrough(pass, camera));
    }

    @Override
    public String said() {
        return super.said() + String.format(Locale.ENGLISH,
                "%nbare woods: %,d trees; %d cells tree by tree, %d as one mass;"
                + " made in %.1f s, its picture %.0f MB", trees, close.size(), far.size(), made, print.megabytes())
                + ring.map(WinterRing::said).orElse("");
    }

    @Override
    public void close() {
        new Closing(closing).closed();
        super.close();
    }
}
