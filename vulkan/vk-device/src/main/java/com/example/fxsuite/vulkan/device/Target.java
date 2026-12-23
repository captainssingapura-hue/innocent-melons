package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * Somewhere a frame is drawn: a window, or a picture with no window. Whatever draws is handed one of these and
 * cannot tell which it has, so what is checked in a picture is what is shown in a window.
 */
public interface Target {

    /** How many pixels wide it is now. */
    int width();

    /** How many pixels tall it is now. */
    int height();

    /**
     * A frame drawn: the whole of it cleared to {@code sky} (as much red, green and blue as it has), every look
     * drawn with told what {@code frame} holds, and whatever {@code drawing} draws drawn over the sky. What draws
     * is handed to {@code drawing} and draws only until {@code drawing} is done.
     */
    void drawn(Vec3 sky, Filling frame, Consumer<Pass> drawing);

    /**
     * The same, with a picture of depths drawn beforehand for its looks to look things up in: {@code looked}. Drawn
     * with none, as above, a look that looks anything up finds the furthest there is everywhere.
     */
    void drawn(Vec3 sky, Filling frame, Depths looked, Consumer<Pass> drawing);

    /**
     * The same, with what stands in the frame gathered beforehand for its looks to ask rays of: {@code stood}. Drawn
     * with none, as above, a look that asks a ray finds nothing standing anywhere.
     */
    void drawn(Vec3 sky, Filling frame, Standing stood, Consumer<Pass> drawing);

    /**
     * From the next frame on, each frame drawn on {@code wide} where there is one, and brought from it onto this as
     * its looks bring it; or, with none, drawn on this as it always was.
     */
    void widened(Optional<Wide> wide);

    /**
     * From the next frame on, each frame's looks lit by {@code lamps} where there are any, those that can be: what is
     * drawn on a wide picture, by looks built to be lit; or, with none, by nothing but the light the frame tells.
     */
    void lit(Optional<Lamps> lamps);

    /**
     * From the next frame on, each frame's looks that read pictures reading them from {@code pictures} where there is
     * such a stack; or, with none, from one white picture, whatever layer they ask for.
     */
    void pictured(Optional<Pictures> pictures);
}
