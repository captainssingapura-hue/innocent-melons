package melons.innocent.testkit;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The site a thing stands in, on the card: the land, and what is laid on it, each layer a few millimetres over the one
 * before and all of them under where height is nothing, so that a floor laid at that height is over them. It is
 * made again when the site or the ground the thing stands on is another, and each material's look once.
 */
public final class SiteDrawn implements AutoCloseable {

    /** How far under where height is nothing the land is, and how far each layer is over the one before. */
    private static final double SUNK = 2;
    private static final double LAYER = 0.3;

    /** Some of the ground on the card, how high it lies, and whether it goes with the thing when that is moved. */
    private record Piece(Looked look, Shaped shape, double high, boolean goes) {
    }

    private final Card card;
    private final Laid laid;
    private final BaseMap map;
    private final Map<Material, Looked> looks = new HashMap<>();
    private final List<Piece> pieces = new ArrayList<>();
    private LaidOut shown;

    /** Nothing yet, on {@code card}; what is laid out goes as far as {@code map}. */
    public SiteDrawn(final Card card, final Laid laid, final BaseMap map) {
        this.card = card;
        this.laid = laid;
        this.map = map;
    }

    /**
     * {@code site} is what is shown from now on, round a thing that stands on {@code under}, its way in at {@code in}.
     */
    public void readied(final Site site, final Plot under, final double in) {
        final LaidOut asked = new LaidOut(site, under, in, map.reach());
        if (asked.equals(shown)) {
            return;
        }
        cleared();
        shown = asked;
        if (site == Site.RULED) {
            return;
        }
        laid(asked.land(), map.formed(), -SUNK, false);
        double high = -SUNK;
        for (final LaidOut.Layer layer : asked.layers()) {
            high += LAYER;
            if (!layer.plots().isEmpty()) {
                laid(layer.of(), formed(layer), high, true);
            }
        }
    }

    /** Whether the map's own ground is wanted, nothing being laid out over it. */
    public boolean ruled() {
        return shown == null || shown.site() == Site.RULED;
    }

    private void laid(final Material material, final Mesh mesh, final double high, final boolean goes) {
        if (!looks.containsKey(material)) {
            looks.put(material, new Looked(card, new Look(laid, new Shades().of(material))));
        }
        // level ground keeps the sun from nothing, so no ray is asked of it
        pieces.add(new Piece(looks.get(material), new Shaped(card, laid, mesh, false), high, goes));
    }

    /** A layer as one mesh. Stone is laid in courses up a wall, and on the ground in the same courses along it. */
    private Mesh formed(final LaidOut.Layer layer) {
        final Vec3 up = new Vec3(0, 1, 0);
        final boolean coursed = layer.of() instanceof Materials.DressedStone;
        final Forming forming = new Forming(new Vec3(0, -1, 0));
        for (final Plot plot : layer.plots()) {
            final int[] corners = new int[4];
            for (int corner = 0; corner < corners.length; corner++) {
                final double x = corner == 0 || corner == 3 ? plot.left() : plot.right();
                final double z = corner < 2 ? plot.back() : plot.front();
                corners[corner] = forming.point(new Vec3(x, 0, z), up, coursed ? new Vec3(x, z, 0) : new Vec3(x, 0, z));
            }
            forming.faced(corners[0], corners[1], corners[2]);
            forming.faced(corners[0], corners[2], corners[3]);
        }
        return forming.formed();
    }

    /** It drawn, what is laid out where the thing is {@code placed}. */
    public void drawn(final Pass pass, final Mat4 placed, final Camera camera) {
        for (final Piece piece : pieces) {
            final Mat4 high = new Mat4(new Vec3(0, piece.high(), 0));
            piece.look().drawn(pass, piece.shape(), piece.goes() ? high.times(placed) : high, camera, 1);
        }
    }

    private void cleared() {
        pieces.forEach(piece -> piece.shape().close());
        pieces.clear();
    }

    @Override
    public void close() {
        cleared();
        looks.values().forEach(Looked::close);
        looks.clear();
    }
}
