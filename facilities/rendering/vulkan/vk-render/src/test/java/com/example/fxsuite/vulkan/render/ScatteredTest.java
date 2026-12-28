package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Which of many things have to be drawn, by their places in the order they were given and in that order. For rays,
 * those round the eye, one that only reaches in from outside too; others as the eye goes on; the same however high it
 * is over them; and all of them, where there is no end to it. For a picture, those its camera has in view, a wide
 * picture having more than a narrow one, without those hidden in it; and all of them, where everything is to be drawn.
 */
class ScatteredTest {

    private final List<Bounds> boxes = List.of(new Bounds(new Spot(0, 0, 0), 500), new Bounds(new Spot(90_000, 0, 0),
            500), new Bounds(new Spot(150_000, 0, 0), 55_000), new Bounds(new Spot(0, 0, 400_000), 500));

    private List<Integer> casting(final double within, final Vec3 eye) {
        return new Scattered(boxes, within).casting(eye);
    }

    /** From forty metres up, a quarter round from top to bottom, looking {@code ahead} with {@code right} of it. */
    private List<Integer> seen(final Vec3 right, final Vec3 ahead, final double aspect) {
        return new Scattered(boxes, 0).seen(new Seeing(new Camera(new Vec3(0, 4_000, -30_000), right, new Vec3(0, 1, 0),
                ahead, 90, 10), aspect));
    }

    @Test
    void whatIsRoundTheEyeCastsAndWhatIsFurtherOffDoesNot() {
        assertEquals(List.of(0, 1, 2), casting(100_000, new Vec3(0, 0, 0)));
        assertEquals(List.of(0, 1, 2), casting(100_000, new Vec3(0, 900_000, 0)), "from high over them");
        assertEquals(List.of(3), casting(100_000, new Vec3(0, 0, 350_000)));
        assertEquals(List.of(0, 1, 2, 3), casting(Double.POSITIVE_INFINITY, new Vec3(0, 0, 0)));
    }

    @Test
    void whatThePictureHasInViewIsDrawnAndWhatItHasNotIsNot() {
        final Vec3 along = new Vec3(0, 0, 1);
        final Vec3 across = new Vec3(1, 0, 0);
        assertEquals(List.of(0, 3), seen(across, along, 1));
        assertEquals(List.of(0, 1, 2, 3), seen(across, along, 4), "a wide picture");
        assertEquals(List.of(1, 2), seen(along.times(-1), across, 1), "looking the other way");
        assertEquals(List.of(), seen(across.times(-1), along.times(-1), 1), "looking away");
        assertEquals(List.of(0, 1, 2, 3), new Scattered(boxes, 0).seen(new Seeing(Optional.empty(),
                (least, most) -> true)));
    }

    @Test
    void whatIsHiddenInThePictureIsNotDrawn() {
        final Seeing open = new Seeing(new Camera(new Vec3(0, 4_000, -30_000), new Vec3(1, 0, 0), new Vec3(0, 1, 0),
                new Vec3(0, 0, 1), 90, 10), 1);
        assertEquals(List.of(0), new Scattered(boxes, 0).seen(new Seeing(open.view(), (least, most) -> least.z()
                > 300_000)));
    }
}
