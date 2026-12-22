package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;

import java.util.ArrayList;
import java.util.List;

/**
 * The still water of a land on the card: each pool's top as one sheet of the lab's lake water, seen through, drawn
 * after everything that is not. Each point of a sheet says how deep the land lies under it, which is what the water's
 * colour and how much of its bed shows go by. It stands for no ray and is in nobody's way.
 */
public final class PoolsDrawn implements AutoCloseable {

    private record Drawn(Whole whole, Copies copies) {
    }

    private final List<Drawn> drawn = new ArrayList<>();
    private final Looks looks;

    public PoolsDrawn(final Card card, final Laid laid, final Relief land) {
        this.looks = new Looks(card, laid);
        for (final Still.Lying water : new Still(land).waters()) {
            final Whole.Piece piece = new Whole.Piece(looks.of(new Surfaced().of(new Materials.LakeWater())), new Vec3(
                    1, 1, 1), formed(water), new Mat4());
            final Spot middle = water.middle();
            drawn.add(new Drawn(new Whole(card, laid, List.of(piece)), card.copies(laid, 1).filled(List.of(new Filling(
                    laid.copy()).with("copied", new Mat4(new Vec3(middle.across(), middle.up(), middle.along()))
                    .columns())))));
        }
    }

    /** How many pools have water drawn. */
    public int pools() {
        return drawn.size();
    }

    /** A pool's water as a mesh round its middle: no card is asked. */
    public Mesh formed(final Still.Lying water) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Vec3 up = new Vec3(0, 1, 0);
        for (final Still.Wet wet : water.pieces()) {
            int first = -1;
            for (int corner = 0; corner < wet.corners().size(); corner++) {
                final Spot at = wet.corners().get(corner).minus(water.middle());
                final int point = forming.point(new Vec3(at.across(), at.up(), at.along()), up, new Vec3(at.across(), at
                        .along(), wet.deep().get(corner)));
                first = corner == 0 ? point : first;
            }
            for (int corner = 1; corner + 1 < wet.corners().size(); corner++) {
                forming.faced(first, first + corner, first + corner + 1);
            }
        }
        return forming.formed();
    }

    /** The water, after everything that is not seen through. */
    public void seenThrough(final Pass pass, final Camera camera) {
        drawn.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    @Override
    public void close() {
        drawn.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        drawn.clear();
        looks.close();
    }
}
