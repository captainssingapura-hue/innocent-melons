package melons.innocent.vehiclelab.motorcycle;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;

import java.util.List;

/** The boxer, for the catalogue. */
public record BoxerCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new Entry("boxer motorcycle", new Named<>(new Vehicles.Motorcycle(), "Boxer motorcycle"),
                "A motorcycle with a cylinder lying flat out to either side.").giving(Gives.PARTS, Boxer.class,
                        Boxer::new).giving(Gives.STATES, Boxer.class, Boxer::new));
    }
}
