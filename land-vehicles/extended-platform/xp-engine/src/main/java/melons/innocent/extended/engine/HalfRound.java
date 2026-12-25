package melons.innocent.extended.engine;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * Half a round hole's edge, as each side of a bearing that parts in two has.
 *
 * @param radius how far round the hole is
 */
public record HalfRound(double radius) {

    private static final int STEPS = 24;

    /** Over its middle, from its right to its left. */
    public List<Spot> over() {
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i <= STEPS; i++) {
            final double a = Math.PI * i / STEPS;
            all.add(new Spot(radius * Math.cos(a), i == 0 || i == STEPS ? 0 : radius * Math.sin(a)));
        }
        return all;
    }

    /** Under it, from its left to its right. */
    public List<Spot> under() {
        return over().stream().map(s -> new Spot(-s.u(), -s.v())).toList();
    }
}
