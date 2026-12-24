package melons.innocent.grounds.winter;

import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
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
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Within;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Pruned;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.Barks;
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
import java.util.stream.IntStream;

/**
 * A land's bare woods on the card, round a place that draws the rest of it. The land is taken in cells of 250 m. A cell
 * near the eye is its trees one by one, each at the stage its distance calls for; one further off is a piece of the one
 * mass all of the land's woods are ({@link Mantle}), with its trees' trunks in it while they are wide enough to be
 * seen.
 * The pieces are seen through, and drawn after everything that is not, the furthest first.
 */
final class WinterDrawn extends Within {

    private static final double METRE = 100;
    /** How far across the ground is whose trunks are drawn together. */
    private static final double TOGETHER = 50_000;
    private static final Vec3 WHITE = new Vec3(1, 1, 1);

    /**
     * The trunks of some cells together, half a kilometre each way: copies of each grown tree's, about a spot among
     * them.
     */
    private record Trunks(Vec3 middle, Map<Integer, Copies> copies) {
    }

    /**
     * Whether whoever looks can see nothing of what is within {@code reach} of a spot, over the ground: it is far
     * aside of
     * the way they look, or behind them. Never said of what is close by, nor to who looks steeply up or down.
     */
    private record Unseen(Camera camera) {

        /** The cosine of how far aside the widest picture shows anything, and how level a look has to be. */
        private static final double ASIDE = 0.55;
        private static final double LEVEL = 0.8;

        private boolean of(final Vec3 spot, final double reach) {
            final double level = Math.hypot(camera.ahead().x(), camera.ahead().z());
            final double x = spot.x() - camera.eye().x() + 2 * reach * camera.ahead().x();
            final double z = spot.z() - camera.eye().z() + 2 * reach * camera.ahead().z();
            return level > LEVEL && (x * camera.ahead().x() + z * camera.ahead().z()) / level < ASIDE * Math.hypot(x,
                    z);
        }
    }

    /** How high a land is at its highest, and a little more: asked at every ten metres of it. */
    private record Highest(Relief land) {

        private double found() {
            final int columns = (int) (land.side() / 1_000) + 1;
            return 1_000 + IntStream.range(0, columns * ((int) (land.deep() / 1_000) + 1)).parallel().mapToDouble(at
                    -> land
                    .high(at % columns * 1_000 - land.side() / 2, at / columns * 1_000.0 - land.deep() / 2)).max()
                    .orElseThrow();
        }
    }

    /** One cell: its trees and its slab. */
    private record Cell(int column, int row, List<WoodDrawn.Planted> trees, Optional<WinterSlabs.Slabs> slabs, Shaped
            shape,
                        Map<WinterSlabs.Way, Shaped> between) {

        /** How far {@code eye} is from the nearest of it. */
        private double away(final Vec3 eye) {
            final Vec3 from = eye.minus(slabs.orElseThrow().corner());
            return new Vec3(from.x() - Math.clamp(from.x(), 0, WinterSlabs.CELL), Math.max(0, from.y() -
                    slabs.orElseThrow()
                    .top()), from.z() - Math.clamp(from.z(), 0, WinterSlabs.CELL)).length();
        }

        private Vec3 middle() {
            return slabs.orElseThrow().corner().plus(new Vec3(WinterSlabs.CELL / 2, 0, WinterSlabs.CELL / 2));
        }
    }

    private final Laid laid;
    private final Wanted wanted;
    private final Dial near;
    private final Dial trunked;
    private final Map<Long, Cell> cells = new HashMap<>();
    private final List<Trunks> standing = new ArrayList<>();
    private final List<Runnable> closing = new ArrayList<>();
    private final List<Kind> kinds;
    private final List<Shaped> trunks = new ArrayList<>();
    private final Map<Kind, Looked> barks = new EnumMap<>(Kind.class);
    private final Looked bare;
    private final Looked whole;
    private final Print print;
    private final WoodDrawn wood;
    private final int trees;
    private final double made;
    /** The cells drawn tree by tree now, and those drawn as the mass, the furthest first. */
    private List<Long> close = List.of();
    private List<Cell> far = List.of();

