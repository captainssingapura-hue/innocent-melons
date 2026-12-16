package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Subjects on the card in their materials, each put there when it is first shown. What goes with a part is drawn where
 * the scene has that part, so a door's leaf is seen where it bars.
 */
final class Dressed implements AutoCloseable {

    /** Some of a subject on the card, and what it goes with. */
    private record Piece(Path path, Worn worn, Looked look, Shaped shape) {
    }

    private final Card card;
    private final Laid laid;
    private final Map<String, List<Piece>> pieces = new HashMap<>();
    private List<Piece> shown = List.of();

    Dressed(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
    }

    /** {@code subject} is what is shown from now on. */
    void readied(final Subject subject) {
        if (!pieces.containsKey(subject.name())) {
            final List<Piece> its = new ArrayList<>();
            pieces.put(subject.name(), its);
            subject.worn().forEach((path, all) -> all.forEach(worn -> {
                final Looked look = new Looked(card, new Look(laid, worn.surface()));
                its.add(new Piece(path, worn, look, shaped(look, worn)));
            }));
        }
        shown = pieces.get(subject.name());
    }

    private Shaped shaped(final Looked look, final Worn worn) {
        try {
            return new Shaped(card, laid, worn.mesh());
        } catch (final RuntimeException refused) {
            look.close();
            throw refused;
        }
    }

    /** What is seen {@code through}, or all else, each where {@code scene} has what it goes with. */
    void drawn(final Pass pass, final Camera camera, final Scene scene, final boolean through) {
        final Solids placing = new Solids(new Plain(new Bounds(new Spot(0, 0, 0), 1)));
        shown.stream().filter(piece -> piece.look().seenThrough() == through).forEach(piece -> piece.look().drawn(
                pass, piece.shape(), placing.matrix(scene.frame(piece.path())), camera, 1, piece.worn().tint()));
    }

    @Override
    public void close() {
        pieces.values().forEach(its -> its.forEach(piece -> {
            piece.shape().close();
            piece.look().close();
        }));
        pieces.clear();
    }
}
