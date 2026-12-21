package melons.innocent.testkit;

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
 * What a picture reads of a going told each step, as a value: the going's own, and the lines written over the
 * picture low in its middle, as they were when it was taken.
 *
 * @param going what the going it wraps hands over
 * @param lines the lines written over the picture
 */
record Hinted(Pictured going, Lines lines) implements Pictured {

    @Override
    public Camera camera() {
        return going.camera();
    }

    @Override
    public Vec3 foot() {
        return going.foot();
    }

    @Override
    public List<Courier.Placed> figures() {
        return going.figures();
    }

    @Override
    public List<Courier.Placed> seen() {
        return going.seen();
    }

    @Override
    public Optional<Motion> motion() {
        return going.motion();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        going.drawn(pass, camera);
    }

    @Override
    public void overlaid(final Pass pass, final Overlay.Over over) {
        going.overlaid(pass, over);
        lines.written(pass, over);
    }
}
