package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;

import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Steering;
import melons.innocent.core.offroad.Drawing;
import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.vehicles.mocks.Design;
import melons.innocent.vehicles.mocks.Drawn;

import java.util.Optional;

/**
 * A vehicle with a trailer behind it: driven, seen from and heard as the vehicle is; but steered as gently as the
 * trailer wants, which tips over first, and followed from behind that.
 *
 * @param ahead    the vehicle
 * @param trails   the trailer
 */
record WithTrailer(Driveable ahead, Trailing trails) implements Driveable {

    private static final double CM = 100;
    /** How much of what tips a trailer over whoever draws it dares, who feels nothing of it till it goes. */
    private static final double DARES = 0.5;

    /** {@code ahead} drawing {@code behind}, neither of them made yet. */
    WithTrailer(final Design ahead, final Drawn behind) {
        this(new UsualVehicle(ahead.proxy()), new MockTrailer(behind));
    }

    private WithTrailer(final Driveable ahead, final OnItsWheels behind) {
        this(ahead, new Trailing(behind, new Drawing(ahead.sheet(), behind.sheet())));
    }

    @Override
    public Optional<Trailing> trailing() {
        return Optional.of(trails);
    }

    /** How hard the trailer is pushed across before it tips, as a share of its weight, were it stiff as a box. */
    private double tips() {
        final Sheet sheet = trails.it().sheet();
        return ((Carried.OnWheels) sheet.carried()).axles().getLast().track() / 2 / sheet.weight().high();
    }

    @Override
    public Steering steering() {
        final Steering its = ahead.steering();
        return new Steering(Math.min(its.pull(), DARES * tips()), its.calm(), its.top(), its.in(), its.slower(), its
                .back());
    }

    @Override
    public double dares() {
        return Math.min(ahead.dares(), DARES * tips());
    }

    @Override
    public double followed() {
        return ahead.followed() - (trails.it().sheet().least().along() + trails.drawing().by().behind().along()) * CM;
    }

    @Override
    public double looked() {
        return ahead.looked();
    }

    @Override
    public Assembled built() {
        return ahead.built();
    }

    @Override
    public OnShow empty() {
        return ahead.empty();
    }

    @Override
    public OnShow shown() {
        return ahead.shown();
    }

    @Override
    public OnShow within() {
        return ahead.within();
    }

    @Override
    public Leaf<?> kind() {
        return ahead.kind();
    }

    @Override
    public Sheet sheet() {
        return ahead.sheet();
    }

    @Override
    public Drive drive() {
        return ahead.drive();
    }

    @Override
    public Optional<Drivetrain> drivetrain() {
        return ahead.drivetrain();
    }

    @Override
    public Voices voices() {
        return ahead.voices();
    }

    @Override
    public DriversEyes eyes() {
        return ahead.eyes();
    }

    @Override
    public AtWheels wheels() {
        return ahead.wheels();
    }
}
