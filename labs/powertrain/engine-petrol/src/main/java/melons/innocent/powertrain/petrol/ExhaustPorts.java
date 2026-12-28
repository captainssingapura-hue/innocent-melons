package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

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

    /** Bank {@code bank}'s, two to a cylinder, a pushrod engine's one, from its front. */
    public List<Port> of(final int bank) {
        if (figures.pushrod().isPresent()) {
            return single(new PushrodHead(figures, figures.pushrod().get()), bank);
        }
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

    private List<Port> single(final PushrodHead head, final int bank) {
        final Vec3 out = head.way(bank, new Vec3(-1, 0, 0));
        final List<Port> ports = new ArrayList<>();
        for (int k = 0; k < figures.perBank(); k++) {
            ports.add(new Port(head.at(bank, k, head.out(bank, false)).plus(out.times(HeadFigures.WALL / 2)), out));
        }
        return ports;
    }

    /** The place the head calls bank {@code bank}'s first cylinder's exhaust port: in its wall, between its two. */
    public Vec3 first(final int bank) {
        if (figures.pushrod().isPresent()) {
            final PushrodHead head = new PushrodHead(figures, figures.pushrod().get());
            return head.at(bank, 0, head.out(bank, false));
        }
        final HeadFigures head = new HeadFigures(figures);
        return head.at(bank, 0, new Vec3(-head.side(false), CylinderHead.PORT, 0));
    }

    /**
     * Where spark plugs come out of bank {@code bank}'s head beside its ports, which what is bolted on there leaves
     * room for; none where they are in the middle of the head's top.
     */
    public List<Vec3> plugs(final int bank) {
        return figures.pushrod().map(p -> new PushrodHead(figures, p)).map(head -> IntStream.range(0,
                figures.perBank()).mapToObj(k -> head.at(bank, k, new PlugWell(head, bank, k).mouth())).toList())
                .orElse(List.of());
    }

    /** How far round each is. */
    public double round() {
        return figures.pushrod().map(p -> new PushrodHead(figures, p).port(false))
                .orElseGet(() -> new HeadFigures(figures).port(false));
    }
}
