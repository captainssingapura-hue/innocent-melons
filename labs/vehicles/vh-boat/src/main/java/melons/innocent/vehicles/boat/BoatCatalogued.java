package melons.innocent.vehicles.boat;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;

import java.util.List;

/** The river boat, for the catalogue. */
public record BoatCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new Entry("river boat", new Named<>(new Vehicles.Boat(), "River boat"), "A Singapore river boat"
                + " in its livery, with a timber cabin and a wheelhouse.").giving(Gives.PARTS, RiverBoat.class,
                        RiverBoat::new).giving(Gives.STATES, RiverBoat.class, RiverBoat::new));
    }
}