    WinterDrawn(final Card card, final Laid laid, final Place around, final Relief land, final WinterTrees stand,
                final Wanted wanted) {
        super(around);
        final long began = System.nanoTime();
        this.laid = laid;
        this.wanted = wanted;
        this.near = new Dial("Bare trees twig by twig within, metres", 0, 1_000, wanted.near());
        this.trunked = new Dial("Trunks in the mass of a wood within, metres", 0, 8_000, wanted.trunks());
        final List<WoodDrawn.Planted> planted = stand.planted();
        final List<WoodDrawn.Grown> grown = stand.grown();
        this.trees = planted.size();
        this.kinds = grown.stream().map(WoodDrawn.Grown::kind).toList();
        this.wood = kept(new WoodDrawn(card, laid, grown, wanted.every() ? planted : List.of(), wanted.every() ?
                Optional.of(
                Stage.FINE) : Optional.empty()), WoodDrawn::close);
        for (final WoodDrawn.Grown one : grown) {
            trunks.add(kept(new Shaped(card, laid, new Pruned(one.tree(), Stage.WHOLE).wood(), false), Shaped::close));
            barks.computeIfAbsent(one.kind(), kind -> kept(new Looked(card, new Look(laid, new Shades().of(new
                    Barks().of(
                    kind)))), Looked::close));
        }
        final double most = new Highest(land).found();
        final Mantle mantle = new Mantle(grown, stand.shares(planted), land.side(), land.deep(), most);
        final Laid reading = laid.picturing(true);
        this.bare = kept(new Looked(card, new Look(reading, mantle.surface(true, wanted.ruled())), mantle.afar()),
                Looked::close);
        this.whole = kept(new Looked(card, new Look(reading, mantle.surface(false, wanted.ruled())), mantle.afar()),
                Looked::close);
        this.print = kept(card.print(new Strewn(grown, land.side(), land.deep(), most).picture(planted,
                land::high)), Print::close);
        if (!wanted.every()) {
            celled(card, land, mantle, planted);
        }
        this.made = (System.nanoTime() - began) / 1e9;
    }

    private <T> T kept(final T one, final java.util.function.Consumer<T> closes) {
        closing.add(() -> closes.accept(one));
        return one;
    }

    private long key(final int column, final int row) {
        return row * 100_000L + column;
    }

    private void celled(final Card card, final Relief land, final Mantle mantle, final List<WoodDrawn.Planted>
            planted) {
        final Map<Long, List<WoodDrawn.Planted>> gathered = new HashMap<>();
        planted.forEach(tree -> gathered.computeIfAbsent(key((int) Math.floor((tree.placed().at(0, 3) + land.side() / 2)
                / WinterSlabs.CELL), (int) Math.floor((tree.placed().at(2, 3) + land.deep() / 2) / WinterSlabs.CELL)),
                any -> new ArrayList<>()).add(tree));
        final Map<Long, List<WoodDrawn.Planted>> wider = new HashMap<>();
        planted.forEach(tree -> wider.computeIfAbsent(key((int) Math.floor(tree.placed().at(0, 3) / TOGETHER), (int)
                Math
                .floor(tree.placed().at(2, 3) / TOGETHER)), any -> new ArrayList<>()).add(tree));
        wider.values().forEach(all -> standing.add(trunks(card, new Vec3((Math.floor(all.getFirst().placed().at(0, 3)
                / TOGETHER) + 0.5) * TOGETHER, 0, (Math.floor(all.getFirst().placed().at(2, 3) / TOGETHER) + 0.5)
                        * TOGETHER), all)));
        final WinterSlabs slabs = new WinterSlabs(land, mantle, planted);
        for (int row = 0; row * WinterSlabs.CELL < land.deep(); row++) {
            for (int column = 0; column * WinterSlabs.CELL < land.side(); column++) {
                final Optional<WinterSlabs.Slabs> of = slabs.of(column, row);
                if (of.isPresent()) {
                    cells.put(key(column, row), cell(card, column, row, gathered.getOrDefault(key(column, row),
                            List.of()),
                            of));
                }
            }
        }
    }

