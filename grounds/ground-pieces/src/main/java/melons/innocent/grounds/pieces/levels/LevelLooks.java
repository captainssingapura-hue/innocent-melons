package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Print;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Pictured;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The looks two levels of one land are drawn in, each made when it is first asked for: every ground's own surface, its
 * points sliding by the boundary's rule; and lit, where it is asked to be, as the finest shape faces, read from one
 * picture of the whole land that all of them wear. Both levels are drawn by the very same looks, so they lie and are lit
 * alike wherever they are the same.
 */
final class LevelLooks implements AutoCloseable {

    private record Key(Skin skin, String boundary) {
    }

    private final Card card;
    private final Laid laid;
    private final Grid grid;
    private final Surfaced surfaces = new Surfaced();
    private final Map<Key, Looked> all = new HashMap<>();
    private final Layers facings;
    private final Print print;

    LevelLooks(final Card card, final Laid laid, final Grid grid) {
        this.card = card;
        this.laid = laid.sliding(true);
        this.grid = grid;
        this.facings = grid.facings();
        this.print = card.print(facings);
    }

    /** How whatever is drawn with them is laid out. */
    Laid laid() {
        return laid;
    }

    /** Which picture of the card's a thing drawn with them wears. */
    int wears() {
        return print.place();
    }

    /** The look of {@code skin}, its points sliding by {@code boundary}. */
    Looked of(final Skin skin, final Boundary boundary) {
        return all.computeIfAbsent(new Key(skin, boundary.name()), key -> {
            final Surface own = surfaces.of((Material) skin.ground().cover().material());
            final Look look = new Look(laid.picturing(skin.finest()), skin.finest() ? own.facing(facing().facing())
                    : own, Optional.of(boundary));
            return skin.finest() ? new Looked(card, look, facings) : new Looked(card, look);
        });
    }

    /**
     * The picture of how the land faces, read where a point is on the land: across, and along second, as every surface
     * laid on the level says it. A point of the land is the middle of a point of the picture.
     */
    private Pictured facing() {
        final double points = grid.patches() + 1;
        return new Pictured(0, read(new Seen().at().across(), points), read(new Seen().at().up(), points));
    }

    private Real read(final Real at, final double points) {
        return at.less(new Real(grid.x(0))).over(grid.step()).plus(new Real(0.5)).over(points);
    }

    @Override
    public void close() {
        all.values().forEach(Looked::close);
        all.clear();
        print.close();
    }
}
