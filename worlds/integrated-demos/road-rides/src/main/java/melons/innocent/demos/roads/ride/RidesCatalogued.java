package melons.innocent.demos.roads.ride;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Vehicles;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.driving.four.Car;
import melons.innocent.frame.truck.axles.TruckRiding;
import melons.innocent.glm.model.Finished;
import melons.innocent.glm.rider.BikeRidden;
import melons.innocent.glm.testdrive.Wheeling;
import melons.innocent.parts.core.Assembled;

import java.util.List;

/**
 * What is driven and ridden on the roads, for the catalogue: each with its parts, the sheet of figures its engine goes
 * by, and how its wheels turn and are steered.
 */
public record RidesCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(new Entry("large SUV", new Named<>(new Vehicles.OffRoadCar(), "Large SUV"), "The large SUV of"
                + " the GLM platform, a V6 in its bay.").giving(Gives.SHEET, Car.class, () -> new GlmCar(false).car())
                .giving(Gives.PARTS, Finished.class, () -> finished(new GlmCar(false)))
                .giving(Gives.STATES, Wheeling.class, () -> new Wheeling(new GlmCar(false).proportions())),
                new Entry("retro saloon", new Named<>(new Vehicles.RoadCar(), "Retro saloon"), "A fast saloon in an old"
                        + " shape, on the same platform, all four wheels driven.").giving(Gives.SHEET, Car.class,
                                () -> new GlmCar(true).car())
                        .giving(Gives.PARTS, Finished.class, () -> finished(new GlmCar(true)))
                        .giving(Gives.STATES, Wheeling.class, () -> new Wheeling(new GlmCar(true).proportions())),
                new Entry("road tractor", new Named<>(new Vehicles.Truck(), "Road tractor"), "A tractor with a sleeper"
                        + " cab, and no trailer behind it.").giving(Gives.SHEET, Car.class, () -> new Tractor().car())
                        .giving(Gives.PARTS, Finished.class, () -> finished(new Tractor()))
                        .giving(Gives.STATES, TruckRiding.class, () -> new Tractor().riding()),
                new Entry("GLM motorcycle", new Named<>(new Vehicles.Motorcycle(), "GLM motorcycle"), "The GLM"
                        + " motorcycle, built round its V twin.").giving(Gives.SHEET, Bike.class,
                                () -> new Glm().bike())
                        .giving(Gives.PARTS, Assembled.class, () -> new Glm().built())
                        .giving(Gives.STATES, BikeRidden.class, BikeRidden::new));
    }

    /** {@code car} put together, in its own paint. */
    private Finished finished(final CarOnRoad car) {
        return new Finished(car.built(), car.shown().finishes());
    }
}
