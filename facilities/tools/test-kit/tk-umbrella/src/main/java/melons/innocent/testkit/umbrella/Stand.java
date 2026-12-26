package melons.innocent.testkit.umbrella;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Body;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.SubWorlds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The bench with no window: one subject stood on a piece of ground, turned and moved as it is told, with things put on
 * it and taken away, and asked what is near and what is attached to what. It is told of nothing but umbrella objects.
 */
public final class Stand {

    static final String GROUND = "the ground";
    /** How big a piece of ground is, and how high its open air, in centimetres. */
    private static final double WIDE = 20_000;
    private static final double HIGH = 10_000;
    /** How big a crate is that is put there, and how far off what it is put on may be. */
    private static final double CRATE = 40;
    private static final double REACH = 400;
    /** How far off its front a figure begins. */
    private static final double BEFORE = 700;

    private Subject subject;
    private Scene scene;
    private int crates;

    /** {@code subject} stood at the ground's middle. */
    public Stand(final Subject subject) {
        stood(subject);
    }

    /** {@code other} in place of what was stood there, as it is to begin with, and nothing else. */
    public void stood(final Subject other) {
        this.subject = other;
        this.crates = 0;
        this.scene = other.stood(new Scene().changes().rooted(GROUND, new Plain(new Bounds(
                new Spot(-WIDE / 2, 0, -WIDE / 2), new Spot(WIDE / 2, HIGH, WIDE / 2)),
                new SubWorlds.GenericOpenGround()), new Frame()), new Frame()).scene();
    }

    /** Where a figure begins that is to come up to the subject from its front: some way off it, on the ground. */
    public Spot before() {
        final Frame stands = scene.frame(new Path(subject.name()));
        final Bounds round = scene.place(new Path(subject.name())).round();
        return new Spot(subject.in().isEmpty() ? round.middle().across()
                : stands.outward(new Spot(subject.in().getAsDouble(), 0, subject.umbrella().bounds().most().along()))
                .across(), 0, round.most().along() + BEFORE);
    }

    /** What is worked on. */
    public Subject subject() {
        return subject;
    }

    /** Everything as it now is. */
    public Scene scene() {
        return scene;
    }

    /** Everything is as {@code worked} has it from now on, which is a scene come of this one's. */
    void worked(final Scene worked) {
        scene = worked;
    }

    /** The whole of it stands so in the world, and all that is on it with it. */
    public void standing(final Frame stands) {
        if (!scene.thing(subject.name()).attached().stands().equals(stands)) {
            scene = scene.changes().moved(subject.name(), stands).scene();
        }
    }

    /** A crate is put where {@code spot} is, attached to the nearest solid part of anything, if any is near. */
    public Optional<String> put(final Spot spot) {
        final Umbrella crate = new Plain(new Bounds(new Spot(0, 0, 0), CRATE / 2));
        return asked(spot, REACH).stream().findFirst().map(Asked::path).map(path -> {
            final String name = "crate " + ++crates;
            scene = scene.changes().rooted(name, crate, new Frame(spot)).on(name, path).settled(name).scene();
            return name;
        });
    }

    /** The thing nearest {@code place} is taken away, but not the subject itself or the ground. */
    public Optional<String> taken(final Place place) {
        final Optional<String> nearest = scene.things().keySet().stream()
                .filter(name -> !name.equals(subject.name()) && !name.equals(GROUND))
                .filter(name -> !(scene.thing(name).umbrella() instanceof Body))
                .min(Comparator.comparingDouble(name -> scene.far(place, new Path(name))));
        nearest.ifPresent(name -> scene = scene.changes().gone(name).scene());
        return nearest;
    }

    /**
     * What a solid answered of a spot.
     *
     * @param path the solid
     * @param off  how far off its surface is, and which way is out, in the world
     * @param near the nearest of its surface
     */
    public record Asked(Path path, Form.Off off, Spot near) {
    }

    /** Every solid within {@code distance} of {@code spot}, by its own shape, the nearest or the deepest first. */
    public List<Asked> asked(final Spot spot, final double distance) {
        return scene.solids(new Place(spot), distance).stream().map(path -> {
            final Form.Off off = scene.off(path, spot);
            return new Asked(path, off, spot.minus(off.out().times(off.far())));
        }).filter(asked -> asked.off().far() <= distance)
                .sorted(Comparator.comparingDouble(asked -> asked.off().far())).toList();
    }

    /** Each space of anything, but for the open air. */
    public List<Path> spaces() {
        return scene.near(new Place(scene.full(new Path(GROUND))), 0).stream()
                .filter(path -> scene.umbrella(path).space().isPresent() && !path.thing().equals(GROUND)).toList();
    }

    /** What is attached to what, a line to each thing, each further in than its parent. */
    public List<String> tree() {
        final List<String> lines = new ArrayList<>();
        scene.roots().forEach(root -> tree(root, "", lines));
        return lines;
    }

    private void tree(final String name, final String in, final List<String> lines) {
        final String to = scene.thing(name).attached().parent().filter(path -> !path.parts().isEmpty())
                .map(path -> ", on its " + String.join(" / ", path.parts())).orElse("");
        final String space = scene.thing(name).attached().in().map(path -> "   (in " + path + ")").orElse("");
        lines.add(in + name + to + space);
        scene.things().entrySet().stream().filter(other -> other.getValue().attached().parent()
                        .filter(path -> path.thing().equals(name)).isPresent())
                .forEach(other -> tree(other.getKey(), in + "    ", lines));
    }
}
