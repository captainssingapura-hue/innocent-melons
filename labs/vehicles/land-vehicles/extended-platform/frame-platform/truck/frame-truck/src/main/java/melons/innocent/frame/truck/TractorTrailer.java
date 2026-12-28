package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.coupling.FifthWheelCoupling;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.trailer.axles.RollingTrailer;
import melons.innocent.frame.trailer.model.TrailerLadder;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.moving.Hinge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A road tractor and the trailer it draws, coupled: the trailer's plate on the fifth wheel, its pin in the jaws, and it
 * turned about that. In the tractor's own frame, over its front axle.
 *
 * @param tractor the tractor
 * @param trailer the trailer
 * @param turned  how far the trailer is turned on it, in degrees: more than nought, its rear end toward the left
 */
public record TractorTrailer(DrivenTruck tractor, RollingTrailer trailer, double turned) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How far one may be turned on the other: until it is square to it. */
    private static final double MOST = 90;

    public TractorTrailer {
        if (tractor.coupling().fifthWheel().isEmpty()) {
            throw new IllegalArgumentException("a tractor with a fifth wheel");
        }
        if (!(Math.abs(turned) <= MOST)) {
            throw new IllegalArgumentException("a trailer turned up to " + MOST + " degrees on its tractor: " + turned);
        }
    }

    /** The long sleeper tractor and the 53 foot container trailer, straight behind it. */
    public TractorTrailer() {
        this(new DrivenTruck(), new RollingTrailer(), 0);
    }

    /** The same two, the trailer turned {@code degrees}. */
    public TractorTrailer turned(final double degrees) {
        return new TractorTrailer(tractor, trailer, degrees);
    }

    /** Where the trailer's pin is, on the fifth wheel's top. */
    public Vec3 pin() {
        return tractor.coupling().fifthWheel().orElseThrow().at();
    }

    /** Both as their parts and how they are joined, the one to the other by its pin; the trailer straight behind. */
    public Platform platform() {
        final Platform draws = tractor.platform();
        final Platform drawn = trailer.platform();
        final Part wheel = new InFrame(draws).named(FifthWheelCoupling.NAME);
        final List<Connection> joined = new ArrayList<>(draws.connections());
        joined.add(new Connection("trailer on its tractor", wheel, FifthWheelCoupling.PIN, drawn.root(),
                TrailerLadder.DRAWN, Joining.HINGE));
        joined.addAll(drawn.connections());
        return new Platform("The tractor and its trailer", draws.root(), joined);
    }

    /** Both put together, the trailer turned as it is. */
    public Assembled assembled() {
        final Assembled straight = new TruckLadder(tractor.rolling().frame()).stood(platform());
        if (turned == 0) {
            return straight;
        }
        final List<Part> its = trailer.platform().parts();
        final List<String> names = its.stream().map(Part::name).toList();
        final Hinge about = new Hinge(pin(), UP);
        final double angle = Math.toRadians(turned);
        final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
        straight.placed().forEach((part, at) -> {
            if (names.contains(part.part().name())) {
                placed.put(turned(part, at, about, angle), new Vec3(0, 0, 0));
            } else {
                placed.put(part, at);
            }
        });
        return new Assembled(placed, straight.gaps(), straight.unreached());
    }

    /** {@code part}, standing {@code at}, as one of its own where it has turned to, its side in its name. */
    private PartAt turned(final PartAt part, final Vec3 at, final Hinge about, final double angle) {
        final Part of = part.shape();
        final Mesh form = of.form();
        final Hinge way = new Hinge(new Vec3(0, 0, 0), UP);
        final Mesh gone = new Mesh(form.points().stream().map(p -> about.turned(p.plus(at), angle)).toList(),
                form.facings().stream().map(f -> way.turned(f, angle)).toList(), form.corners());
        final Part there = new Part(part.said(), of.group(), false, of.points().stream().map(p -> new Point(p.name(),
                about.turned(p.at().plus(at), angle))).toList(), gone, of.made());
        return new PartAt(of.kind().map(there::as).orElse(there), Side.MIDDLE);
    }
}
