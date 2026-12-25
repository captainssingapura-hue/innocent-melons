package melons.innocent.extended.engine;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The outline of a cam a roller runs on: what the roller, carried round the cam with its middle where it is to be at
 * each step, never cuts into. So the cam is made to what it is to move, whichever way its roller is carried.
 *
 * @param roller how far round the roller is
 */
public record Rolled(double roller) {

    /** The outline, {@code middles} the roller's middle at each step round, seen on the cam and to the right round. */
    public List<Spot> under(final List<Spot> middles) {
        final int steps = middles.size();
        final List<Spot> cut = new ArrayList<>();
        for (int j = 0; j < steps; j++) {
            final Spot before = middles.get((j + steps - 1) % steps);
            final Spot after = middles.get((j + 1) % steps);
            final double du = after.u() - before.u();
            final double dv = after.v() - before.v();
            final double run = Math.hypot(du, dv);
            cut.add(new Spot(middles.get(j).u() + roller * dv / run, middles.get(j).v() - roller * du / run));
        }
        return cut;
    }
}
