package melons.innocent.vehicles.osprey;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;

import java.util.List;

/** The Osprey, for the catalogue. */
public record OspreyCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new Entry("Osprey", new Named<>(new Vehicles.TiltRotor(), "Osprey"), "The V-22, its nacelles"
                + " tilting from upright to ahead.").giving(Gives.SHEET, Figures.class, Figures::new)
                .giving(Gives.PARTS, Osprey.class, Osprey::new).giving(Gives.STATES, Osprey.class, Osprey::new));
    }
}