    private Cell cell(final Card card, final int column, final int row, final List<WoodDrawn.Planted> own,
                      final Optional<WinterSlabs.Slabs> slabs) {
        final Map<WinterSlabs.Way, Shaped> between = new EnumMap<>(WinterSlabs.Way.class);
        slabs.orElseThrow().between().forEach((way, mesh) -> between.put(way, kept(new Shaped(card, laid, mesh, false),
                Shaped::close)));
        return new Cell(column, row, own, slabs, kept(new Shaped(card, laid, slabs.orElseThrow().mesh(), wanted.hull()),
                Shaped::close), between);
    }

    private Trunks trunks(final Card card, final Vec3 middle, final List<WoodDrawn.Planted> all) {
        final Mat4 back = new Mat4(middle.times(-1));
        final Map<Integer, Copies> copies = new HashMap<>();
        for (int which = 0; which < trunks.size(); which++) {
            final int one = which;
            final List<Filling> own = all.stream().filter(tree -> tree.grown() == one).map(tree ->
                    laid.copied(back.times(
                    tree.placed()))).toList();
            if (!own.isEmpty()) {
                copies.put(which, kept(card.copies(laid, own.size()).filled(own).standing(false), Copies::close));
            }
        }
        return new Trunks(middle, copies);
    }

    @Override
    public List<Dial> dials() {
        final List<Dial> all = new ArrayList<>(super.dials());
        all.add(near);
        all.add(trunked);
        return all;
    }

    @Override
    public void loaded(final Camera camera) {
        super.loaded(camera);
        if (wanted.every()) {
            return;
        }
        final double reach = near.value() * METRE;
        final List<Long> now = cells.entrySet().stream().filter(cell -> cell.getValue().away(camera.eye()) < reach *
                (close
                .contains(cell.getKey()) ? 1.1 : 1)).map(Map.Entry::getKey).sorted().toList();
        if (!now.equals(close)) {
            close = now;
            wood.replanted(now.stream().flatMap(cell -> cells.get(cell).trees().stream()).toList());
        }
        far = cells.entrySet().stream().filter(cell -> !now.contains(cell.getKey())).map(Map.Entry::getValue).sorted(
                Comparator.comparingDouble((Cell cell) -> cell.away(camera.eye())).reversed()).toList();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        super.drawn(pass, camera);
        if (wanted.every() || !close.isEmpty()) {
            wood.drawn(pass, camera);
        }
        if (pass.gathers()) {
            if (wanted.hull()) {
                // what is seen through stands for no ray, so it stands as if it were of bark
                far.forEach(cell -> barks.get(kinds.getFirst()).drawn(pass, cell.shape(), new Mat4(cell.slabs()
                        .orElseThrow().corner().minus(new Vec3(0, wanted.lower() * METRE, 0))), camera, 1));
            }
            return;
        }
        final Unseen unseen = new Unseen(camera);
        for (final Trunks some : standing) {
            final Vec3 from = some.middle().minus(camera.eye());
            if (Math.hypot(from.x(), from.z()) < trunked.value() * METRE + TOGETHER / 2 && !unseen.of(some.middle(),
                    TOGETHER)) {
                some.copies().forEach((which, copies) -> barks.get(kinds.get(which)).drawn(pass, trunks.get(which),
                        new Mat4(some.middle()), camera, 1, WHITE, copies));
            }
        }
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        super.seenThrough(pass, camera);
        final Unseen unseen = new Unseen(camera);
        for (final Cell cell : far) {
            if (!unseen.of(cell.middle(), WinterSlabs.CELL)) {
                final Looked look = cell.away(camera.eye()) < trunked.value() * METRE ? bare : whole;
                final Mat4 stands = new Mat4(cell.slabs().orElseThrow().corner());
                cell.between().forEach((way, side) -> {
                    if (close.contains(key(cell.column() + way.column(), cell.row() + way.row()))) {
                        look.drawn(pass, side, stands, camera, 1, WHITE, print.place());
                    }
                });
                look.drawn(pass, cell.shape(), stands, camera, 1, WHITE, print.place());
            }
        }
    }

    @Override
    public String said() {
        return super.said() + String.format(Locale.ENGLISH,
                "%nbare woods: %,d trees; %d cells tree by tree, %d as one mass;"
                + " made in %.1f s, its picture %.0f MB", trees, close.size(), far.size(), made, print.megabytes());
    }

    @Override
    public void close() {
        closing.reversed().forEach(Runnable::run);
        closing.clear();
        super.close();
    }
}
