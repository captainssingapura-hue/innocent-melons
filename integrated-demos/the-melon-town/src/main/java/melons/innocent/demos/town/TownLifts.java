package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Surfaced;
import melons.innocent.building.scenes.Installed;
import melons.innocent.core.moving.Mover;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.umbrella.Subject;
import melons.innocent.testkit.umbrella.Worn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The lifts of a town. A town has over a thousand, and nobody is near but a few: they are put in the scene building by
 * building as the figure comes near, and taken out as it goes away, and till then a building's landings are only drawn,
 * their doors shut. One taken out is, when it is put in again, as it was built, its cars at their lowest landings.
 */
final class TownLifts {

    /** How near a building's walls its lifts are put in, and how far off they are taken out, in centimetres. */
    private static final double NEAR = 4_000;
    private static final double FAR = 6_000;

    /** The lifts of one design, found once, however many buildings are of it. */
    private record Own(List<Subject.Put> put, Map<String, Mover> motions, Map<Path, List<Worn>> worn) {
    }

    private final Town town;
    private final String figure;
    private final Surfaced surfaces = new Surfaced();
    private final List<Own> own;
    private final Map<String, Housing.Block> in = new TreeMap<>();
    private Map<String, Mover> motions = Map.of();
    private Map<String, Map<Path, List<Worn>>> worn = Map.of();

    /** Those of {@code town}, in which whoever goes about is called {@code figure}. */
    TownLifts(final Town town, final String figure) {
        this.town = town;
        this.figure = figure;
        // all at the start, as many at once as there are processors, so that nobody who comes near waits for it
        this.own = town.designs().parallelStream().map(design -> new Installed(design.structure().wells()))
                .map(lifts -> new Own(lifts.put(""), lifts.motions(), lifts.worn(surfaces))).toList();
    }

    /** {@code scene} with the lifts that are to be in it, now that the figure is where it is: the same, if they are. */
    Scene near(final Scene scene) {
        if (!scene.things().containsKey(figure)) {
            return scene;
        }
        final Spot at = scene.frame(new Path(figure)).at();
        final List<Housing.Block> come = town.housing().stream().filter(block -> !in.containsKey(block.name())
                && !town.designs().get(block.design()).structure().wells().isEmpty() && off(block, at) < NEAR).toList();
        final List<Housing.Block> gone = in.values().stream().filter(block -> off(block, at) > FAR).toList();
        if (come.isEmpty() && gone.isEmpty()) {
            return scene;
        }
        final Changes changes = scene.changes();
        for (final Housing.Block block : gone) {
            own(block).put().forEach(put -> changes.gone(called(block, put.name())));
            in.remove(block.name());
        }
        for (final Housing.Block block : come) {
            own(block).put().forEach(put -> changes.set(called(block, put.name()), put.umbrella(),
                    new Path(block.name()), put.stands()));
            in.put(block.name(), block);
        }
        told();
        return changes.scene();
    }

    /** What moves those that are in. */
    Map<String, Mover> motions() {
        return motions;
    }

    /** What those that are in are drawn as, by the name of their building. */
    Map<String, Map<Path, List<Worn>>> worn() {
        return worn;
    }

    /** The surfaces they are drawn in, for whatever else of them is drawn. */
    Surfaced surfaces() {
        return surfaces;
    }

    /** Whether the lifts of {@code block} are in the scene. */
    boolean in(final Housing.Block block) {
        return in.containsKey(block.name());
    }

    private Map<Path, List<Worn>> worn(final Housing.Block block) {
        final Map<Path, List<Worn>> its = new HashMap<>();
        own(block).worn().forEach((path, pieces) -> its.put(new Path(called(block, path.thing()), path.parts()),
                pieces));
        return its;
    }

    private void told() {
        final Map<String, Mover> moving = new TreeMap<>();
        final Map<String, Map<Path, List<Worn>>> drawn = new TreeMap<>();
        in.forEach((name, block) -> {
            own(block).motions().forEach((lift, mover) -> moving.put(called(block, lift), mover));
            drawn.put(name, worn(block));
        });
        motions = moving;
        worn = drawn;
    }

    private String called(final Housing.Block block, final String lifts) {
        return block.name() + ", " + lifts;
    }

    private Own own(final Housing.Block block) {
        return own.get(block.design());
    }

    /** How far {@code at} is from the ground that {@code block} covers. */
    private double off(final Housing.Block block, final Spot at) {
        final Footprint there = block.footprint();
        return Math.hypot(Math.max(0, Math.max(there.across0() - at.across(), at.across() - there.across1())),
                Math.max(0, Math.max(there.along0() - at.along(), at.along() - there.along1())));
    }
}
