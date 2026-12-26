package melons.innocent.extended.corner;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * A large car's brake: a plain disc, as big as its wheel lets it be, and a caliper that is one block, astride the disc
 * behind the axle, its furthest corner kept inside the wheel's barrel.
 *
 * @param most  how far round the disc is at most
 * @param thick how thick it is
 * @param wide  how wide the caliper is, across the car
 * @param tall  how tall it is
 * @param reach how long it is, along the car
 */
public record BlockBrake(double most, double thick, double wide, double tall, double reach) implements Brake {

    /** The caliper's boss on the carrier, how round. */
    private static final double BOSS = 2.6;
    /** How far inside the wheel's barrel the caliper's furthest corner keeps. */
    private static final double CLEAR = 0.8;

    /** The GLM's. */
    public BlockBrake() {
        this(17.5, 2, 7, 10, 7);
    }

    @Override
    public double round(final double inside) {
        final double up = tall / 2 + tall / 3;
        final double out = inside - CLEAR;
        return Math.min(most, Math.sqrt(out * out - up * up) - (reach / 2 - 1));
    }

    @Override
    public Mesh disc(final Vec3 at, final double round, final Shapes shapes) {
        final Vec3 across = new Vec3(thick / 2, 0, 0);
        return shapes.drum(at.minus(across), at.plus(across), round);
    }

    @Override
    public Mesh caliper(final WheelEnd points, final double round, final Shapes shapes) {
        final Vec3 wheel = points.wheel();
        final Vec3 middle = new Vec3(points.disc().x(), wheel.y() + tall / 3, wheel.z() - round + 1);
        return shapes.joined(List.of(shapes.box(middle, wide, tall, reach),
                shapes.capsule(points.caliper(), middle, BOSS)));
    }
}
