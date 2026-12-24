package melons.innocent.rack.vehicles;

import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.rack.model.Rack;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSet;

import java.util.ArrayList;
import java.util.List;

/**
 * What turns of a vehicle on the rack and of the rack under it, wherever its posts have let it to. Asked each frame.
 */
public final class Spun {

    private final Running vehicle;
    private final StoodOn on;
    private final List<Spinning> spinning;

    /** That of {@code vehicle}, which is {@code on} a rack of these {@code figures}. */
    public Spun(final Running vehicle, final StoodOn on, final RackFigures figures) {
        final Rack rack = new Rack(new RackSet(figures, vehicle.stance()).holding(true));
        final double ground = figures.ground();
        this.vehicle = vehicle;
        this.on = on;
        this.spinning = new ArrayList<>(vehicle.spinning().stream().map(s -> s.raised(ground)).toList());
        this.spinning.addAll(rack.spinning());
    }

    /** Where all that turns is, {@code found} so and {@code turns} made; the rest is where it was found. */
    public Posture turned(final StoodOn.Found found, final Turns turns) {
        return found.posture().spun(spinning, turns).with(on.carried(found.resting(), vehicle.shafts(found.resting(),
                turns)));
    }

    /** What turns in it as it is. */
    public List<Spinning> spinning() {
        return List.copyOf(spinning);
    }
}
