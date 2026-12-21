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
 * A run read as a picture goes, {@code blend} of the way between its last two steps: each reading asked of the run
 * itself, as it then is. So it is of one moment only while the run is held still, from the first reading to the last
 * ({@link Hold}), as it is on one thread and in a film.
 *
 * @param roaming the run
 * @param blend   how far on from its step before the last to its last
 */
record Asking(Roaming roaming, double blend) implements Pictured {

    @Override
    public Camera camera() {
        return roaming.camera(blend);
    }

    @Override
    public Vec3 foot() {
        return roaming.foot(blend);
    }

    @Override
    public List<Courier.Placed> figures() {
        return roaming.figures(blend);
    }

    @Override
    public List<Courier.Placed> seen() {
        return roaming.seen(blend);
    }

    @Override
    public Optional<Motion> motion() {
        return roaming.motion();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        roaming.drawn(pass, camera, blend);
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        roaming.overlaid(pass, over, blend);
    }
}
