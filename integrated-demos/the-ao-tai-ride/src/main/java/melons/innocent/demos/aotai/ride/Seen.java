package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.motorcycle.BikeFigures;

/**
 * The GLM motorcycle on the card, drawn as its bench draws it, carried where the ride has it: turned to its heading,
 * pitched as the road climbs, leaned on its tyres' crowns, its bars and all they carry turned about its steering axis,
 * and its wheels turned as far as it has rolled. Its frame is its bench's, its nought between its axles on the ground.
 *
 * @param bike  the motorcycle
 * @param drawn it on the card
 * @param shown how it is finished
 */
record Seen(Glm bike, PlatformDrawn drawn, OnShow shown) implements AutoCloseable {

    /** It put on {@code card}. */
    Seen(final Glm bike, final Card card, final Laid laid) {
        this(bike, new PlatformDrawn(card, laid, bike.built()), new OnShow());
    }

    /** What of it is solid, by {@code pass} as {@code camera} sees it, as {@code it} has it. */
    void drawn(final Pass pass, final Camera camera, final Shown it) {
        drawn.drawn(pass, camera, shown, carried(it), part -> moved(part, it));
    }

    /** What carries the whole of it from its bench's frame to where it is. */
    private Mat4 carried(final Shown it) {
        final BikeFigures figures = bike.figures();
        final Vec3 middle = new Vec3((figures.frontAxle().x() + figures.rearAxle().x()) / 2, 0, figures.centre());
        final Vec3 crowns = new Vec3(0, BikeFigures.REAR.wide() / 2, 0);
        // its bench's frame has its right on its own left as the world is seen: so it leans right turned the other way
        return new Mat4(it.at()).times(new Turned(new Vec3(0, 1, 0), it.heading() - 90).matrix()).times(new Turned(
                new Vec3(0, 0, 1), Math.toDegrees(it.climb())).matrix()).times(new Turned(new Vec3(1, 0, 0),
                        -Math.toDegrees(it.lean())).matrix(crowns)).times(new Mat4(middle.times(-1)));
    }

    /** How a part is moved within it: turned with its bars, and turning with its wheel. */
    private Mat4 moved(final PartAt part, final Shown it) {
        final String name = part.part().name();
        final BikeFigures figures = bike.figures();
        final Vec3 lift = new Vec3(0, -figures.ground(), 0);
        Mat4 moved = new Mat4();
        if (bike.steered().contains(name)) {
            moved = new Mat4(lift).times(figures.steered(it.bars())).times(new Mat4(lift.times(-1)));
        }
        if (name.startsWith("front ") && turns(name)) {
            moved = moved.times(spun(figures.frontAxle().plus(lift), it.rolled() / BikeFigures.FRONT.radius()));
        } else if (name.startsWith("rear ") && (turns(name) || name.equals("rear pulley"))) {
            moved = moved.times(spun(figures.rearAxle().plus(lift), it.rolled() / BikeFigures.REAR.radius()));
        }
        return moved;
    }

    private boolean turns(final String name) {
        return name.endsWith("wheel") || name.endsWith("tyre") || name.endsWith("brake disc");
    }

    /** A wheel turned so far round its axle, its top going forward. */
    private Mat4 spun(final Vec3 axle, final double radians) {
        return new Turned(new Vec3(0, 0, 1), -Math.toDegrees(radians)).matrix(axle);
    }

    @Override
    public void close() {
        drawn.close();
    }
}
