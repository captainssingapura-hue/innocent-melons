package melons.innocent.driving.roads;

import com.example.fxsuite.avatar.sim.Controls;
import com.example.fxsuite.avatar.sim.Lift;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.avatar.sim.Place;
import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.glm.testdrive.GlmChassis;
import melons.innocent.glm.testdrive.GlmDrive;
import melons.innocent.road.tiles.Roads;

import java.util.List;
import java.util.Locale;

/**
 * Roads tried by the engine's own car with nobody at the wheel, and nothing drawn: how it goes.
 *
 * @param roads   the roads
 * @param chassis the car's
 */
public record Trial(Roads roads, GlmChassis chassis) implements Scalar {

    private static final int STEPS = 120;
    /** How far it goes before what is under it is said again. */
    private static final double STRAYED = 5_000;

    /** With the GLM test drive's car. */
    public Trial(final Roads roads) {
        this(roads, new GlmDrive(false).chassis());
    }

    /**
     * How a run went, in centimetres.
     *
     * @param there   whether it came to the end of its way
     * @param road    the road it was on last
     * @param along   how far along that
     * @param off     how far off its lane's middle it came
     * @param offAt   how far along its road that was
     * @param over    how far off the road's surface it came
     * @param overAt  and where
     * @param highest how high it was at its highest
     * @param lowest  and at its lowest
     */
    public record Run(boolean there, String road, double along, double off, double offAt, double over, double overAt,
                      double highest, double lowest) implements Scalar {

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "%s: %s, %.1f m off its lane at %.0f m, %.2f m off its surface at %.0f m",
                    road, there ? "driven" : "stopped at " + Math.round(along / 100) + " m", off / 100, offAt / 100,
                    over / 100, overAt / 100);
        }
    }

    /** One along {@code legs} at {@code speed}, in centimetres a second, for so many {@code seconds} at most. */
    public Run driven(final List<Guide.Leg> legs, final double speed, final double seconds) {
        final Guide guide = new Guide(roads, legs);
        final double[] start = guide.start();
        Lift car = new Lift(-1, chassis.chassis(), new Place(start[0], start[1], start[2] + chassis.ride(),
                start[3]), 0, 0, 0, true, true, 0, 0, 0, 0);
        final Underfoot under = new Underfoot(roads);
        Obstacles world = under.at(start[0], start[1]);
        double saidX = start[0];
        double saidZ = start[1];
        Run run = new Run(false, guide.road(), 0, 0, 0, 0, 0, 0, 0);
        for (long step = 0; step < STEPS * seconds && !guide.over(); step++) {
            final Place at = car.place();
            if (Math.hypot(at.x() - saidX, at.z() - saidZ) > STRAYED) {
                saidX = at.x();
                saidZ = at.z();
                world = under.at(saidX, saidZ);
            }
            final double wheel = guide.wheel(at.x(), at.z(), at.yaw(), car.ahead());
            final double fit = guide.speed(speed);
            car = car.step(new Controls(car.ahead() < fit ? 1 : car.ahead() > 1.1 * fit ? -1 : 0, wheel, 0, 0,
                    true, false, 0, List.of()), 1.0 / STEPS, world, List.of());
            run = after(run, guide, car.place());
        }
        return run;
    }

    /** {@code run}, the car having come to {@code place}. */
    private Run after(final Run run, final Guide guide, final Place place) {
        final double off = guide.off(place.x(), place.z());
        final double bottom = place.height() - chassis.ride();
        final double over = Math.abs(bottom - guide.up());
        return new Run(guide.over(), guide.road(), guide.along(), Math.max(off, run.off()), off > run.off()
                ? guide.along() : run.offAt(), Math.max(over, run.over()), over > run.over() ? guide.along()
                : run.overAt(), Math.max(run.highest(), place.height()), Math.min(run.lowest(), bottom));
    }
}
