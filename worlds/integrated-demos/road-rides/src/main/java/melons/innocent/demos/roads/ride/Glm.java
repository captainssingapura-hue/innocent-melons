package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.glm.motorcycle.BikeFigures;
import melons.innocent.glm.motorcycle.Motorcycle;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.wheels.WheelSize;
import melons.innocent.vehicles.mocks.Sheets;

/**
 * The GLM motorcycle round its V twin, as the ride has it: put together and stood on its wheels as its bench stands it,
 * the parts its bars turn, and the balance figures it is ridden by: its own wheelbase and lock, and how far it leans
 * before anything but its tyres touches down, found from its parts; its middle's height and how quickly it leans are a
 * road bike's, after the user's paper.
 *
 * @param built   it, put together, its crank lifted off the ground as far as it stands off it
 * @param figures where its parts lie
 * @param steered the names of the parts its bars turn
 */
record Glm(Assembled built, BikeFigures figures, Set<String> steered) {

    private static final double CM = 100;

    Glm() {
        final Motorcycle bike = new Motorcycle();
        final Put put = new Put(bike.platform(), bike.figures());
        this(put.lifted(), bike.figures(), put.steered());
    }

    /** How it is ridden. */
    Bike bike() {
        return new Bike().framed(BikeFigures.WHEELBASE / CM, Math.toRadians(BikeFigures.LOCK)).tuned(0.65, 6, 14,
                new Clearance(built, figures).leans());
    }

    /** The room it fills, as whatever is run into finds it: upright, and nobody on it. */
    Filled filled() {
        return new Filled(built, new Placing(this).carried(new Shown(new Vec3(0, 0, 0), 0, 0, 0, 0, 0)), bike().reach());
    }

    /** Its sheet of figures: what it is ridden by, its own tyres, and what else is usual of a motorcycle. */
    Sheet sheet() {
        return new Sheets().of(new Vehicles.Motorcycle()).taking(bike()).on(List.of(tyre(BikeFigures.FRONT),
                tyre(BikeFigures.REAR)));
    }

    private Tyre tyre(final WheelSize size) {
        return new Tyre(size.radius() / CM, size.wide() / CM);
    }

    /**
     * The platform put together.
     *
     * @param platform it
     * @param figures  where its parts lie
     */
    private record Put(Platform platform, BikeFigures figures) {

        /** Its parts, each lifted so the ground is at nothing. */
        Assembled lifted() {
            final Assembled built = new Assembly(platform).assembled();
            final Vec3 lift = new Vec3(0, -figures.ground(), 0);
            final Map<PartAt, Vec3> placed = new LinkedHashMap<>();
            built.placed().forEach((part, at) -> placed.put(part, at.plus(lift)));
            return new Assembled(placed, built.gaps(), built.unreached());
        }

        /** What its bars turn: its yokes and all they carry. */
        Set<String> steered() {
            final Set<String> steered = new HashSet<>(Set.of("bottom yoke", "top yoke"));
            boolean grew = true;
            while (grew) {
                grew = false;
                for (final Connection joined : platform.connections()) {
                    if (steered.contains(joined.carrier().name()) && steered.add(joined.carried().name())) {
                        grew = true;
                    }
                }
            }
            return Set.copyOf(steered);
        }
    }
}
