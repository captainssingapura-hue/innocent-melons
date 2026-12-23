package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Pictures;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Growing;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * A land's trees on the card, taken in cells of 250 m ({@link WoodCell}). A cell near the eye is every tree of it, a
 * copy of its sort where it stands; one further off is a single sheet draped over it that wears a bake of its trees
 * taken straight down ({@link WoodSheet}). A cell's bake is made or found kept while the place is drawn, the nearest
 * cell that wants one first, for a few thousandths of a second of each frame; until its sheet is on the card a cell is
 * its trees, and nothing drawn waits for it. Whoever asks whether all is ready ({@link #settled}), as a film does
 * before each of its frames, is waited for: the next readying then makes every sheet that view wants.
 *
 * <p>The bakes' pictures are slots of one stack as large as its budget lets it be; where a land has more cells than
 * there are slots, a cell that wants one has that of the cell drawn as its sheet longest ago, and that one's bake is
 * taken from where it is kept again when it is wanted.
 *
 * <p>Options, all {@code -Dland.growth.}: {@code woods=real|baked|near} which way they are drawn, and {@code baked=}
 * how near a cell is every tree in {@code near}, metres, both also in the walk's window; {@code trees=} how far off
 * every tree is drawn where it is not baked, and {@code shadows=} how near trees cast shadows, metres; {@code points=}
 * a bake's points each way, {@code sheet=} metres from point to point of a sheet, {@code budget=} megabytes of
 * pictures, {@code baking=} thousandths of a second of each frame; {@code stand=true}, sheets cast shadows too.
 */
final class WoodsDrawn implements AutoCloseable {

    /** A cell drawn as its sheet is its trees again only a tenth nearer, so that none goes to and fro. */
    private static final double BACK = 0.9;
    /** How many cells are looked up or made at once. */
    private static final int AT_ONCE = 12;
    private static final double METRE = 100;
    /** How many pictures a card is sure to keep in a stack. */
    private static final int LAYERS = 2_048;

    /** Which cell, by its column and row. */
    private record At(int column, int row) {
    }

    private final Card card;
    private final Laid laid;
    private final TreesFormed formed = new TreesFormed();
    private final WoodWorn worn = new WoodWorn();
    private final double trees = number("land.growth.trees", 4_000) * METRE + WoodCell.SIZE;
    /** How near a cell must be for its trees to cast shadows. */
    private final double shadows = number("land.growth.shadows", 300) * METRE;
    private final double budget = number("land.growth.baking", 2);
    private final boolean standing = Boolean.getBoolean("land.growth.stand");
    private final Dial shown = new Dial("Woods", WoodsShown.NEAR.all(), WoodsShown.NEAR.asked().ordinal());
    private final Dial near = new Dial("Every tree drawn out to, metres", 0, 4_000, number("land.growth.baked", 1_500));
    private final Map<Growing, Whole> wholes = new EnumMap<>(Growing.class);
    private final List<Wooded> cells = new ArrayList<>();
    private final Deque<Integer> slots = new ArrayDeque<>();
    private final Deque<Runnable> putting = new ArrayDeque<>();
    private final Looks looks;
    private WoodMaker maker;
    private Pictures stack;
    private Looked look;
    private long frame;
    private boolean settled;
    private boolean waited;
    private double longest;
    private Vec3 eye = new Vec3(0, 0, 0);

    WoodsDrawn(final Card card, final Laid laid, final Relief land, final List<Grown> all) {
        this.card = card;
        this.laid = laid;
        this.looks = new Looks(card, laid);
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final Map<At, Map<Growing, List<Grown>>> gathered = new LinkedHashMap<>();
        all.stream().filter(one -> one.sort().tree()).forEach(tree -> gathered.computeIfAbsent(new At((int) Math.floor(
                tree.foot().across() / WoodCell.SIZE), (int) Math.floor(tree.foot().along() / WoodCell.SIZE)),
                        cell -> new EnumMap<>(Growing.class)).computeIfAbsent(tree.sort(), sort -> new ArrayList<>())
                                .add(tree));
        gathered.forEach((at, sorts) -> {
            final Map<Growing, Copies> copies = new EnumMap<>(Growing.class);
            int triangles = 0;
            for (final Map.Entry<Growing, List<Grown>> sort : sorts.entrySet()) {
                triangles += sort.getValue().size() * wholes.computeIfAbsent(sort.getKey(), made -> new Whole(card,
                        laid, formed.parts(made).stream().map(part -> new Whole.Piece(render, part.tint(), part.mesh(),
                                new Mat4())).toList())).triangles();
                copies.put(sort.getKey(), card.copies(laid, sort.getValue().size()).filled(sort.getValue().stream().map(
                        one -> new Filling(laid.copy()).with("copied", formed.placed(one).columns())).toList()));
            }
            cells.add(new Wooded(new WoodCell(land, at.column(), at.row()), copies, triangles, sorts.values().stream()
                    .flatMap(List::stream).mapToDouble(tree -> tree.foot().up()).max().orElseThrow()));
        });
    }

    private double number(final String option, final double otherwise) {
        return Double.parseDouble(System.getProperty(option, Double.toString(otherwise)));
    }

    /** Its lists and sliders in the walk's window. */
    List<Dial> dials() {
        return cells.isEmpty() ? List.of() : List.of(shown, near);
    }

    /** The stack its sheets wear pictures of, where any has been wanted. */
    Optional<Pictures> pictures() {
        return Optional.ofNullable(stack);
    }

    /** Whether every cell that the last view wants drawn as its sheet has one. */
    boolean settled() {
        waited |= !settled;
        return settled;
    }

    /** What is drawn of each cell from {@code from} settled, and a little done toward what is still wanted. */
    void readied(final Vec3 from) {
        eye = from;
        frame++;
        final WoodsShown how = WoodsShown.values()[shown.step()];
        if (how == WoodsShown.REAL || cells.isEmpty()) {
            cells.forEach(cell -> cell.seenFrom(eye));
            cells.forEach(cell -> cell.baked(false, frame));
            settled = true;
            return;
        }
        final double reach = how == WoodsShown.BAKED ? 0 : near.value() * METRE;
        cells.forEach(cell -> cell.seenFrom(eye));
        cells.sort(Comparator.comparingDouble(Wooded::away));
        if (maker == null) {
            opened();
        }
        // the nearest of those far enough off, as many as there are slots for
        int room = stack.layers() / worn.layers();
        for (final Wooded cell : cells) {
            cell.wanted(room > 0 && cell.away() >= (cell.worn() == frame - 1 ? reach * BACK : reach));
            room -= cell.wanted() ? 1 : 0;
        }
        final long began = System.nanoTime();
        do {
            made(began);
            settled = cells.stream().noneMatch(cell -> cell.wanted() && cell.sheet().isEmpty());
            Thread.onSpinWait();
        } while (waited && !settled);
        waited = false;
        cells.forEach(cell -> cell.baked(cell.wanted() && cell.sheet().isPresent(), frame));
        longest = frame > 1 ? Math.max(longest, (System.nanoTime() - began) / 1e6) : 0;
    }

    private void opened() {
        final int size = Integer.getInteger("land.growth.points", 128);
        // a picture with its halved sizes takes a third again
        final double each = worn.layers() * 4.0 * size * size * 4 / 3 / 1e6;
        final int most = Math.clamp((long) (number("land.growth.budget", 200) / each), 1, Math.min(cells
                .size(), LAYERS / worn.layers()));
        stack = card.pictures(size, most * worn.layers());
        IntStream.range(0, most).forEach(slots::add);
        look = new Looked(card, new Look(laid.picturing(true), worn.surface()), worn.afar());
        maker = new WoodMaker(card, formed, worn, size, (int) Math.round(WoodCell.SIZE / METRE / number(
                "land.growth.sheet", 5)));
        maker.warmed(cells.getFirst().cell());
    }

    /**
     * As much done as a frame has time for: cells begun, the nearest that wants its sheet first and, there being slots
     * to spare, the others after; what is made put on the card; and what is not kept baked.
     */
    private void made(final long began) {
        for (final Wooded cell : cells) {
            if (maker.busy() < AT_ONCE && cell.sheet().isEmpty() && !cell.asked() && cell.wanted()) {
                maker.begun(cell);
            }
        }
        for (final Wooded cell : cells) {
            if (maker.busy() < Math.min(AT_ONCE, slots.size()) && cell.sheet().isEmpty() && !cell.asked()) {
                maker.begun(cell);
            }
        }
        boolean more = true;
        while (more && (waited || (System.nanoTime() - began) / 1e6 < budget)) {
            if (putting.isEmpty()) {
                maker.ready().ifPresent(this::put);
            }
            final Runnable step = putting.poll();
            if (step != null) {
                step.run();
            }
            more = step != null || maker.stepped();
        }
    }

    /**
     * A cell's sheet to be put on the card in a slot of its own, a step at a time: each of its pictures, and the sheet
     * itself, with which the cell has it. Where there is no slot for it, it is left to be asked again.
     */
    private void put(final WoodMaker.Ready ready) {
        if (slots.isEmpty() && ready.cell().wanted()) {
            cells.stream().filter(cell -> cell.sheet().isPresent() && !cell.wanted()).min(Comparator.comparingLong(
                    Wooded::worn)).ifPresent(this::let);
        }
        if (slots.isEmpty()) {
            ready.cell().sheeted(Optional.empty());
            return;
        }
        final int slot = slots.remove();
        final WoodMaker.Made made = ready.made();
        IntStream.range(0, made.pictures().size()).forEach(layer -> putting.add(() -> stack.filled(slot * worn.layers()
                + layer, made.pictures().get(layer))));
        putting.add(() -> ready.cell().sheeted(Optional.of(new Wooded.Sheet(new Shaped(card, laid, made.mesh(),
                standing), new Mat4(made.stands()), slot, made.mesh().triangles()))));
    }

    /** A cell's sheet let go, and its slot free. */
    private void let(final Wooded cell) {
        cell.sheet().ifPresent(sheet -> {
            sheet.shape().close();
            slots.add(sheet.slot());
        });
        cell.sheeted(Optional.empty());
    }

    /** Every cell drawn, as its sheet or as its trees where they are near enough for trees. */
    void drawn(final Pass pass, final Camera camera) {
        for (final Wooded cell : cells) {
            if (cell.baked()) {
                final Wooded.Sheet sheet = cell.sheet().orElseThrow();
                look.drawn(pass, sheet.shape(), sheet.stands(), camera, 1, new Vec3(1, 1, 1), sheet.slot() * worn
                        .layers());
            } else if (cell.from(camera.eye()) <= trees) {
                cell.trees().forEach((sort, copies) -> wholes.get(sort).drawn(pass, camera, copies.standing(cell.from(
                        camera.eye()) <= shadows)));
            }
        }
    }

    /** How many cells are drawn each way, in how much, and how the sheets came. */
    String said() {
        final long baked = cells.stream().filter(Wooded::baked).count();
        final long real = cells.stream().filter(cell -> !cell.baked() && cell.from(eye) <= trees).count();
        return cells.isEmpty() ? "" : String.format(Locale.ENGLISH, "%nwoods: %d cells every tree, %d baked, in %d"
                + " triangles; %d sheets on the card of %d there is room for%s; the longest a picture was held for"
                + " them %.1f ms", real, baked, cells.stream().filter(cell -> cell.baked() || cell.from(eye) <= trees)
                        .mapToLong(Wooded::triangles).sum(), cells.stream().filter(cell -> cell.sheet().isPresent())
                                .count(), stack == null ? 0 : stack.layers() / worn.layers(), maker == null ? "" : ", "
                                        + maker.said(), longest);
    }

    @Override
    public void close() {
        if (maker != null) {
            maker.close();
            maker = null;
        }
        cells.forEach(Wooded::close);
        cells.clear();
        wholes.values().forEach(Whole::close);
        wholes.clear();
        if (look != null) {
            look.close();
            look = null;
        }
        if (stack != null) {
            stack.close();
            stack = null;
        }
        looks.close();
    }
}
