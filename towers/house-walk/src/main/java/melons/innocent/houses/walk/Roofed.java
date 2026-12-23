package melons.innocent.houses.walk;

import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.Tiled;
import melons.innocent.towers.walk.StoodAt;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * A place with houses in it, and the tiles of their roofs drawn on them, each where the scene has its house. The place
 * draws everything else of a house, the plain decks of its slopes among it, and knows nothing of tiles; so the same
 * houses are drawn without this, or with something else in its stead. Roofs tiled alike are one mesh, drawn a copy to
 * each house.
 */
public final class Roofed implements Place {

    /** Roofs tiled alike: which houses they are on, their one mesh, and where the houses were when it was last told. */
    private static final class Alike {

        private final List<String> houses = new ArrayList<>();
        private Whole whole;
        private Copies copies;
        private List<Frame> stood = List.of();
    }

    private final Place around;
    private final Laid laid;
    private final Supplier<Scene> scene;
    private final Map<Tiled, Alike> all = new LinkedHashMap<>();
    private Looks looks;

    /** {@code around} with the tiles of {@code roofs}, whose houses are wherever the scene has them. */
    public Roofed(final Card card, final Laid laid, final Place around, final List<Roofs.Roof> roofs,
                  final Supplier<Scene> scene) {
        this.around = around;
        this.laid = laid;
        this.scene = scene;
        try {
            looks = new Looks(card, laid);
            final Map<Material, Surface> surfaces = new LinkedHashMap<>();
            roofs.forEach(roof -> all.computeIfAbsent(roof.tiles(), any -> new Alike()).houses.add(roof.house()));
            all.forEach((tiles, alike) -> {
                final Cover cover = tiles.clay().cover();
                alike.whole = new Whole(card, laid, List.of(new Whole.Piece(looks.of(surfaces.computeIfAbsent(
                        (Material) cover.material(), new Shades()::of)), new Vec3(cover.red(), cover.green(),
                        cover.blue()), new TilesFormed(tiles).formed(), new Mat4())));
                alike.copies = card.copies(laid, alike.houses.size());
            });
            followed();
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Puts the tiles where the houses now are, those that have moved. */
    private void followed() {
        final Scene now = scene.get();
        for (final Alike alike : all.values()) {
            final List<Frame> frames = alike.houses.stream().map(house -> now.frame(new Path(house))).toList();
            if (!frames.equals(alike.stood)) {
                alike.copies.filled(frames.stream().map(frame -> new Filling(laid.copy()).with("copied", new StoodAt(
                        frame).matrix().columns())).toList());
                alike.stood = frames;
            }
        }
    }

    /** How many triangles the tiles of all of them are, each roof counted. */
    public long triangles() {
        return all.values().stream().mapToLong(alike -> (long) alike.whole.triangles() * alike.houses.size()).sum();
    }

    /** How many tiles there are on all of them. */
    public long tiles() {
        return all.entrySet().stream().mapToLong(one -> (long) one.getKey().count() * one.getValue().houses.size())
                .sum();
    }

    @Override
    public void readied(final Camera camera) {
        around.readied(camera);
        followed();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        around.drawn(pass, camera);
        all.values().forEach(alike -> alike.whole.drawn(pass, camera, alike.copies));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        around.seenThrough(pass, camera);
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        around.laidOver(pass, camera);
    }

    @Override
    public String said() {
        return tiles() + " tiles laid on " + all.values().stream().mapToInt(alike -> alike.houses.size()).sum()
                + " roofs, " + triangles() + " triangles in " + all.size() + " meshes\n" + around.said();
    }

    @Override
    public Obstacles inTheWay() {
        return around.inTheWay();
    }

    @Override
    public Optional<Obstacles> rearranged() {
        return around.rearranged();
    }

    @Override
    public boolean onTheFlat() {
        return around.onTheFlat();
    }

    @Override
    public boolean settled() {
        return around.settled();
    }

    @Override
    public boolean apart() {
        return around.apart();
    }

    @Override
    public List<Dial> dials() {
        return around.dials();
    }

    @Override
    public void moving(final Motion observer) {
        around.moving(observer);
    }

    @Override
    public List<Lamp> lights() {
        return around.lights();
    }

    @Override
    public void close() {
        all.values().forEach(alike -> {
            if (alike.whole != null) {
                alike.whole.close();
            }
            if (alike.copies != null) {
                alike.copies.close();
            }
        });
        all.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
        around.close();
    }
}
