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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.LongSupplier;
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
    /** How far on the mass is followed from where it is come to, at the most. */
    private static final double THROUGH = 15_000;
    private static final Vec3 WHITE = new Vec3(1, 1, 1);

    private final Laid laid;
    private final Wanted wanted;
    private final Dial near;
    private final Dial trunked;
    private final Dial pined;
    private final Card card;
    private final WinterCells cells;
    private final WinterFelled felled;
    private final List<AutoCloseable> closing = new ArrayList<>();
    private final Map<Mantle.Apart, Looked> looks = new EnumMap<>(Mantle.Apart.class);
    private final Mantle mantle;
    private final WinterSolids solids;
    private Print print;
    private final WoodDrawn wood;
    /** The trees that are cards, where any are to be; and what the mass is over where all of its trees are. */
    private final Optional<WinterRing> ring;
    private final Optional<Looked> shade;
    private int trees;
    private final double made;
    /** The cells drawn tree by tree now, and those drawn as the mass, the furthest first. */
    private List<Long> close = List.of();
    private List<WinterCell> far = List.of();

    WinterDrawn(final Card card, final Laid laid, final Place around, final Relief land, final WinterTrees stand,
                final Wanted wanted, final LongSupplier counted) {
        super(around);
        final long began = System.nanoTime();
        this.card = card;
        this.laid = laid;
        this.wanted = wanted;
        this.near = new Dial("Bare trees twig by twig within, metres", 0, 1_000, wanted.near()).ofFineness();
        this.trunked = new Dial("Trunks in the mass of a wood within, metres", 0, 8_000, wanted.trunks())
                .ofFineness();
        this.pined = new Dial("Pines one by one in it within, metres", 0, 8_000, wanted.pines()).ofFineness();
        final List<WoodDrawn.Grown> grown = stand.grown();
        final double most = new Highest(land).found();
        final Strewn strewn = new Strewn(grown, land.side(), land.deep(), most);
        this.felled = new WinterFelled(counted, stand, strewn, land);
        final List<WoodDrawn.Planted> planted = stand.planted();
        felled.of(planted);
        this.trees = planted.size();
        this.wood = kept(new WoodDrawn(card, laid, grown, wanted.every() ? planted : List.of(), wanted.every() ?
                Optional.of(Stage.FINE) : Optional.empty()));
        this.solids = kept(new WinterSolids(card, laid, grown));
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
        this.print = card.print(strewn.picture(planted, land::high));
        this.cells = kept(new WinterCells(card, laid, land, wanted, solids, ring));
        if (!wanted.every()) {
            cells.made(mantle, planted);
        }
        this.made = (System.nanoTime() - began) / 1e9;
    }

    private <T extends AutoCloseable> T kept(final T one) {
        closing.add(one);
        return one;
    }

    /** The woods made to be of the trees left, where ground has been cleared and that is worked out. */
    private void thinned() {
        felled.ready(cells).ifPresent(worked -> {
            print.close();
            print = card.print(worked.picture());
            trees = worked.planted().size();
            cells.felled(worked.planted(), worked.cells(), worked.pieces());
            ring.ifPresent(WinterRing::stale);
            close = List.of();
        });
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
        thinned();
        final double reach = near.value() * METRE * (ring.isPresent() ? 1 + Ring.SPREAD : 1);
        final Map<Long, WinterCell> every = cells.cells();
        final List<Long> now = every.entrySet().stream().filter(cell -> cell.getValue().away(camera.eye()) < reach *
                (close.contains(cell.getKey()) ? 1.1 : 1)).map(Map.Entry::getKey).sorted().toList();
        final boolean other = !now.equals(close);
        close = now;
        final Supplier<List<WoodDrawn.Planted>> about = () -> now.stream().flatMap(cell -> every.get(cell).trees()
                .stream()).toList();
        if (ring.isPresent()) {
            ring.get().readied(ring.get().now(near.value()), camera.eye(), Set.copyOf(now), about).ifPresent(
                    wood::replanted);
        } else if (other) {
            wood.replanted(about.get());
        }
        far = every.entrySet().stream().filter(cell -> !now.contains(cell.getKey())).map(Map.Entry::getValue).sorted(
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
        for (final WinterCell.Copied some : cells.standing().values()) {
            final Vec3 from = some.middle().minus(camera.eye());
            final double reach = trunked.value() * METRE + WinterCells.TOGETHER / 2;
            if (Math.hypot(from.x(), from.z()) < reach && !unseen.of(some.middle(),
                    WinterCells.TOGETHER)) {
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
                    if (close.contains(cells.key(cell.column() + way.column(), cell.row() + way.row()))) {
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
        print.close();
        super.close();
    }
}
