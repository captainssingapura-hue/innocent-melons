package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What stands still in a town, on the card: all of it that is of one surface and one colour as one mesh, whatever
 * buildings it is of, so that a town of a hundred different buildings is some tens of draws. A look is made once for a
 * surface and lent to whoever else draws in it.
 */
final class Merging implements AutoCloseable {

    /** How many triangles are put in one mesh, about: more are put in another, so that none is too much at once. */
    private static final int MOST = 400_000;

    /** What is of one surface and one colour. */
    private record Alike(Looked look, Vec3 tint) {
    }

    /** One mesh of it. */
    private record Made(Alike alike, Shaped shape) {
    }

    private final Card card;
    private final Laid laid;
    private final Map<Surface, Looked> looks = new IdentityHashMap<>();
    private final Map<Alike, List<Merged.Placed>> gathered = new LinkedHashMap<>();
    private final Map<Alike, Integer> many = new LinkedHashMap<>();
    private final List<Made> made = new ArrayList<>();
    private long triangles;

    Merging(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
    }

    /** The look of {@code surface}: the same for the same surface, and closed with this. */
    Looked look(final Surface surface) {
        return looks.computeIfAbsent(surface, any -> new Looked(card, new Look(laid, any)));
    }

    /** {@code mesh} put with what is of its {@code surface} and its {@code tint}, where {@code placed} takes it. */
    void put(final Surface surface, final Vec3 tint, final Mesh mesh, final Mat4 placed) {
        final Alike alike = new Alike(look(surface), tint);
        gathered.computeIfAbsent(alike, any -> new ArrayList<>()).add(new Merged.Placed(mesh, placed));
        triangles += mesh.corners().size() / 3;
        if (many.merge(alike, mesh.corners().size() / 3, Integer::sum) > MOST) {
            sent(alike);
        }
    }

    /** All that has been put is on the card from now on. */
    void sent() {
        List.copyOf(gathered.keySet()).forEach(this::sent);
    }

    private void sent(final Alike alike) {
        made.add(new Made(alike, new Shaped(card, laid, new Merged(gathered.remove(alike)).mesh())));
        many.remove(alike);
    }

    /** How many triangles there are of it. */
    long triangles() {
        return triangles;
    }

    /** What of it is seen {@code through}, or all else. */
    void drawn(final Pass pass, final Camera camera, final boolean through) {
        for (final Made one : made) {
            if (one.alike().look().seenThrough() == through) {
                one.alike().look().drawn(pass, one.shape(), new Mat4(), camera, 1, one.alike().tint());
            }
        }
    }

    @Override
    public void close() {
        made.forEach(one -> one.shape().close());
        looks.values().forEach(Looked::close);
        made.clear();
        looks.clear();
    }
}
