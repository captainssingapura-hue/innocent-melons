package melons.innocent.singapore.drive;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.ArrayList;
import java.util.List;

/** What each sheet of a tile is drawn in: asphalt, road paint and concrete, each built once for every tile. */
final class Looks implements AutoCloseable {

    private final List<Looked> looks = new ArrayList<>();

    Looks(final Card card, final Laid laid) {
        final Shades shades = new Shades();
        try {
            for (final Surface surface : List.of(shades.of(new Materials.Asphalt()), shades.of(new Materials
                    .RoadPaint()), shades.of(new Materials.Concrete()))) {
                looks.add(new Looked(card, new Look(laid, surface)));
            }
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    Looked of(final int sheet) {
        return looks.get(sheet);
    }

    @Override
    public void close() {
        looks.forEach(Looked::close);
        looks.clear();
    }
}
