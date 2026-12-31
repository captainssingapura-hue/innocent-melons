package com.example.fxsuite.vulkan.term;

import java.util.List;

/**
 * A fine surface that is only said: pores, creases, grain, the weave of a cloth. The thing's form stays as smooth as
 * it is, and its facing is turned at each pixel as a surface so much higher there would face, so it catches the light
 * as that surface would. The height may be anything a point says of itself: a picture read, a pattern, a noise.
 *
 * <p>It needs nothing of the mesh but what every mesh has, so it turns with a thing that turns and bends with one
 * that bends. It shows only where a pixel is fine enough to tell one rise from the next: whoever uses it lets the
 * height fall away to nothing as a pixel comes to cover more ({@link Seen#covers}).
 *
 * @param high how high the fine surface stands over the form at the point, in the measure the thing is in
 */
public record Embossed(Real high) {

    /** What the way a point of a thing faces goes by, and where it is from the eye. */
    private static final String FACES = "faces";
    private static final String FROM = "from";

    /** The way the fine surface faces at the point, one long: to be said as a surface's facing. */
    public Direction facing() {
        return new Direction(new Applied(Embossing.EMBOSSED, List.of(new Given(FACES, 3), new Given(FROM, 3),
                high.node())));
    }
}
