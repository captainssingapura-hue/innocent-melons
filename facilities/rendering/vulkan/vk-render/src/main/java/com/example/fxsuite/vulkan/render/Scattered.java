package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.visibility.Around;
import melons.innocent.core.visibility.Region;
import melons.innocent.core.visibility.Squares;

import java.util.BitSet;
import java.util.List;
import java.util.stream.IntStream;

/**
 * Which of many things that stay where they are have to be drawn. For a picture, those in its view and not known to
 * be hidden there ({@link Seeing}). For rays, those round the eye, as far as whoever has them says: they cast a
 * shadow and show in mirrors, and none further off, whose shadows would be too small to tell. A few things may each be
 * asked whether they are in view, as a {@link Whole} does of itself; asking each of thousands is dear, and here what is
 * far out of view is passed over together.
 */
public final class Scattered {

    private final Squares<Integer> things = new Squares<>();
    private final List<Bounds> boxes;
    private final double within;

    /**
     * Of things each within its own of {@code boxes}, in their order; those {@code within} so many centimetres each
     * way of the eye cast a shadow.
     */
    public Scattered(final List<Bounds> boxes, final double within) {
        this.boxes = List.copyOf(boxes);
        this.within = within;
        for (int one = 0; one < boxes.size(); one++) {
            things.entered(one, boxes.get(one));
        }
    }

    /** Those {@code pass} has to draw, each by its place in the order they were given, and in that order. */
    public List<Integer> by(final Pass pass, final Camera camera) {
        return pass.gathers() ? casting(camera.eye()) : seen(new Seeing(pass, camera));
    }

    /** Those that cast while the eye is at {@code eye}. */
    List<Integer> casting(final Vec3 eye) {
        return in(new Around(new Spot(eye.x(), eye.y(), eye.z()), within));
    }

    /** Those {@code seeing} has to be drawn. */
    List<Integer> seen(final Seeing seeing) {
        return seeing.view().map(view -> in(view).stream().filter(one -> !seeing.hidden(boxes.get(one))).toList())
                .orElseGet(() -> IntStream.range(0, things.count()).boxed().toList());
    }

    /** In the order they were given: things drawn in another order may come out otherwise where they touch. */
    private List<Integer> in(final Region region) {
        final BitSet found = new BitSet(things.count());
        things.within(region).forEach(found::set);
        return found.stream().boxed().toList();
    }
}
