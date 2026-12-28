package melons.innocent.frame.truck;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.core.driving.four.Car;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.frame.trailer.axles.RollingTrailer;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.vehicles.mocks.Sheets;
import melons.innocent.vehicles.mocks.UsualVehicles;

import java.util.List;

/**
 * The rigid truck and the container trailer, for the catalogue. The road tractor is said where it has its cab on, by
 * the rides.
 */
public record TrucksCatalogued() {

    /** What is usual of a truck, on this one's wheelbase, which is to the middle of its driven axles. */
    private Sheet rigid() {
        final Sheet usual = new Sheets().of(new Vehicles.Truck());
        final Car car = usual.car().orElseThrow();
        final double longer = TruckKind.RIGID.wheelbase() / 100 - car.wheelbase();
        return usual.taking(car.framed(car.wheelbase() + longer, car.track()).sized(car.length() + longer,
                car.reach()));
    }

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(new UsualVehicles().mocked(new Entry("rigid truck", new Named<>(new Vehicles.Truck(), "Rigid truck"), "A truck that carries"
                + " its load itself: its chassis, with what drives it, and neither cab nor body on it."), this::rigid)
                .giving(Gives.PARTS, Assembled.class, () -> new TruckChassis(TruckKind.RIGID).made().assembled())
                .giving(Gives.STATES, TruckRiding.class, () -> new TruckChassis(TruckKind.RIGID).made().truck()
                        .riding()),
                new Entry("container trailer", new Named<>(new Vehicles.Trailer(), "Container trailer"), "A trailer for"
                        + " a shipping container, drawn by a tractor.").giving(Gives.PARTS, Assembled.class,
                                () -> new RollingTrailer().assembled()));
    }
}
