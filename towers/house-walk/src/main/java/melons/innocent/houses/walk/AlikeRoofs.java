package melons.innocent.houses.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.Tiled;
import melons.innocent.towers.walk.StoodAt;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Function;

/**
 * Roofs tiled alike in one clay, on the card, each wherever its house is. A roof is drawn in one of three forms: every
 * tile of it; the tiles of its outline, and over the field between them the sheets that wear their bake; or, furthest
 * off, sheets over the whole of its slopes that wear the same. Each form's meshes are put on the card when first there
 * is a roof to be drawn with them, and stay.
 */
final class AlikeRoofs implements AutoCloseable {

    /** The forms a roof is drawn in, the nearest first. */
    private enum Form { TILES, OUTLINED, SHEETED }

    /** A roof drawn in a further form is drawn in a nearer one again a tenth nearer, so that none goes to and fro. */
    private static final double BACK = 0.9;

    private final Card card;
    private final Laid laid;
    private final Tiled tiles;
    private final Slope slope;
    private final Function<Material, Looked> looks;
    private final List<Roofs.Roof> roofs = new ArrayList<>();
    private final Whole edges;
    private final Copies outlined;
    private final Copies near;
    private final Copies far;
    private final Copies further;
    private Whole field;
    private Shaped sheets;
    private Shaped covers;
    private List<Frame> stood = List.of();
    /** The form each of them would be drawn in, and the one it is. */
    private List<Form> wished = List.of();
    private List<Form> drawn = List.of();
    private boolean filled;

    AlikeRoofs(final Card card, final Laid laid, final Tiled tiles, final Function<Material, Looked> looks) {
        this.card = card;
        this.laid = laid;
        this.tiles = tiles;
        this.slope = new Slope(tiles);
        this.looks = looks;
        this.edges = whole(new TilesFormed(tiles).edges());
        this.outlined = card.copies(laid, 1);
        this.near = card.copies(laid, 1);
        this.far = card.copies(laid, 1);
        this.further = card.copies(laid, 1);
    }

    void on(final Roofs.Roof roof) {
        roofs.add(roof);
    }

    Slope slope() {
        return slope;
    }

    private Whole whole(final Mesh of) {
        final Cover cover = tiles.clay().cover();
        return new Whole(card, laid, List.of(new Whole.Piece(looks.apply((Material) cover.material()), new Vec3(cover
                .red(), cover.green(), cover.blue()), of, new Mat4())));
    }

    private List<Frame> frames(final Scene scene) {
        return roofs.stream().map(roof -> roof.stands().orElseGet(() -> scene.frame(new Path(roof.house())))).toList();
    }

    /**
     * Which form each of them would be drawn in seen from {@code eye}, as {@code shown} says, near being nearer than
     * {@code within} centimetres and an outline laid as far as {@code outline}, each roof where {@code scene} has its
     * house: how far off the nearest of those is that would wear a bake; none, where none would.
     */
    OptionalDouble wished(final Scene scene, final Vec3 eye, final Shown shown, final double within,
                          final double outline) {
        final List<Form> forms = new ArrayList<>();
        final List<Frame> frames = frames(scene);
        double nearest = Double.MAX_VALUE;
        for (int one = 0; one < roofs.size(); one++) {
            final double far = far(frames.get(one), eye);
            final Form before = one < wished.size() ? wished.get(one) : Form.TILES;
            final boolean baked = shown == Shown.BAKED || shown == Shown.NEAR && far > (before == Form.TILES ? within
                    : within * BACK);
            final Form form = !baked ? Form.TILES : far > (before == Form.SHEETED ? outline * BACK : outline)
                    ? Form.SHEETED : Form.OUTLINED;
            forms.add(form);
            nearest = baked ? Math.min(nearest, far) : nearest;
        }
        wished = forms;
        return nearest == Double.MAX_VALUE ? OptionalDouble.empty() : OptionalDouble.of(nearest);
    }

