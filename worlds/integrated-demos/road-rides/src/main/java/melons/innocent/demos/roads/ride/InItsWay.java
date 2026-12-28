package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

import melons.innocent.core.collision.Body;
import melons.innocent.core.collision.Colliding;
import melons.innocent.core.collision.Mover;
import melons.innocent.core.collision.Nearby;
import melons.innocent.core.collision.Settled;
import melons.innocent.core.collision.Way;
import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;

/**
 * What stands in the way of one machine on the roads, put to the core's collision engine ({@link Colliding}): its own
 * engine moves it as if nothing were, that step is put here, and where the core finds that it met something, its engine
 * is told where it was brought to and puts its step right. Nothing is decided here of what meets what. The road itself
 * and the land it lies on are in nobody's way: they bear a machine, and its engine keeps it on them.
 */
final class InItsWay {

    /** How far back along the road room is looked for, step by step, and how much room ahead is enough, in metres. */
    private static final int BACK = 80;
    private static final double AHEAD = 8;

    private final Lying lying = new Lying();
    private final Colliding colliding = new Colliding();
    private final Supplier<Scene> scene;
    private final Nearby nearby;

    /** In {@code scene} as it is each time, those of its things that {@code bars} says by their names. */
    InItsWay(final Supplier<Scene> scene, final Predicate<String> bars) {
        this.scene = scene;
        this.nearby = new Nearby(bars);
    }

    /** Nothing anywhere. */
    InItsWay() {
        this(Scene::new, any -> false);
    }

    /** What the core finds of a machine that fills {@code body}, gone from {@code from} to {@code to} in a step. */
    List<Brought> found(final Body body, final Driven from, final Driven to, final double seconds) {
        final Way way = new Way(lying.frame(from), lying.frame(to));
        final Settled settled = colliding.settled(scene.get(), nearby, new Mover(body, way, seconds));
        if (settled.met().isEmpty()) {
            return List.of();
        }
        final Spot ahead = settled.at().turned().turned(new Spot(0, 0, 1));
        final double went = way.to().at().minus(way.from().at()).dot(ahead) / seconds;
        final double goes = settled.goes().dot(ahead);
        return List.of(new Brought(settled.at().at(), Math.toDegrees(Math.atan2(ahead.across(), ahead.along())), went > 0
                ? Math.clamp(goes / went, 0, 1) : 0, settled.turning()));
    }

    /**
     * How far along {@code course} a machine that fills {@code body} may be set on its middle: {@code along}, where it
     * has room there and to go on; else the nearest place back from there where it has; and {@code along} still, where
     * there is none.
     */
    double room(final Body body, final Course course, final double along) {
        for (int back = 0; back <= BACK && along - back >= 0; back++) {
            final Way way = new Way(lying.frame(course.at(along - back)), lying.frame(course.at(along - back
                    + AHEAD)));
            if (colliding.clear(scene.get(), nearby, body, way)) {
                return along - back;
            }
        }
        return along;
    }
}
