package melons.innocent.grounds.works;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;
import melons.innocent.road.runs.Followed;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Runs that follow the land, laid on it and drawn: each its groomed snow in the lab's snow and its fences in red
 * gloss paint. They are drawn only: nothing of them is in the scene, so the snow is walked through to the land under
 * it and a fence stops nobody.
 *
 * @param land the land
 * @param runs the runs
 */
public record RunsLaid(Relief land, List<Followed> runs) implements Besides {

    private static final Vec3 RED = new Vec3(0.86, 0.07, 0.06);

    @Override
    public Changes into(final Changes changes) {
        return changes;
    }

    @Override
    public Place drawn(final Card card, final Laid laid, final Place around, final Gallery gallery,
                       final Supplier<Scene> scene) {
        final Looked snow = new Looked(card, new Look(laid, new Shades().of(new Materials.Snow())));
        final Looked paint = new Looked(card, new Look(laid, new Shades().of(new Materials.GlossPaint())));
        final List<RunLaid> all = runs.stream().map(run -> new RunLaid(run, land)).toList();
        final List<Shaped> snows = new ArrayList<>();
        final List<Shaped> fences = new ArrayList<>();
        for (final RunLaid one : all) {
            snows.add(new Shaped(card, laid, one.snow(), false));
            fences.add(new Shaped(card, laid, one.fences(), false));
        }
        return new Within(around) {

            @Override
            public void drawn(final Pass pass, final Camera camera) {
                super.drawn(pass, camera);
                for (int at = 0; at < all.size(); at++) {
                    final Mat4 stands = new Mat4(all.get(at).middle());
                    snow.drawn(pass, snows.get(at), stands, camera, 1);
                    paint.drawn(pass, fences.get(at), stands, camera, 1, RED);
                }
            }

            @Override
            public String said() {
                final StringBuilder said = new StringBuilder(super.said());
                for (final Followed run : runs) {
                    said.append(String.format(Locale.ROOT, "%n%s: laid as it follows the land, %.0f m", run.name(),
                            run.length()));
                }
                return said.toString();
            }

            @Override
            public void close() {
                snows.forEach(Shaped::close);
                fences.forEach(Shaped::close);
                snow.close();
                paint.close();
                super.close();
            }
        };
    }
}
