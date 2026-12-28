package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import melons.innocent.glm.model.Proportions;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;

/**
 * What the GLM cars' parts do as their wheels turn, as the GLM's own test drive has them.
 *
 * @param wheeling how its wheels turn
 */
record GlmAtWheels(Wheeling wheeling) implements AtWheels {

    /** What turns with a wheel, at the front called after its corner: the GLM test drive's own list. */
    private static final List<String> WHEEL = List.of("wheel carrier", "hub", "brake disc", "brake shield",
            "brake caliper", "wheel", "tyre");

    @Override
    public boolean stays(final PartAt part) {
        final String name = part.part().name();
        return WHEEL.contains(name.startsWith("front ") ? name.substring("front ".length()) : name);
    }

    @Override
    public Function<PartAt, Mat4> moved(final double steer, final double rolled) {
        return part -> wheeling.moved(part, steer, rolled);
    }

    @Override
    public Optional<Vec3> middle(final PartAt part) {
        final Proportions its = wheeling.proportions();
        return stays(part) ? Optional.of(new Vec3((part.side() == Side.LEFT ? -1 : 1) * its.halfTrack(), its.tyre(),
                part.part().name().startsWith("front ") ? 0 : its.back())) : Optional.empty();
    }
}
