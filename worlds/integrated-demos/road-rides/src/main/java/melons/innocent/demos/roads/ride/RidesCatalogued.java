package melons.innocent.demos.roads.ride;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.glm.model.Finished;
import melons.innocent.glm.rider.BikeRidden;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.Assembled;
import melons.innocent.vehicles.mocks.UsualVehicles;

import java.util.List;
import java.util.function.Supplier;

/**
 * What is driven and ridden on the roads, for the catalogue: each with its parts, the sheet of figures its engine goes
 * by, and how its wheels turn and are steered.
 */
public record RidesCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(suv(), saloon(), tractor(), motorcycle());
    }

    private Entry suv() {
        return with(new Entry("large SUV", new Named<>(new Vehicles.OffRoadCar(), "Large SUV"),
                "The large SUV of the GLM platform, a V6 in its bay."), () -> new GlmCar(false))
                .giving(Gives.STATES, Wheeling.class, () -> new Wheeling(new GlmCar(false).proportions()));
    }

    private Entry saloon() {
        return with(new Entry("retro saloon", new Named<>(new Vehicles.RoadCar(), "Retro saloon"),
                "A fast saloon in an old shape, on the same platform, all four wheels driven."), () -> new GlmCar(true))
                .giving(Gives.STATES, Wheeling.class, () -> new Wheeling(new GlmCar(true).proportions()));
    }

    private Entry tractor() {
        return with(new Entry("road tractor", new Named<>(new Vehicles.Truck(), "Road tractor"),
                "A tractor with a sleeper cab, and no trailer behind it."), Tractor::new)
                .giving(Gives.STATES, TruckRiding.class, () -> new Tractor().riding());
    }

    private Entry motorcycle() {
        return new UsualVehicles().mocked(new Entry("GLM motorcycle", new Named<>(new Vehicles.Motorcycle(),
                "GLM motorcycle"), "The GLM motorcycle, built round its V twin."), () -> new Glm().sheet())
                .giving(Gives.PARTS, Assembled.class, () -> new Glm().built())
                .giving(Gives.STATES, BikeRidden.class, BikeRidden::new);
    }

    /** {@code entry} giving {@code car}'s parts, its sheet and the mock made to that. */
    private Entry with(final Entry entry, final Supplier<CarOnRoad> car) {
        return new UsualVehicles().mocked(entry, () -> car.get().sheet())
                .giving(Gives.PARTS, Finished.class, () -> finished(car.get()));
    }

    /** {@code car} put together, in its own paint. */
    private Finished finished(final CarOnRoad car) {
        return new Finished(car.built(), car.shown().finishes());
    }
}
