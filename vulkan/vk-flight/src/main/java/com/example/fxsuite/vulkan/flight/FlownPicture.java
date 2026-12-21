package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.bench.Pictured;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Motion;

import java.util.List;
import java.util.Optional;

/**
 * What a picture reads of a flight, between its last two steps, as a value its steps after do not change: its
 * camera, the ground under it, its figures, how it moves and its readout, all worked out as it was held; and its
 * figure that draws itself, where it has one, drawn by each pass as it stood, without its head in the view from its
 * own eyes but for the rays' gathering, which casts its shadow whole.
 *
 * @param camera  the camera following it
 * @param foot    the ground under it
 * @param figures its figures' parts, whole
 * @param seen    its figures' parts as the view sees them
 * @param motion  how it moves
 * @param readout what it is told by over the picture
 * @param figure  its figure that draws itself, where it draws one
 * @param flier   that figure as it is told it, its head kept
 * @param own     whether the view is from its own eyes
 */
record FlownPicture(Camera camera, Vec3 foot, List<Courier.Placed> figures, List<Courier.Placed> seen,
                    Optional<Motion> motion, Readout readout, Optional<SelfDrawn> figure, Flier flier, boolean own)
        implements Pictured {

    FlownPicture {
        figures = List.copyOf(figures);
        seen = List.copyOf(seen);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        figure.ifPresent(drawing -> drawing.drawn(pass, camera, new Flier(flier.shown(), flier.ground(),
                flier.scale(), own && !pass.gathers())));
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        readout.drawn(pass, over);
    }
}
