package melons.innocent.demos.roads.ride;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.extended.seats.DriversEyes;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.parts.core.Assembled;
import melons.innocent.powertrain.alone.PowerUnit;
import melons.innocent.vehicles.mocks.Mock;
import melons.innocent.vehicles.mocks.Parted;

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
        return new MockSeen(parts).shown();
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
}
