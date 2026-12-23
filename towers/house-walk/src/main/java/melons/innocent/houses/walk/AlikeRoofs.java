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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * Roofs tiled alike in one clay, on the card, each wherever the scene has its house: the tiles of their outline, drawn
 * on every one; and over the field between, on each its tiles or the sheets that wear their bake. The field's tiles,
 * and the sheets, are each put on the card when first there is a roof to be drawn with them, and stay.
 */
final class AlikeRoofs implements AutoCloseable {

    /** A roof drawn baked is drawn by its tiles again a tenth nearer than it was left at, so none goes to and fro. */
    private static final double BACK = 0.9;

    private final Card card;
    private final Laid laid;
    private final Tiled tiles;
    private final Slope slope;
    private final Function<Material, Looked> looks;
    private final List<String> houses = new ArrayList<>();
    private final Whole edges;
    private final Copies every;
    private final Copies near;
    private final Copies far;
    private Whole field;
    private Shaped sheets;
    private List<Frame> stood = List.of();
    private Set<Integer> baked = Set.of();
    private boolean filled;

    AlikeRoofs(final Card card, final Laid laid, final Tiled tiles, final Function<Material, Looked> looks) {
        this.card = card;
        this.laid = laid;
        this.tiles = tiles;
        this.slope = new Slope(tiles);
        this.looks = looks;
        this.edges = whole(new TilesFormed(tiles).edges());
        this.every = card.copies(laid, 1);
        this.near = card.copies(laid, 1);
        this.far = card.copies(laid, 1);
    }

    void on(final String house) {
        houses.add(house);
    }

    Slope slope() {
        return slope;
    }

    private Whole whole(final Mesh of) {
        final Cover cover = tiles.clay().cover();
        return new Whole(card, laid, List.of(new Whole.Piece(looks.apply((Material) cover.material()), new Vec3(cover
                .red(), cover.green(), cover.blue()), of, new Mat4())));
    }

    /**
     * Made ready for a frame seen from {@code eye}: each roof where {@code scene} has its house; drawn by its sheets as
     * {@code shown} says, near being nearer than {@code within} centimetres; {@code slopes} having the bakes, asked
     * only where any is drawn by them.
     */
    void readied(final Scene scene, final Vec3 eye, final Shown shown, final double within,
                 final java.util.function.Supplier<Slopes> slopes) {
        final List<Frame> frames = houses.stream().map(house -> scene.frame(new Path(house))).toList();
        final Set<Integer> sheeted = new HashSet<>();
        for (int one = 0; one < frames.size(); one++) {
            final double reach = baked.contains(one) ? within * BACK : within;
            if (shown == Shown.BAKED || shown == Shown.NEAR && far(frames.get(one), eye) > reach) {
                sheeted.add(one);
            }
        }
        if (!sheeted.isEmpty() && sheets == null) {
            sheets = new Shaped(card, laid, slope.sheets(tiles, slopes.get().of(slope).bake()));
        }
        if (sheeted.size() < frames.size() && field == null) {
            field = whole(new TilesFormed(tiles).field());
        }
        if (filled && frames.equals(stood) && sheeted.equals(baked)) {
            return;
        }
        every.filled(frames.stream().map(this::copied).toList());
        final List<Filling> laidOut = new ArrayList<>();
        final List<Filling> worn = new ArrayList<>();
        for (int one = 0; one < frames.size(); one++) {
            (sheeted.contains(one) ? worn : laidOut).add(copied(frames.get(one)));
        }
        near.filled(laidOut);
        far.filled(worn);
        stood = frames;
        baked = sheeted;
        filled = true;
    }

    private Filling copied(final Frame frame) {
        return new Filling(laid.copy()).with("copied", new StoodAt(frame).matrix().columns());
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
    void drawn(final Pass pass, final Camera camera, final Slopes slopes) {
        edges.drawn(pass, camera, every);
        if (field != null) {
            field.drawn(pass, camera, near);
        }
        if (sheets != null) {
            slopes.look().drawn(pass, sheets, slopes.look().told(new Mat4(), camera, 1, slope.told(tiles.clay()), slopes
                    .of(slope).layer()), far);
        }
    }

    int roofs() {
        return houses.size();
    }

    /** How many of them are now drawn by their sheets. */
    int baked() {
        return baked.size();
    }

    /** How many tiles there are on all of them, as they are laid. */
    long tiled() {
        return (long) tiles.count() * houses.size();
    }

    /** How many triangles they are now drawn in, each roof counted. */
    long triangles() {
        return (long) edges.triangles() * houses.size() + (field == null ? 0 : (long) field.triangles() * near.count())
                + 4L * far.count();
    }

    @Override
    public void close() {
        if (sheets != null) {
            sheets.close();
        }
        if (field != null) {
            field.close();
        }
        far.close();
        near.close();
        every.close();
        edges.close();
    }
}
