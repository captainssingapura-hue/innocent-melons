package melons.innocent.frame.truck.axles;

import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.SharedAir;
import melons.innocent.extended.travel.Springing;

import java.util.ArrayList;
import java.util.List;

/**
 * The air a truck's driven axles stand on, all of its air springs on one pipe, so every one is as hard pressed as the
 * others and both axles always carry alike. One valve lets air in as the frame rides too low over the first of them and
 * out as it rides too high, as a comparable tractor's does, so that once it has settled it rides as high laden as
 * empty; until the air in its tanks is as hard pressed as it gets, or there is none left to let out.
 *
 * <p>Claude's estimates: how far out the valve is by when it has let in or out most of what it can; and that 8.3 bar is
 * all there is.
 *
 * @param points   the first of the axles
 * @param axles    how many of them there are; they come after the front one
 * @param standing how hard each of their wheels is pushed down as it stands, in newtons
 */
record TandemAir(TandemPoints points, int axles, double standing) implements SharedAir {

    private static final double SUPPLIED = 8.3;
    private static final double VALVE = 0.4;
    private static final double BAR = 1e5;

    @Override
    public List<Springing.Pushed> at(final List<Lifted> lifted) {
        final double all = pushes(lifted.get(1).middle());
        final List<Springing.Pushed> pushed = new ArrayList<>(List.of(new Springing.Pushed(0, 0)));
        for (int k = 0; k < axles; k++) {
            pushed.add(new Springing.Pushed(all, all));
        }
        return pushed;
    }

    /** How hard each wheel is pushed down, the first axle {@code up} against the frame. */
    private double pushes(final double up) {
        final double most = most();
        final double set = Math.log(standing / (most - standing));
        return most / (1 + Math.exp(-up / VALVE - set));
    }

    /** The most it can push a wheel down with. */
    double most() {
        return SUPPLIED * BAR * Math.PI * points.axle().air().acts() * points.axle().air().acts() * 1e-4 * lever();
    }

    /** How hard pressed it is, in bar, each wheel pushed down with {@code newtons}. */
    double pressure(final double newtons) {
        return points.axle().air().pressure(newtons / lever());
    }

    /** How many times as hard as an air spring pushes its leaf the axle is pushed, nearer the leaf's eye as it is. */
    private double lever() {
        return (points.eye().z() - points.base().z()) / (points.eye().z() - points.seat().z());
    }
}
