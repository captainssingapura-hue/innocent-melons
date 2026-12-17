package melons.innocent.singapore.drive;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.road.tiles.Stood;

import java.util.ArrayList;
import java.util.List;

/** A tile of road on the card: each of its sheets, drawn in its own look. Closed, it is gone from the card. */
final class TileDrawn implements AutoCloseable {

    /** How far off what is thin is still drawn, in centimetres: further, it is less than a pixel. */
    private static final double FINE = 70_000;

    private final TileMade made;
    private final List<Shaped> sheets = new ArrayList<>();

    /** {@code made}, put on {@code card}. */
    TileDrawn(final Card card, final Laid laid, final TileMade made) {
        this.made = made;
        try {
            for (final Mesh mesh : made.meshes()) {
                sheets.add(mesh.triangles() == 0 ? null : new Shaped(card, laid, mesh));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The trees that stand on it. */
    List<Stood> trees() {
        return made.trees();
    }

    void drawn(final Pass pass, final Looks looks, final Camera camera) {
        final Mat4 stands = new Mat4(new Vec3(made.tile().x(), 0, made.tile().z()));
        final boolean near = made.tile().from(camera.eye().x(), camera.eye().z()) < FINE;
        for (int k = 0; k < sheets.size(); k++) {
            if (sheets.get(k) != null && (near || !looks.fine(k))) {
                looks.of(k).drawn(pass, sheets.get(k), stands, camera, 1);
            }
        }
    }

    @Override
    public void close() {
        sheets.stream().filter(sheet -> sheet != null).forEach(Shaped::close);
        sheets.clear();
    }
}
