package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * A truck's frame on its axles: the front one, and the driven ones behind, two of them or one.
 *
 * @param frame the frame's figures
 */
public record RollingTruck(TruckFrame frame) {

    /** The long sleeper tractor's. */
    public RollingTruck() {
        this(new TruckFrame());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = new TruckLadder(frame).platform();
        final List<Connection> joined = new ArrayList<>(bare.connections());
        joined.addAll(new SteerFront(new SteerPoints(frame)).joined(bare));
        final List<TandemRear> rear = rears();
        rear.forEach(axle -> joined.addAll(axle.joined(bare)));
        if (rear.size() > 1) {
            joined.addAll(rear.getFirst().to(rear.getLast(), joined));
        }
        return new Platform("The truck's frame on its axles", bare.root(), joined);
    }

    /** Its front axle alone, with what holds it and what steers it, where it stands: no frame. */
    public Assembled front() {
        return bare(p -> !rear(p));
    }

    /** Its driven axles alone, with what holds them and the shaft between them, where they stand: no frame. */
    public Assembled rear() {
        return bare(this::rear);
    }

    /** Those of its parts that {@code are} so and not the frame's. */
    private Assembled bare(final Predicate<Part> are) {
        final Map<PartAt, Vec3> its = new LinkedHashMap<>(assembled().placed());
        its.keySet().removeIf(p -> p.part().group() == Group.FRAME || !are.test(p.part()));
        return new Assembled(its, List.of(), List.of());
    }

    private boolean rear(final Part part) {
        return part.name().equals(TandemRear.BETWEEN) || frame.rear().stream()
                .anyMatch(by -> part.name().startsWith(by.called()));
    }

    private List<TandemRear> rears() {
        return frame.rear().stream().map(by -> new TandemRear(new TandemPoints(frame, by))).toList();
    }

    /** What the propeller shaft from the gearbox turns, standing; the part that has it; and that one's point there. */
    public Flange flange() {
        return rears().getFirst().flange();
    }

    public String driven() {
        return rears().getFirst().driven();
    }

    public String drivenAt() {
        return AxleGears.DRIVEN;
    }

    /** Where its right wheels stand and on which tyres. */
    public List<Stood> wheels() {
        final SteerPoints front = new SteerPoints(frame);
        final List<Stood> all = new ArrayList<>(List.of(new Stood("front", front.wheel(), front.axle().tyre())));
        rears().stream().map(TandemRear::points).forEach(by -> {
            all.add(new Stood(by.called() + "inner", by.inner(), by.axle().tyre()));
            all.add(new Stood(by.called() + "outer", by.outer(), by.axle().tyre()));
        });
        return all;
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new TruckLadder(frame).stood(platform());
    }
}
