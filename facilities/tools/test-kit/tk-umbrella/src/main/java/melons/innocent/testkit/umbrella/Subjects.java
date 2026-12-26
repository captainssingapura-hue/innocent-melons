package melons.innocent.testkit.umbrella;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Ball;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Spiral;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.physics.existences.SubWorlds;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * What there is to work on: three as unlike as may be, so that a bench that serves them all has nothing in it for any
 * one. A table of a top and four legs, with a cup on it; two rooms side by side with a doorway between them, and that
 * table in the one; and a spiral ramp, one smooth solid that is mathematics and has no parts, with a
 * crate and a ball on it. To work on another, add it.
 */
public record Subjects() {

    /** All of them. */
    public List<Subject> all() {
        return List.of(table(), rooms(), ramp(), furniture());
    }

    private Umbrella box(final double wide, final double high, final double deep) {
        return new Plain(sized(wide, high, deep));
    }

    /** A box on its frame's level, its middle over the frame's. */
    private Bounds sized(final double wide, final double high, final double deep) {
        return new Bounds(new Spot(-wide / 2, 0, -deep / 2), new Spot(wide / 2, high, deep / 2));
    }

    private Umbrella.Fitted at(final double across, final double up, final double along, final Umbrella part) {
        return new Umbrella.Fitted(new Frame(new Spot(across, up, along)), part);
    }

    private Umbrella tableMade() {
        final Umbrella leg = box(6, 72, 6);
        return new Made(Map.of("top", at(0, 72, 0, box(140, 4, 80)), "left back leg", at(-64, 0, -34, leg),
                "left front leg", at(-64, 0, 34, leg), "right back leg", at(64, 0, -34, leg),
                "right front leg", at(64, 0, 34, leg)));
    }

    private Subject table() {
        return new Subject("the table", tableMade(), List.of(new Subject.Put("the cup", box(8, 10, 8),
                new Path("the table", "top"), new Frame(new Spot(30, 4, 10), 15))));
    }

    private Subject rooms() {
        final Made room = new Made(Optional.of(sized(400, 260, 400)), Optional.of(new SubWorlds.GenericBuilding()),
                Map.of("floor", at(0, 0, 0, box(400, 2, 400))));
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>(Map.of(
                "left room", at(-205, 0, 0, room), "right room", at(205, 0, 0, room),
                "left wall", at(-410, 0, 0, box(10, 260, 400)), "right wall", at(410, 0, 0, box(10, 260, 400)),
                "back wall", at(0, 0, 205, box(830, 260, 10)),
                "front sill", at(0, 0, -205, box(830, 90, 10)),
                "wall between, by the back", at(0, 0, 125, box(10, 260, 150)),
                "wall between, by the front", at(0, 0, -125, box(10, 260, 150)),
                "over the doorway", at(0, 210, 0, box(10, 50, 100)),
                "threshold", at(0, 0, 0, box(10, 2, 100))));
        final Path left = new Path("the rooms", "left room", "floor");
        return new Subject("the rooms", new Made(parts), List.of(
                new Subject.Put("the table", tableMade(), left, new Frame(new Spot(-40, 2, 90), 8)),
                new Subject.Put("the cup", box(8, 10, 8), new Path("the table", "top"),
                        new Frame(new Spot(30, 4, 10), 15))));
    }

    /** A floor with a chair, a bench and a bed on it, to sit and lie on. */
    private Subject furniture() {
        final Path floor = new Path("the furniture", "floor");
        final Furniture made = new Furniture();
        return new Subject("the furniture", new Made(Map.of("floor", at(0, 0, 0, box(700, 2, 600)))), List.of(
                new Subject.Put("the chair", made.chair(), floor, new Frame(new Spot(-220, 2, 60))),
                new Subject.Put("the bench", made.bench(), floor, new Frame(new Spot(0, 2, 120))),
                new Subject.Put("the bed", made.bed(), floor, new Frame(new Spot(230, 2, 20)))));
    }

    private Subject ramp() {
        final Spiral ramp = new Spiral(540, 860, 25, 350, 2.25);
        final Ball ball = new Ball(new Spot(0, 25, 0), 25);
        return new Subject("the spiral ramp", new Plain(ramp.bounds(), ramp), List.of(
                new Subject.Put("the crate", box(60, 60, 60), new Path("the spiral ramp"), on(ramp, 620, 0.62)),
                new Subject.Put("the ball", new Plain(ball.bounds(), ball), new Path("the spiral ramp"),
                        on(ramp, 700, 1.5))));
    }

    /** Upright on a ramp's top, so far out and so many turns from where it begins. */
    private Frame on(final Spiral ramp, final double out, final double turns) {
        final double round = turns * 2 * Math.PI;
        return new Frame(new Spot(Math.sin(round) * out, ramp.top(round), Math.cos(round) * out), turns * 360);
    }
}
