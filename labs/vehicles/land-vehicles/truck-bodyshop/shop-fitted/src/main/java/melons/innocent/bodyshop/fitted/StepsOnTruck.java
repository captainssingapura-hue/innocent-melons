package melons.innocent.bodyshop.fitted;

import melons.innocent.bodyshop.model.StepsMade;
import melons.innocent.bodyshop.spec.Steps;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.TruckLadder;
import melons.innocent.frame.truck.spec.StepMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.List;

/**
 * What a truck is climbed into by, on the truck: its hangers bolted to the rails' webs under the cab's doors.
 *
 * @param frame the truck's frame
 * @param steps the steps
 */
public record StepsOnTruck(TruckFrame frame, Steps steps) {

    /** Those of a truck with {@code frame}. */
    public StepsOnTruck(final TruckFrame frame) {
        this(frame, new Steps(frame));
    }

    /** {@code truck}, that frame with whatever is on it already, with these on it too, put together. */
    public Assembled on(final Platform truck) {
        return new TruckLadder(frame).stood(joined(truck));
    }

    /** {@code truck} as its parts, and these on it. */
    public Platform joined(final Platform truck) {
        final InFrame under = new InFrame(truck);
        final List<Connection> made = new StepsMade(steps).connections();
        final List<Connection> all = new ArrayList<>(truck.connections());
        for (final StepMounts.Mount mount : steps.mounts().all()) {
            all.add(new Connection(mount.name() + " on the rail", under.named("rail"), mount.name(),
                    made.stream().map(Connection::carrier).filter(p -> p.name().equals(mount.name())).findFirst()
                            .orElseThrow(), StepsMade.RAIL, Joining.BOLTED));
        }
        all.addAll(made);
        return new Platform(truck.name() + ", its steps on it", truck.root(), all);
    }
}
