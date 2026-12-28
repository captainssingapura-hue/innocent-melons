package melons.innocent.frame.driveline;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.vehicles.mocks.Sheets;
import melons.innocent.vehicles.mocks.UsualVehicles;

import java.util.List;

/** The pickups, for the catalogue: a frame on its axles with all that drives it, and no body yet, light and heavy. */
public record PickupsCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(pickup("light pickup", "Light pickup", FrameSize.LIGHT, "A pickup for a day's work: its chassis,"
                + " with what drives it, and no body on it."), pickup("heavy pickup", "Heavy pickup", FrameSize.HEAVY,
                "A pickup of three quarters of a ton: its chassis, with what drives it, and no body on it."));
    }

    /** What is usual of its kind, on as long a wheelbase as this size's. */
    private Sheet sheet(final FrameSize size) {
        final Sheet usual = new Sheets().of(new Vehicles.OffRoadCar());
        final Car car = usual.car().orElseThrow();
        final double longer = size.wheelbase() / 100 - car.wheelbase();
        return usual.taking(car.framed(car.wheelbase() + longer, car.track()).sized(car.length() + longer,
                car.reach()));
    }

    private Entry pickup(final String name, final String title, final FrameSize size, final String said) {
        return new UsualVehicles().mocked(new Entry(name, new Named<>(new Vehicles.OffRoadCar(), title), said),
                () -> sheet(size)).giving(Gives.PARTS, Assembled.class, () -> {
                    final Offered offered = new Offered(size);
                    return new Chassis(new PickupFrame(size), offered.engines().getFirst(), offered.springs()
                            .getFirst()).made().assembled();
                });
    }
}
