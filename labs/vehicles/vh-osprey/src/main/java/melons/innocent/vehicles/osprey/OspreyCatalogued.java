package melons.innocent.vehicles.osprey;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;

import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.vehicles.mocks.Sheets;
import melons.innocent.vehicles.mocks.UsualVehicles;

/** The Osprey, for the catalogue. */
public record OspreyCatalogued() {

    private static final double CM = 100;

    /** What is usual of its kind, its rotors, its wing's reach, its length and its height as published. */
    private Sheet sheet() {
        final Figures figures = new Figures();
        final Sheet usual = new Sheets().of(new Vehicles.TiltRotor());
        final Spot least = usual.least();
        final Spot most = usual.most();
        final double longer = figures.length() / CM / (most.along() - least.along());
        return new Sheet(usual.weight(), new Carried.ByRotors(figures.rotorReach() / CM, 2 * figures.rotorsApart()
                / CM, 0, figures.high() / CM, ((Carried.ByRotors) usual.carried()).tilts()), usual.power(),
                usual.blocks()).within(new Spot(least.across(), least.up(), least.along() * longer), new Spot(
                        most.across(), most.up(), most.along() * longer));
    }

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new UsualVehicles().mocked(new Entry("Osprey", new Named<>(new Vehicles.TiltRotor(), "Osprey"), "The V-22, its nacelles"
                + " tilting from upright to ahead."), this::sheet)
                .giving(Gives.PARTS, Osprey.class, Osprey::new).giving(Gives.STATES, Osprey.class, Osprey::new));
    }
}
