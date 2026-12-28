package melons.innocent.frame.driveline;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;

import java.util.List;

/** The pickups, for the catalogue: a frame on its axles with all that drives it, and no body yet, light and heavy. */
public record PickupsCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(pickup("light pickup", "Light pickup", FrameSize.LIGHT, "A pickup for a day's work: its chassis,"
                + " with what drives it, and no body on it."), pickup("heavy pickup", "Heavy pickup", FrameSize.HEAVY,
                "A pickup of three quarters of a ton: its chassis, with what drives it, and no body on it."));
    }

    private Entry pickup(final String name, final String title, final FrameSize size, final String said) {
        return new Entry(name, new Named<>(new Vehicles.OffRoadCar(), title), said).giving(Gives.PARTS,
                Assembled.class, () -> {
                    final Offered offered = new Offered(size);
                    return new Chassis(new PickupFrame(size), offered.engines().getFirst(), offered.springs()
                            .getFirst()).made().assembled();
                });
    }
}
