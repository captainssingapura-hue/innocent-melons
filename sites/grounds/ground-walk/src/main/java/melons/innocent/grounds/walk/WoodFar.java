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
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;

import java.util.HashMap;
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
    private final Map<Guise, Whole> wholes = new HashMap<>();

    /** The sorts of {@code formed}, in woods worn as {@code form} says. */
    WoodFar(final Card card, final Laid laid, final TreesFormed formed, final WoodForm form, final WoodShade shade) {
        final Surface plain = new Surfaced().of(new Materials.Render());
        final Laid worn = laid.picturing(true);
        this.look = new Looked(card, new Look(worn, form.among(plain, shade == WoodShade.BAKE)), form.afar());
        Stream.of(Growing.values()).filter(Growing::tree).flatMap(sort -> sort.guises().stream()).forEach(
                tree -> wholes.put(tree, new Whole(card, worn, new Whole.Prepared(formed.parts(tree).stream().map(
                        part -> new Whole.Piece(look, part.tint(), part.mesh(), new Mat4())).toList()), false)));
    }

    /** {@code copies} of {@code tree}, placed from the least corner of their cell, whose picture is {@code wears}. */
    void drawn(final Pass pass, final Camera camera, final Guise tree, final Copies copies, final Mat4 stands,
               final int wears) {
        wholes.get(tree).drawn(pass, camera, copies, stands, wears);
    }

    @Override
    public void close() {
        wholes.values().forEach(Whole::close);
        wholes.clear();
        look.close();
    }
}
