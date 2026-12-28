package melons.innocent.frame.pickup.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.pickup.spec.EngineFoot;
import melons.innocent.frame.pickup.spec.EngineShelf;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.spec.Crossmember;

/**
 * Where an engine's right mount stands on a frame, whichever way that holds one.
 *
 * @param frame the frame
 */
public record EngineStand(PickupFrame frame) {

    /** What the part of the frame it is bolted to is called. */
    public String part() {
        return switch (frame.engineRest()) {
            case final EngineShelf shelf -> EngineShelf.NAME;
            case final EngineFoot foot -> foot.crossmember();
        };
    }

    /** The point of that part. */
    public String point() {
        return switch (frame.engineRest()) {
            case final EngineShelf shelf -> EnginePerch.MOUNT;
            case final EngineFoot foot -> Crossbar.ENGINE;
        };
    }

    /** Where it is: the ground at nought, and the front axle's line at nought along. */
    public Vec3 at() {
        return switch (frame.engineRest()) {
            case final EngineShelf shelf -> new EnginePerch(frame, shelf).at();
            case final EngineFoot foot -> {
                final Crossbar bar = new Crossbar(frame, on(foot));
                yield bar.at().plus(bar.part().point(Crossbar.ENGINE).at());
            }
        };
    }

    private Crossmember on(final EngineFoot foot) {
        return frame.crossmembers().stream().filter(c -> c.name().equals(foot.crossmember())).findFirst()
                .orElseThrow();
    }
}
