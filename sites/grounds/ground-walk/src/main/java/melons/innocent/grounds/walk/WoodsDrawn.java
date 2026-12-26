package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Print;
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
import java.util.function.Function;

/**
 * A land's trees on the card, taken in cells of 250 m ({@link WoodCell}). A cell near the eye is every tree of it, a
 * copy of its sort where it stands; one further off is a single sheet draped over it that wears a bake of its trees
 * taken straight down ({@link WoodSheet}). A cell's bake is made or found kept while the place is drawn, the nearest
 * cell that wants one first, for a few thousandths of a second of each frame; until its sheet is on the card a cell is
 * its trees, and nothing drawn waits for it. Whoever asks whether all is ready ({@link #settled}), as a film does
 * before each of its frames, is waited for: the next readying then makes every sheet that view wants.
 *
 * <p>The bakes' pictures have room among all the baked pictures of the place, whatever wears them ({@link Gallery}),
 * the nearest first; where there is none for a cell it is its trees, and a cell whose picture has gone for something
 * nearer is its trees again until its bake is taken from where it is kept.
 *
 * <p>Options, all {@code -Dland.growth.}: {@code woods=real|baked|near} which way they are drawn, and {@code baked=}
 * how near a cell is every tree in {@code near}, metres, both also in the walk's window; {@code trees=} how far off
 * every tree is drawn where it is not baked, and {@code shadows=} how near trees cast shadows, metres; {@code points=}
 * a bake's points each way, {@code sheet=} metres from point to point of a sheet, {@code baking=} thousandths of a
 * second of each frame; {@code stand=}, sheets cast shadows too ({@link WoodHull}); {@code shade=}, what keeps the sun
 * from trees too far off to cast shadows on each other ({@link WoodShade}).
 *
 * <p>What a cell wears its bake on is one of several forms ({@link WoodForm}), and which goes by which way is chosen;
 * another chosen, all that was made for the one before is let go.
 */
final class WoodsDrawn implements AutoCloseable {

    /** A cell drawn as its sheet is its trees again only a tenth nearer, so that none goes to and fro. */
    private static final double BACK = 0.9;
    /** How many cells are looked up or made at once. */
    private static final int AT_ONCE = 12;
    private static final double METRE = 100;

    /** Which cell, by its column and row. */
    private record At(int column, int row) {
    }

    private final Card card;
    private final Laid laid;
    private final TreesFormed formed = new TreesFormed();
    private final double trees;
    /** How near a cell must be for its trees to cast shadows. */
    private final double shadows;
    private final double budget = number("land.growth.baking", 2);
    private final WoodHull hull = new WoodHull();
    private final WoodShade shade = WoodShade.NONE.asked();
    private final Dial shown = new Dial("Woods", WoodsShown.NEAR.all(), WoodsShown.NEAR.asked().ordinal());
    private final Dial near = new Dial("Every tree drawn out to, metres", 0, 4_000, number("land.growth.baked", 1_500));
    private final Map<Growing, Whole> wholes = new EnumMap<>(Growing.class);
    private final List<Wooded> cells = new ArrayList<>();
    private final Deque<Runnable> putting = new ArrayDeque<>();
    private final Looks looks;
    private final Gallery gallery;
    /** What stands in for the trees of a cell in each way of drawing them. */
    private final Function<WoodsShown, Optional<WoodForm>> forms;
    /** What stands in for the trees of a cell now, once any has, and what makes it and draws it. */
    private Optional<WoodForm> worn = Optional.empty();
    private WoodMaker maker;
    private Looked look;
    /** The trees shaded by their cells' pictures, where any are. */
    private Optional<WoodFar> far = Optional.empty();
    private long frame;
    private boolean settled;
    private boolean waited;
    private double longest;
    private Vec3 eye = new Vec3(0, 0, 0);

    WoodsDrawn(final Card card, final Laid laid, final Relief land, final List<Grown> all, final Gallery gallery,
               final Reach reach) {
        this(card, laid, land, all, gallery, reach, WoodsShown::form);
    }

