package melons.innocent.glm.engine;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Where an engine's exhaust comes out of its heads, in the block's frame: what a manifold is made to.
 *
 * @param figures the engine's figures
 */
public record ExhaustPorts(EngineFigures figures) {

    /**
     * One port.
     *
     * @param at  its middle on the head's outside
     * @param out the way it points, square to the head's side
     */
    public record Port(Vec3 at, Vec3 out) {
    }

    /** Bank {@code bank}'s, two to a cylinder, from its front. */
    public List<Port> of(final int bank) {
        final HeadFigures head = new HeadFigures(figures);
        final Vec3 out = head.way(bank, new Vec3(-1, 0, 0));
        final List<Port> ports = new ArrayList<>();
        for (int k = 0; k < figures.perBank(); k++) {
            for (final int side : List.of(-1, 1)) {
                ports.add(new Port(head.at(bank, k, new Vec3(-head.side(false) - HeadFigures.WALL / 2,
                        CylinderHead.PORT, side * head.apart())), out));
            }
        }
        return ports;
    }

    /** The place the head calls bank {@code bank}'s first cylinder's exhaust port: in its wall, between its two. */
    public Vec3 first(final int bank) {
        final HeadFigures head = new HeadFigures(figures);
        return head.at(bank, 0, new Vec3(-head.side(false), CylinderHead.PORT, 0));
    }

    /** How far round each is. */
    public double round() {
        return new HeadFigures(figures).port(false);
    }
}
