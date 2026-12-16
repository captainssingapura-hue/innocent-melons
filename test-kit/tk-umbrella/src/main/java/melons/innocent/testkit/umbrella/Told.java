package melons.innocent.testkit.umbrella;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * What the engine is told of everything in a scene, on the card: each design's solids as one mesh, made when it is
 * first seen. Whatever is in a state is drawn apart from what it is a part of, part by part where the scene has each;
 * shut again, a door is of its wall's mesh as before.
 */
final class Told implements AutoCloseable {

    private final Vec3 grey = new Vec3(0.55, 0.57, 0.6);
    private final Vec3 amber = new Vec3(0.85, 0.55, 0.15);

    /** Some of a scene to be drawn. */
    private record Piece(String thing, Optional<Shaped> shape, Solids solids, Frame frame) {
    }

    private final Card card;
    private final Laid laid;
    private final Looked painted;
    /** Each design on the card, without the parts that are drawn apart; nothing, of one that is all space. */
    private final Map<Umbrella, Map<Set<List<String>>, Optional<Shaped>>> shapes = new IdentityHashMap<>();
    private List<Piece> pieces = List.of();

    Told(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
        this.painted = new Looked(card, new Look(laid, new Shades().of(new Materials.GlossPaint())));
    }

    /** {@code scene} is what is drawn from now on, {@code but} for the things called so. */
    void readied(final Scene scene, final Set<String> but) {
        final List<Path> stated = scene.stated();
        final List<Piece> all = new ArrayList<>();
        scene.things().forEach((name, thing) -> {
            if (!but.contains(name)) {
                all.add(piece(new Path(name), thing.umbrella(), scene, stated));
            }
        });
        stated.stream().filter(path -> !but.contains(path.thing())).forEach(path -> {
            final Umbrella here = scene.umbrella(path);
            if (here.form().isPresent()) {
                all.add(piece(path, here, scene, List.of()));
            } else {
                apart(path, here, scene, stated, all);
            }
        });
        pieces = all;
    }

    /** Each part of what is {@code here} by itself; and of a part with parts that move in it, each of those. */
    private void apart(final Path path, final Umbrella here, final Scene scene, final List<Path> stated,
                       final List<Piece> all) {
        here.parts(here.bounds()).forEach(name -> {
            final Umbrella part = here.part(name).umbrella();
            if (part instanceof Jointed) {
                apart(path.down(name), part, scene, stated, all);
            } else {
                all.add(piece(path.down(name), part, scene, stated));
            }
        });
    }

    private Piece piece(final Path path, final Umbrella design, final Scene scene, final List<Path> stated) {
        final int deep = path.parts().size();
        final Set<List<String>> without = stated.stream().filter(other -> other.thing().equals(path.thing())
                        && other.parts().size() >= deep && other.parts().subList(0, deep).equals(path.parts()))
                .map(other -> other.parts().subList(deep, other.parts().size())).collect(Collectors.toSet());
        final Solids solids = new Solids(design);
        return new Piece(path.thing(), shapes.computeIfAbsent(design, any -> new HashMap<>())
                .computeIfAbsent(without, any -> solids.mesh(without).map(mesh -> new Shaped(card, laid, mesh))),
                solids, scene.frame(path));
    }

    /** All of it, what is called {@code subject} grey and the rest amber. */
    void drawn(final Pass pass, final Camera camera, final String subject) {
        pieces.forEach(piece -> piece.shape().ifPresent(shape -> painted.drawn(pass, shape,
                piece.solids().matrix(piece.frame()), camera, 1, piece.thing().equals(subject) ? grey : amber)));
    }

    @Override
    public void close() {
        shapes.values().forEach(its -> its.values().forEach(shape -> shape.ifPresent(Shaped::close)));
        shapes.clear();
        painted.close();
    }
}
