package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Growing;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Stream;

/**
 * The trees of a cell drawn one by one too far off to stand for rays themselves, as dark as the cell's own bake says
 * the wood is where each of their points stands: so they shade each other as the bake's do, as the sun goes round, with
 * nothing gathered for it, and are lit as the sheet beyond them is. Each sort of tree is on the card once more for it,
 * in a look that reads the picture its cell wears, and stands for no ray.
 */
final class WoodFar implements AutoCloseable {

    private final Looked look;
    private final Map<Growing, Whole> wholes = new EnumMap<>(Growing.class);

    /** The sorts of {@code formed}, in woods worn as {@code form} says. */
    WoodFar(final Card card, final Laid laid, final TreesFormed formed, final WoodForm form, final WoodShade shade) {
        final Surface tree = new Surfaced().of(new Materials.Render());
        final Laid worn = laid.picturing(true);
        this.look = new Looked(card, new Look(worn, form.among(tree, shade == WoodShade.BAKE)), form.afar());
        Stream.of(Growing.values()).filter(Growing::tree).forEach(sort -> wholes.put(sort, new Whole(card, worn,
                new Whole.Prepared(formed.parts(sort).stream().map(part -> new Whole.Piece(look, part.tint(), part
                        .mesh(), new Mat4())).toList()), false)));
    }

    /** {@code copies} of {@code sort}, placed from the least corner of their cell, whose picture is {@code wears}. */
    void drawn(final Pass pass, final Camera camera, final Growing sort, final Copies copies, final Mat4 stands,
               final int wears) {
        wholes.get(sort).drawn(pass, camera, copies, stands, wears);
    }

    @Override
    public void close() {
        wholes.values().forEach(Whole::close);
        wholes.clear();
        look.close();
    }
}
