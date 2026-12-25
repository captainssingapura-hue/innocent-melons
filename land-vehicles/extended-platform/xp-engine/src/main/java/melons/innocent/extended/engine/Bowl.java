package melons.innocent.extended.engine;

import melons.innocent.vehiclelab.forms.Spot;

import java.util.List;

/**
 * The bowl in a piston's crown a diesel's fuel burns in: shallow in its middle, deepest well out from it, up to a rim.
 * As deep as makes it hold what it is asked to.
 *
 * @param rim   how far round its rim is
 * @param holds how much it holds, in cubic centimetres
 * @param shape how deep it is, as shares of its deepest, so many shares of its rim out, from its middle to its rim
 */
public record Bowl(double rim, double holds, List<Spot> shape) {

    public Bowl {
        shape = List.copyOf(shape);
        if (shape.size() < 3 || shape.getFirst().u() != 0 || shape.getLast().u() != 1 || shape.getLast().v() != 0) {
            throw new IllegalArgumentException("a bowl from its middle out to its rim: " + shape);
        }
    }

    /** How deep it is at its deepest. */
    public double deep() {
        double shares = 0;
        for (int i = 0; i + 1 < shape.size(); i++) {
            shares += turned(shape.get(i), shape.get(i + 1));
        }
        return holds / (shares * rim * rim);
    }

    /** Its floor from its middle out to its rim: how far under the crown, and how far out. */
    public List<Spot> floor() {
        final double deep = deep();
        return shape.stream().map(s -> new Spot(s.v() * deep, Math.max(s.u() * rim, 0.02))).toList();
    }

    /** What is under the line from {@code a} to {@code b}, turned once round. */
    private double turned(final Spot a, final Spot b) {
        final double du = b.u() - a.u();
        final double dv = b.v() - a.v();
        return 2 * Math.PI * du * (a.u() * a.v() + (a.u() * dv + a.v() * du) / 2 + du * dv / 3);
    }
}
