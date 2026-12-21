package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * What a picture reads of a run, all of one moment: the run between the same two of its steps and the same share
 * of the way between them, whoever asks and however long the picture takes. Either the run itself, read while it is
 * held still ({@link Asking}), or a value the run hands over that its steps after do not change
 * ({@link Roaming#pictured}). In the renderer's frame, height counted up, centimetres and degrees.
 */
public interface Pictured {

    /** The camera as the run would have it: following its lead. */
    Camera camera();

    /** The spot on the ground under the lead, for the sun's picture to be drawn round. */
    Vec3 foot();

    /** Every figure's parts, as they are drawn, whole: what casts shadows. */
    List<Courier.Placed> figures();

    /** Every figure's parts as whoever's view the picture is sees them. */
    List<Courier.Placed> seen();

    /** How the lead is moving, where it is known. */
    Optional<Motion> motion();

    /** What the run draws of its own, solid, by {@code pass} as {@code camera} sees it. */
    void drawn(Pass pass, Camera camera);

    /** What it draws over the picture, by {@code pass}. */
    void overlaid(Pass pass, Overlay.Over over);
}
