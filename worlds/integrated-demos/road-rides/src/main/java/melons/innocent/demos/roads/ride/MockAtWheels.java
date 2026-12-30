package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rotor;
import melons.innocent.parts.core.PartAt;
import melons.innocent.vehicles.mocks.Shape;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * What a mock's wheels do: each turns about its own middle, and is steered about it if its axle is.
 *
 * @param shapes which shape each part is
 */
record MockAtWheels(Map<PartAt, Shape> shapes) implements AtWheels {

    @Override
    public boolean stays(final PartAt part) {
        return turns(part).isPresent();
    }

    @Override
    public Optional<Vec3> middle(final PartAt part) {
        return turns(part).map(turns -> shapes.get(part).at());
    }

    private Optional<Shape.Turns> turns(final PartAt part) {
        return Optional.ofNullable(shapes.get(part)).flatMap(Shape::turns);
    }

    @Override
    public Function<PartAt, Mat4> moved(final double steer, final double rolled) {
        final double turned = Math.toRadians(steer);
        return part -> turns(part).map(turns -> {
            final Mat4 there = new Mat4(shapes.get(part).at());
            final Mat4 spun = spun(rolled / turns.radius());
            return there.times(turns.steers() ? steered(turned).times(spun) : spun)
                    .times(new Mat4(shapes.get(part).at().times(-1)));
        }).orElseGet(Mat4::new);
    }

    @Override
    public Function<PartAt, Mat4> spun(final Rotor rotor) {
        return part -> Optional.ofNullable(shapes.get(part)).flatMap(Shape::spins).map(spins -> new
                Mat4(shapes.get(part) .at()).times(switch (spins) {
                    case ROTOR -> spun(-rotor.back()).times(rolled(rotor.aside())).times(steered(rotor.round()));
                    case PROPELLER -> rolled(rotor.pushed());
                    case FAN, SHAFT -> new Mat4();
                }).times(new Mat4(shapes.get(part).at().times(-1)))).orElseGet(Mat4::new);
    }

    /** Each turned about its hub, as the one whose hub is nearest is. */
    @Override
    public Function<PartAt, Mat4> fanned(final List<RoughShown.Fanned> fans) {
        return part -> Optional.ofNullable(shapes.get(part)).flatMap(shape -> shape.spins().map(spins -> fanned(shape
                .at(), spins, nearest(fans, shape.at())))).orElseGet(Mat4::new);
    }

    private Mat4 fanned(final Vec3 at, final Shape.Spins spins, final RoughShown.Fanned fan) {
        final Mat4 own = turnedAt(at, turned(spins, fan));
        return fan.on().map(on -> turnedAt(on.hub(), about(on.faces(), on.round())).times(own)).orElse(own);
    }

    private Mat4 turnedAt(final Vec3 at, final Mat4 turned) {
        return new Mat4(at).times(turned).times(new Mat4(at.times(-1)));
    }

    private Mat4 turned(final Shape.Spins spins, final RoughShown.Fanned fan) {
        return switch (spins) {
            case FAN -> steered(fan.round());
            case SHAFT -> about(fan.faces(), fan.round());
            case ROTOR, PROPELLER -> new Mat4();
        };
    }

    private RoughShown.Fanned nearest(final List<RoughShown.Fanned> fans, final Vec3 hub) {
        return fans.stream().min(Comparator.comparingDouble(fan -> fan.hub().minus(hub).length())).orElseThrow();
    }

    /** Turned {@code r} to the right about {@code way}, one long. */
    private Mat4 about(final Spot way, final double r) {
        final double x = way.across();
        final double y = way.up();
        final double z = way.along();
        final double c = Math.cos(r);
        final double s = Math.sin(r);
        final double less = 1 - c;
        return new Mat4(new double[] {c + x * x * less, x * y * less - z * s, x * z * less + y * s, 0, y * x * less + z
                * s, c + y * y * less, y * z * less - x * s, 0, z * x * less - y * s, z * y * less + x * s, c + z * z
                        * less, 0, 0, 0, 0, 1});
    }

    /** Turned {@code r} about the way along, its top going to the right. */
    private Mat4 rolled(final double r) {
        return new Mat4(new double[] {Math.cos(r), Math.sin(r), 0, 0, -Math.sin(r), Math.cos(r), 0, 0, 0, 0, 1, 0, 0, 0,
            0, 1});
    }

    /** Turned {@code s} to the right about the upright. */
    private Mat4 steered(final double s) {
        return new Mat4(new double[] {Math.cos(s), 0, Math.sin(s), 0, 0, 1, 0, 0, -Math.sin(s), 0, Math.cos(s), 0,
            0, 0, 0, 1});
    }

    /** Turned {@code r} about its axle, its top going ahead. */
    private Mat4 spun(final double r) {
        return new Mat4(new double[] {1, 0, 0, 0, 0, Math.cos(r), -Math.sin(r), 0, 0, Math.sin(r), Math.cos(r), 0,
            0, 0, 0, 1});
    }
}
