package melons.innocent.frame.truck;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.frame.trailer.axles.RollingTrailer;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;

import java.util.List;

/**
 * The rigid truck and the container trailer, for the catalogue. The road tractor is said where it has its cab on, by
 * the rides.
 */
public record TrucksCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(new Entry("rigid truck", new Named<>(new Vehicles.Truck(), "Rigid truck"), "A truck that carries"
                + " its load itself: its chassis, with what drives it, and neither cab nor body on it.")
                .giving(Gives.PARTS, Assembled.class, () -> new TruckChassis(TruckKind.RIGID).made().assembled())
                .giving(Gives.STATES, TruckRiding.class, () -> new TruckChassis(TruckKind.RIGID).made().truck()
                        .riding()),
                new Entry("container trailer", new Named<>(new Vehicles.Trailer(), "Container trailer"), "A trailer for"
                        + " a shipping container, drawn by a tractor.").giving(Gives.PARTS, Assembled.class,
                                () -> new RollingTrailer().assembled()));
    }
}
