package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.model.Finishes;
import melons.innocent.glm.model.MadeOf;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.forms.Coat;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.vehicles.mocks.Mock;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Shape;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * A car's mock in its place: made from its sheet, and drawn and turned as that has it; driven by the same works and the
 * same figures, so that no engine can tell the one from the other.
 *
 * @param of    the car it stands for
 * @param parts the mock, put together
 */
record MockCar(CarOnRoad of, Parted parts) implements CarOnRoad {

    /** The one of {@code of}. */
    MockCar(final CarOnRoad of) {
        this(of, new Parted(new Mock(of.kind(), of.sheet())));
    }

    @Override
    public Assembled built() {
        return parts.built();
    }

    @Override
    public Leaf<?> kind() {
        return of.kind();
    }

    @Override
    public Sheet sheet() {
        return of.sheet();
    }

    @Override
    public OnShow shown() {
        Finishes finishes = new Finishes();
        for (final Shape shape : parts.shapes().values()) {
            finishes = finishes.with(shape.name(), new Coat(Coat.Kind.GLOSS_PAINT, shape.sort().colour()));
        }
        return new OnShow(finishes, Set.of(), new MadeOf());
    }

    @Override
    public PowerUnit<?> unit() {
        return of.unit();
    }

    @Override
    public Powered drive() {
        return of.drive();
    }

    @Override
    public DriversEyes eyes() {
        return of.eyes();
    }

    @Override
    public AtWheels wheels() {
        return new MockAtWheels(parts.shapes());
    }

    /** The room its car fills, and not what is drawn for it: whatever runs into it can tell no more than an engine. */
    @Override
    public Filled filled() {
        return of.filled();
    }

    @Override
    public double looked() {
        return of.looked();
    }

    @Override
    public double followed() {
        return of.followed();
    }

    /**
     * What its wheels do: each turns about its own middle, and is steered about it if its axle is.
     *
     * @param shapes which shape each part is
     */
    private record MockAtWheels(Map<PartAt, Shape> shapes) implements AtWheels {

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
}
