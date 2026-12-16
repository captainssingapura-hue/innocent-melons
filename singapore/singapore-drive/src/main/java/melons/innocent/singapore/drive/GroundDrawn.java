package melons.innocent.singapore.drive;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.road.tiles.Ground;
import melons.innocent.road.tiles.Key;

import java.util.ArrayList;
import java.util.List;

/** The ground on the card, all of it at once, open where roads are dug into it. Closed, it is gone from the card. */
final class GroundDrawn implements AutoCloseable {

    /** Some of it, and where it stands. */
    private record Part(Shaped form, Mat4 stands) {
    }

    private final List<Part> parts = new ArrayList<>();

    GroundDrawn(final Card card, final Laid laid, final Ground ground) {
        try {
            final Key middle = new Key(0, 0);
            parts.add(new Part(new Shaped(card, laid, new TileMade.Formed(ground.rest(), middle).mesh()),
                    new Mat4(new Vec3(0, 0, 0))));
            for (final Key tile : ground.open()) {
                parts.add(new Part(new Shaped(card, laid, new TileMade.Formed(ground.sheet(tile), tile).mesh()),
                        new Mat4(new Vec3(tile.x(), 0, tile.z()))));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    void drawn(final Pass pass, final Looks looks, final Camera camera) {
        parts.forEach(part -> looks.ground().drawn(pass, part.form(), part.stands(), camera, 1));
    }

    @Override
    public void close() {
        parts.forEach(part -> part.form().close());
        parts.clear();
    }
}
