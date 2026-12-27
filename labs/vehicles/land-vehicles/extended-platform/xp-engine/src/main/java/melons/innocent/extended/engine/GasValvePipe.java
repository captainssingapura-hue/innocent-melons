package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.AirAndFuel;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Hull;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What takes burnt gas from an exhaust manifold up to its cooler: a pipe bent back on itself, a flap near its lower end
 * that a lever under it turns, and folds in it half way so that it gives as each of the two grows hot.
 *
 * @param inside how far round it is inside
 * @param wall   how thick its wall is
 * @param bent   how round it is bent
 * @param folds  its folds
 * @param flap   its flap
 * @param joint  how it is held at both ends
 * @param round  how many flat sides it is round in
 * @param made   what it is made of
 */
public record GasValvePipe(double inside, double wall, double bent, Folds folds, Flap flap, BandJoint joint, int round,
                           Made made) {

    /**
     * Its folds.
     *
     * @param count  how many
     * @param out    how far round it is over them
     * @param length how long they are together
     */
    public record Folds(int count, double out, double length) {
    }

    /**
     * What says how much gas goes through.
     *
     * @param along how far from the pipe's lower end it is
     * @param shaft what it turns on: how far round, and how far out from the pipe's middle
     * @param thick how thick it is
     * @param lever how far out its lever goes, and how thick that is
     */
    public record Flap(double along, Spot shaft, double thick, Spot lever) {
    }

    /**
     * It, called {@code name}, from {@code from} back {@code behind} along the engine's line and up to {@code to}, both
     * its ends facing {@code ahead}. Its points: its two ends, "from" and "to".
     */
    public Part part(final String name, final Vec3 from, final Vec3 to, final Vec3 ahead, final double behind) {
        final double outer = inside + wall;
        final Vec3 low = from.minus(ahead.times(behind));
        final Vec3 high = to.plus(ahead.times(low.minus(to).dot(ahead)));
        final List<Vec3> path = new ArrayList<>(new Bends(List.of(from, low, high, to), bent).course().points());
        final List<Double> rounds = new ArrayList<>(Collections.nCopies(path.size(), outer));
        folded(path, rounds, high.minus(low).unit(), low.plus(high).times(0.5));
        final Vec3 back = ahead.times(-1);
        final List<Mesh> forms = new ArrayList<>(List.of(new BentPipe(new Course(path, 1), rounds, wall, round).mesh(),
                joint.rim(from, back, outer), joint.rim(to, back, outer)));
        forms.addAll(flapped(from.plus(back.times(flap.along())), ahead));
        return new Part(name, Group.EXHAUST, false, List.of(new Point("from", from), new Point("to", to)),
                new Shapes(round).joined(forms), made).as(new AirAndFuel.GasValvePipe());
    }

    /** Puts its folds in the straight run through {@code middle}. */
    private void folded(final List<Vec3> path, final List<Double> rounds, final Vec3 way, final Vec3 middle) {
        int at = 0;
        while (path.get(at).minus(middle).dot(way) < -folds.length() / 2) {
            at++;
        }
        if (path.get(at).minus(middle).dot(way) < folds.length() / 2) {
            throw new IllegalArgumentException("no room for " + folds + " between its bends");
        }
        for (int k = 0; k <= 2 * folds.count(); k++) {
            path.add(at + k, middle.plus(way.times(folds.length() * (k / (2.0 * folds.count()) - 0.5))));
            rounds.add(at + k, k % 2 == 0 ? inside + wall : folds.out());
        }
    }

    /** Its flap, open, its middle at {@code at}; what that turns on, up through the pipe; and the lever under it. */
    private List<Mesh> flapped(final Vec3 at, final Vec3 ahead) {
        final Vec3 up = new Vec3(0, 1, 0);
        final Vec3 across = up.cross(ahead);
        final Outlines outlines = new Outlines(round);
        final Shapes shapes = new Shapes(round);
        final Vec3 under = at.minus(up.times(flap.shaft().v()));
        final List<Spot> lever = new ArrayList<>(outlines.circle(new Spot(0, 0), 2 * flap.shaft().u()));
        lever.addAll(outlines.circle(new Spot(flap.lever().u(), 0), 1.3 * flap.shaft().u()));
        return List.of(shapes.drum(under, at.plus(up.times(flap.shaft().v() * 0.9)), flap.shaft().u()),
                new Plate(outlines.circle(new Spot(0, 0), inside * 0.97), List.of(), at, ahead, up, flap.thick())
                        .mesh(),
                new Plate(new Hull(lever).outline(), List.of(), under.plus(up.times(flap.lever().v() / 2)), across,
                        ahead, flap.lever().v()).mesh());
    }
}
