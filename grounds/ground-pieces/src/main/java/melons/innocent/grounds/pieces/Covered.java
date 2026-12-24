package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;

import java.util.function.BiConsumer;

/**
 * How much of a picture a place really covers: counted, pixel by pixel, on a picture of it before a sky of a colour
 * nothing is, with no shadows and no glow, so that any pixel of another colour is the place's.
 *
 * @param pixels how many pixels it covers
 * @param across how far from the picture's middle it reaches, across, in pixels
 * @param down   and up or down
 * @param whole  whether all of it is on the picture: none of it lies along the picture's edge
 */
public record Covered(int pixels, int across, int down, boolean whole) {

    /**
     * What is counted on the picture {@code canvas} of {@code place}, readied already, as {@code seen} sees it: all of
     * it but what whatever {@code less} draws hides.
     */
    public Covered(final Canvas canvas, final Laid laid, final Place place, final Camera seen,
                   final BiConsumer<Pass, Camera> less) {
        canvas.drawn(new Vec3(1, 0, 1), new Framed(laid, seen, new Daylight().light()).filling((double) canvas.width()
                / canvas.height()), pass -> {
                    place.drawn(pass, seen);
                    less.accept(pass, seen);
                    place.seenThrough(pass, seen);
                });
        this(canvas.pixels(), canvas.width(), canvas.height());
    }

    /** What is counted on a picture so wide and tall whose sky is all of red and blue and none of green. */
    Covered(final int[] picture, final int wide, final int tall) {
        int all = 0;
        int across = 0;
        int down = 0;
        for (int at = 0; at < picture.length; at++) {
            if ((picture[at] & 0xffffff) != 0xff00ff) {
                all++;
                across = Math.max(across, Math.abs(2 * (at % wide) + 1 - wide) / 2 + 1);
                down = Math.max(down, Math.abs(2 * (at / wide) + 1 - tall) / 2 + 1);
            }
        }
        this(all, across, down, 2 * across < wide && 2 * down < tall);
    }
}