    /** The same, what stands in for a cell in each way of drawing them being what {@code forms} says. */
    WoodsDrawn(final Card card, final Laid laid, final Relief land, final List<Grown> all, final Gallery gallery,
               final Reach reach, final Function<WoodsShown, Optional<WoodForm>> forms) {
        this.forms = forms;
        this.trees = reach.trees() * METRE + WoodCell.SIZE;
        this.shadows = reach.shadows() * METRE;
        this.gallery = gallery;
        this.card = card;
        this.laid = laid;
        this.looks = new Looks(card, laid);
        final Looked render = looks.of(new Surfaced().of(new Materials.Render()));
        final Map<At, Map<Growing, List<Grown>>> gathered = new LinkedHashMap<>();
        for (final Grown tree : all.stream().filter(one -> one.sort().tree()).toList()) {
            final WoodCell in = new WoodCell(land, tree.foot());
            gathered.computeIfAbsent(new At(in.column(), in.row()), cell -> new EnumMap<>(Growing.class))
                    .computeIfAbsent(tree.sort(), sort -> new ArrayList<>()).add(tree);
        }
        gathered.forEach((at, sorts) -> {
            final Map<Growing, Copies> copies = new EnumMap<>(Growing.class);
            int triangles = 0;
            for (final Map.Entry<Growing, List<Grown>> sort : sorts.entrySet()) {
                triangles += sort.getValue().size() * wholes.computeIfAbsent(sort.getKey(), made -> new Whole(card,
                        laid, formed.parts(made).stream().map(part -> new Whole.Piece(render, part.tint(), part.mesh(),
                                new Mat4())).toList())).triangles();
                final Mat4 back = new Mat4(shade.from(new WoodCell(land, at.column(), at.row())).times(-1));
                copies.put(sort.getKey(), card.copies(laid, sort.getValue().size()).filled(sort.getValue().stream().map(
                        one -> laid.copied(back.times(formed.placed(one)))).toList()));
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
        cells.forEach(cell -> cell.seenFrom(eye));
        final Optional<WoodForm> form = forms.apply(how);
        if (form.isEmpty() || cells.isEmpty()) {
            cells.forEach(cell -> cell.wished(false, false));
            cells.forEach(cell -> cell.baked(false, frame));
            settled = true;
            return;
        }
        final double reach = how.near() ? near.value() * METRE : 0;
        cells.sort(Comparator.comparingDouble(Wooded::away));
        if (!form.equals(worn)) {
            bared();
            opened(form.get());
        }
        cells.forEach(cell -> cell.wished(cell.away() >= (cell.worn() == frame - 1 ? reach * BACK : reach), beyond(cell,
                eye)));
        final long began = System.nanoTime();
        do {
            made(began);
            settled = cells.stream().noneMatch(cell -> cell.wanted() && cell.sheet().isEmpty());
            Thread.onSpinWait();
        } while (waited && !settled);
        waited = false;
        cells.forEach(cell -> cell.baked(cell.wished() && cell.sheet().isPresent(), frame));
        longest = frame > 1 ? Math.max(longest, (System.nanoTime() - began) / 1e6) : 0;
    }

    /** Whether the trees of a cell, drawn as such, go by its sheet: too far off to stand for rays themselves. */
    private boolean beyond(final Wooded cell, final Vec3 from) {
        final double away = cell.from(from);
        return (shade != WoodShade.NONE || hull.woods()) && away > shadows && away <= trees;
    }

    private void opened(final WoodForm form) {
        final int size = Integer.getInteger("land.growth.points", 128);
        worn = Optional.of(form);
        cells.forEach(cell -> cell.roomed(gallery.room(size, size, form.layers())));
        look = new Looked(card, new Look(laid.picturing(true), form.surface()), form.afar());
        maker = new WoodMaker(card, formed, form, size, (int) Math.round(WoodCell.SIZE / METRE / number(
                "land.growth.sheet", 5)));
        maker.warmed(cells.getFirst().cell());
        far = shade == WoodShade.NONE ? Optional.empty() : Optional.of(new WoodFar(card, laid, formed, form, shade));
    }

    /** All that was made of the form worn now let go, where there is any: each cell is its trees. */
    private void bared() {
        putting.clear();
        if (maker != null) {
            maker.close();
            maker = null;
        }
        for (final Wooded cell : cells) {
            if (cell.room() != null) {
                gallery.left(cell.room());
                cell.bared();
            }
        }
        far.ifPresent(WoodFar::close);
        far = Optional.empty();
        if (look != null) {
            look.close();
            look = null;
        }
        worn = Optional.empty();
    }

    /**
     * As much done as a frame has time for: cells begun, the nearest that wants its sheet first and, there being room
     * to spare for their pictures, the others after; what is made put on the card; and what is not kept baked.
     */
    private void made(final long began) {
        for (final Wooded cell : cells) {
            if (maker.busy() < AT_ONCE && cell.sheet().isEmpty() && !cell.asked() && cell.wanted()) {
                maker.begun(cell);
            }
        }
        for (final Wooded cell : cells) {
            if (maker.busy() < AT_ONCE && cell.sheet().isEmpty() && !cell.asked() && gallery.spare() > (maker.busy()
                    + putting.size() + 1) * cell.room().megabytes()) {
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
     * A cell's sheet to be put on the card, a step at a time: its picture, and the sheet itself, with which the cell
     * has it. Where there is no room for its picture, it is left to be asked again.
     */
    private void put(final WoodMaker.Ready ready) {
        final Wooded cell = ready.cell();
        final WoodMaker.Made made = ready.made();
        if (!cell.room().put(made.picture())) {
            cell.sheeted(Optional.empty());
            return;
        }
        putting.add(() -> cell.sheeted(Optional.of(new Wooded.Sheet(new Shaped(card, laid, made.mesh(), hull
                .sheets()),
                new Mat4(made.stands()), made.mesh().triangles()))));
    }

    /**
     * Every cell drawn, as its sheet or as its trees where they are near enough for trees; or, gathered for rays, what
     * stands for it: its trees near by, and further off its sheet, where it is asked to and has one.
     */
    void drawn(final Pass pass, final Camera camera) {
        for (final Wooded cell : cells) {
            final double away = cell.from(camera.eye());
            if (cell.baked() || pass.gathers() && hull.woods() && away > shadows && away <= trees && cell.sheet()
                    .isPresent()) {
                sheet(pass, camera, cell);
            } else if (away <= trees) {
                trees(pass, camera, cell, away <= shadows);
            }
        }
    }

    private void sheet(final Pass pass, final Camera camera, final Wooded cell) {
        final Wooded.Sheet sheet = cell.sheet().orElseThrow();
        look.drawn(pass, sheet.shape(), pass.gathers() ? hull.stands(sheet.stands()) : sheet.stands(), camera, 1,
                new Vec3(1, 1, 1), cell.room().print().orElseThrow().place());
    }

    /** Its trees, {@code near} enough to stand for rays; or shaded by its picture, where that is asked and there. */
    private void trees(final Pass pass, final Camera camera, final Wooded cell, final boolean near) {
        final Mat4 stands = new Mat4(shade.from(cell.cell()));
        final Optional<Print> worn = near || far.isEmpty() ? Optional.empty() : cell.room().print();
        cell.trees().forEach((sort, copies) -> worn.ifPresentOrElse(print -> far.orElseThrow().drawn(pass, camera, sort,
                copies.standing(false), stands, print.place()), () -> wholes.get(sort).drawn(pass, camera, copies
                        .standing(near), stands, 0)));
    }

    /** How many cells are drawn each way, in how much, and how the sheets came. */
    String said() {
        final long baked = cells.stream().filter(Wooded::baked).count();
        final long real = cells.stream().filter(cell -> !cell.baked() && cell.from(eye) <= trees).count();
        return cells.isEmpty() ? "" : String.format(Locale.ENGLISH, "%nwoods: %d cells every tree, %d baked, in %d"
                + " triangles; %d sheets on the card%s; the longest a picture was held for them %.1f ms",
                real, baked, cells.stream().filter(cell -> cell.baked() || cell.from(eye) <= trees).mapToLong(
                        Wooded::triangles).sum(), cells.stream().filter(cell -> cell.sheet().isPresent()).count(),
                maker == null ? "" : ", " + maker.said(), longest);
    }

    @Override
    public void close() {
        bared();
        cells.forEach(Wooded::close);
        cells.clear();
        wholes.values().forEach(Whole::close);
        wholes.clear();
        looks.close();
    }
}