    /**
     * Made ready for a frame: each roof where {@code scene} has its house; those that would be drawn by their sheets
     * drawn so where {@code slopes} have the picture they wear on the card, and else by their tiles.
     */
    void readied(final Scene scene, final Optional<Slopes> slopes) {
        final List<Frame> frames = frames(scene);
        final List<Form> forms = slopes.filter(all -> all.place(slope).isPresent()).isPresent() ? wished
                : Collections.nCopies(roofs.size(), Form.TILES);
        if (forms.contains(Form.OUTLINED) && sheets == null) {
            sheets = new Shaped(card, laid, slope.sheets(tiles, slopes.orElseThrow().of(slope)));
        }
        if (forms.contains(Form.SHEETED) && covers == null) {
            covers = new Shaped(card, laid, slope.covers(tiles, slopes.orElseThrow().of(slope)));
        }
        if (forms.contains(Form.TILES) && field == null) {
            field = whole(new TilesFormed(tiles).field());
        }
        if (filled && frames.equals(stood) && forms.equals(drawn)) {
            return;
        }
        final Map<Form, List<Filling>> all = new EnumMap<>(Form.class);
        for (final Form form : Form.values()) {
            all.put(form, new ArrayList<>());
        }
        for (int one = 0; one < frames.size(); one++) {
            all.get(forms.get(one)).add(laid.copied(new StoodAt(frames.get(one)).matrix()));
        }
        near.filled(all.get(Form.TILES));
        far.filled(all.get(Form.OUTLINED));
        further.filled(all.get(Form.SHEETED));
        final List<Filling> with = new ArrayList<>(all.get(Form.TILES));
        with.addAll(all.get(Form.OUTLINED));
        outlined.filled(with);
        stood = frames;
        drawn = List.copyOf(forms);
        filled = true;
    }

    /**
     * How far {@code eye} is from the nearest of the roof of the house that stands as {@code frame}, in centimetres.
     */
    private double far(final Frame frame, final Vec3 eye) {
        final Spot from = frame.inward(new Spot(eye.x(), eye.y(), eye.z()));
        final Spot eave = tiles.slopes().getFirst().foot();
        final double across = Math.max(0, Math.abs(from.across()) - Math.abs(tiles.ridge().foot().across()));
        final double along = Math.max(0, Math.abs(from.along()) - eave.along());
        final double up = Math.max(0, Math.max(eave.up() - from.up(), from.up() - tiles.ridge().foot().up()));
        return Math.sqrt(across * across + along * along + up * up);
    }

    /** Them all drawn, the sheets with {@code slopes}' look, where any is drawn by them. */
    void drawn(final Pass pass, final Camera camera, final Optional<Slopes> slopes) {
        if (outlined.count() > 0) {
            edges.drawn(pass, camera, outlined);
        }
        if (field != null && near.count() > 0) {
            field.drawn(pass, camera, near);
        }
        final OptionalInt place = baked() == 0 ? OptionalInt.empty() : slopes.orElseThrow().place(slope);
        if (place.isPresent()) {
            final Looked look = slopes.orElseThrow().look();
            sheeted(pass, look, look.told(new Mat4(), camera, 1, slope.told(tiles.clay()), place.getAsInt()));
        } else if (field != null && baked() > 0) {
            // something nearer has had its picture's room since it was readied: their tiles, for this frame
            field.drawn(pass, camera, far);
            field.drawn(pass, camera, further);
        }
    }

    private void sheeted(final Pass pass, final Looked look, final Filling told) {
        if (far.count() > 0) {
            look.drawn(pass, sheets, told, far);
        }
        if (further.count() > 0) {
            look.drawn(pass, covers, told, further);
        }
    }

    int roofs() {
        return roofs.size();
    }

    /** How many of them are now drawn by their sheets, with their outline or without. */
    int baked() {
        return (int) drawn.stream().filter(form -> form != Form.TILES).count();
    }

    /** How many tiles there are on all of them, as they are laid. */
    long tiled() {
        return (long) tiles.count() * roofs.size();
    }

    /** How many triangles they are now drawn in, each roof counted. */
    long triangles() {
        return (long) edges.triangles() * outlined.count() + (field == null ? 0 : (long) field.triangles() * near
                .count()) + 4L * (far.count() + further.count());
    }

    @Override
    public void close() {
        if (covers != null) {
            covers.close();
        }
        if (sheets != null) {
            sheets.close();
        }
        if (field != null) {
            field.close();
        }
        further.close();
        far.close();
        near.close();
        outlined.close();
        edges.close();
    }
}
