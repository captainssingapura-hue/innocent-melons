package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Scenes put together by chance: things of parts within parts, each turned any way, with others attached to them and to
 * their parts, changed over and over. After every change a thing's box with all attached to it holds all of it, and a
 * search down the trees finds what going through every thing and every part one by one finds, no more and no fewer,
 * here and with the whole scene turned and moved.
 */
class SearchTest {

    private final Random chance = new Random(29);

    private Spot spot(final double reach) {
        return new Spot((chance.nextDouble() - 0.5) * reach, (chance.nextDouble() - 0.5) * reach,
                (chance.nextDouble() - 0.5) * reach);
    }

    private Frame frame(final double reach) {
        return new Frame(spot(reach), new Turn(spot(1), chance.nextDouble() * 6));
    }

    private Umbrella design(final int deep, final double size) {
        if (deep == 0) {
            return new Plain(new Bounds(spot(size / 5), size * (0.05 + chance.nextDouble() / 4)));
        }
        final Map<String, Umbrella.Fitted> parts = new HashMap<>();
        // some with few parts, gone through one by one, and some with many, in an index
        final int count = 1 + chance.nextInt(deep == 2 ? 5 : 30);
        for (int part = 0; part < count; part++) {
            parts.put("part " + part, new Umbrella.Fitted(frame(size), design(deep - 1, size / 3)));
        }
        return new Made(parts);
    }

    private List<Path> all(final Scene scene) {
        final List<Path> all = new ArrayList<>();
        scene.things().forEach((name, thing) -> all(new Path(name), thing.umbrella(), all));
        return all;
    }

    private void all(final Path path, final Umbrella umbrella, final List<Path> all) {
        all.add(path);
        umbrella.parts(umbrella.bounds()).forEach(part -> all(path.down(part), umbrella.part(part).umbrella(), all));
    }

    private Path any(final Scene scene, final String but) {
        final List<Path> paths = all(scene).stream().filter(path -> clear(scene, path.thing(), but)).toList();
        return paths.get(chance.nextInt(paths.size()));
    }

    private boolean clear(final Scene scene, final String name, final String but) {
        return !name.equals(but) && scene.thing(name).attached().parent()
                .map(parent -> clear(scene, parent.thing(), but)).orElse(true);
    }

    private Scene put() {
        Scene scene = new Scene();
        for (int root = 0; root < 12; root++) {
            scene = scene.changes().rooted("root " + root, design(chance.nextInt(3), 600), frame(6_000)).scene();
        }
        for (int thing = 0; thing < 40; thing++) {
            scene = scene.changes().set("thing " + thing, design(chance.nextInt(2), 150), any(scene, ""),
                    frame(500)).scene();
        }
        return scene;
    }

    private Scene changed(final Scene scene, final int round) {
        final String name = "thing " + chance.nextInt(40);
        if (!scene.things().containsKey(name)) {
            return scene.changes().set(name, design(1, 150), any(scene, ""), frame(500)).scene();
        }
        return switch (round % 5) {
            case 0 -> scene.changes().moved(name, frame(700)).scene();
            case 1 -> scene.changes().on(name, any(scene, name)).scene();
            case 2 -> scene.changes().held(name, any(scene, name)).scene();
            case 3 -> scene.changes().let(name).scene();
            default -> scene.changes().gone(name).scene();
        };
    }

    private Place asked() {
        return new Place(new Bounds(new Spot(0, 0, 0), chance.nextDouble() * 300), frame(6_000));
    }

    private void finds(final Scene scene, final Place place, final double distance, final List<Path> all) {
        final TreeSet<Path> one = new TreeSet<>(all.stream().filter(
                path -> new Apart().within(place, scene.place(path), distance)).toList());
        final List<Path> found = scene.near(place, distance);
        assertEquals(one, new TreeSet<>(found));
        assertEquals(one.size(), found.size(), "each once");
    }

    @Test
    void aSearchFindsWhatGoingThroughAllOneByOneFinds() {
        Scene scene = put();
        for (int round = 0; round < 150; round++) {
            scene = changed(scene, round);
            final List<Path> all = all(scene);
            finds(scene, asked(), 0, all);
            finds(scene, asked(), chance.nextDouble() * 1_000, all);
        }
    }

    @Test
    void aThingsBoxWithAllAttachedToItHoldsAllOfItAtEveryMoment() {
        Scene scene = put();
        for (int round = 0; round < 300; round++) {
            scene = changed(scene, round);
            for (final Map.Entry<String, Thing> thing : scene.things().entrySet()) {
                final Path path = new Path(thing.getKey());
                final Place its = new Place(scene.full(path), scene.frame(path));
                for (Path up = path; scene.thing(up.thing()).attached().parent().isPresent();) {
                    up = scene.thing(up.thing()).attached().parent().get();
                    final Place holds = new Place(scene.full(up), scene.frame(up));
                    its.corners().forEach(corner -> assertTrue(holds.from(corner) < 1e-6));
                    up = new Path(up.thing());
                }
            }
        }
    }

    @Test
    void manyRootsThatComeGoAndMoveAreEachFoundWhereTheyAre() {
        final Changes first = new Scene().changes();
        for (int root = 0; root < 400; root++) {
            first.rooted("root " + root, design(0, 300), frame(6_000));
        }
        Scene scene = first.scene();
        for (int round = 0; round < 60; round++) {
            final Changes next = scene.changes();
            for (int change = 0; change < 20; change++) {
                final String name = "root " + chance.nextInt(400);
                if (!scene.things().containsKey(name)) {
                    continue;
                }
                if (round % 3 == 0 && change == 0) {
                    next.gone(name);
                } else if (next.scene().things().containsKey(name)) {
                    next.moved(name, frame(6_000));
                }
            }
            next.rooted("come " + round, design(0, 300), frame(6_000));
            scene = next.scene();
            finds(scene, asked(), chance.nextDouble() * 400, all(scene));
        }
    }

    @Test
    void theWholeSceneTurnedAndMovedIsAskedAlike() {
        final Scene scene = put();
        final Frame whole = frame(50_000);
        final Changes changes = scene.changes();
        scene.roots().forEach(root -> changes.moved(root, whole.with(scene.frame(new Path(root)))));
        final Scene turned = changes.scene();
        for (int ask = 0; ask < 300; ask++) {
            final Place place = asked();
            final double distance = chance.nextDouble() * 500;
            assertEquals(scene.near(place, distance),
                    turned.near(new Place(place.box(), whole.with(place.stands())), distance));
        }
    }

    @Test
    void theSameChangesMakeTheSameScene() {
        final Scene one = put();
        assertEquals(one.things(), one.changes().scene().things());
        final String name = "thing 3";
        final Path onto = any(one, name);
        assertEquals(one.changes().on(name, onto).scene().things(), one.changes().on(name, onto).scene().things());
    }
}
