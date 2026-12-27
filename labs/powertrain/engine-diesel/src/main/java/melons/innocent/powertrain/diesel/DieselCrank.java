package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.Crankshaft;
import melons.innocent.powertrain.parts.CrankshaftFigures;
import melons.innocent.powertrain.parts.OnCrank;

import java.util.ArrayList;
import java.util.List;

/**
 * What a diesel's {@link Crankshaft} is made to, at rest in its block: a main journal at each main bearing; a pin for
 * each cylinder half the stroke out; a web either side of each pin, on some of them a weight; a nose ahead of the block
 * for what is turned at the front, and behind it a flange for its gear and its flywheel. Its points: each main
 * journal's middle, each pin's, and its two ends.
 *
 * @param figures what the engine is made to
 */
record DieselCrank(DieselFigures figures) {

    private static final Spot AXIS = new Spot(0, 0);

    /** It. */
    Part part() {
        final DieselFigures.Crank crank = figures.crank();
        final int count = figures.cylinders().count();
        final List<Point> points = new ArrayList<>();
        final List<OnCrank.Journal> mains = new ArrayList<>();
        for (int j = 0; j <= count; j++) {
            final double z = figures.main(j);
            points.add(new Point("main " + (j + 1), new Vec3(0, 0, z)));
            mains.add(new OnCrank.Journal(AXIS, z - crank.along() / 2, z + crank.along() / 2, crank.main()));
        }
        final List<CrankshaftFigures.Throwing> cranks = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            points.add(new Point("pin " + (k + 1), new Throws(figures).pin(k, 0)));
            cranks.add(throwOf(k));
        }
        final double front = figures.length();
        final OnCrank.Bolted ahead = moved(crank.ahead(), front);
        points.add(new Point("front", new Vec3(0, 0, ahead.to())));
        points.add(new Point("rear", new Vec3(0, 0, crank.flange().from())));
        final List<OnCrank> ends = List.of(
                new OnCrank.Journal(AXIS, mains.getFirst().to(), ahead.from(), crank.nose()), ahead,
                new OnCrank.Journal(AXIS, crank.flange().to(), mains.getLast().from(), crank.behind()), crank.flange());
        return new Crankshaft(new CrankshaftFigures(mains, cranks, crank.cheeks(), ends, crank.round(), crank.made()))
                .part(figures.name() + " crankshaft", points, new EngineParts.Crankshaft());
    }

    /** How far from the crank's middle anything on it but a rod reaches. */
    double reach() {
        final DieselFigures.Crank crank = figures.crank();
        return Math.max(crank.balance().reach(),
                figures.cylinders().stroke() / 2 + crank.pin() + crank.cheeks().pin());
    }

    /** Cylinder {@code k}'s pin, and the web either side of it, from the journals beside it. */
    private CrankshaftFigures.Throwing throwOf(final int k) {
        final DieselFigures.Crank crank = figures.crank();
        final double half = crank.along() / 2;
        final Vec3 at = new Throws(figures).pin(k, 0);
        final OnCrank.Journal pin = new OnCrank.Journal(new Spot(at.x(), at.y()), at.z() - half, at.z() + half,
                crank.pin());
        return new CrankshaftFigures.Throwing(List.of(pin), List.of(
                new CrankshaftFigures.Web(pin, pin.to(), figures.main(k) - half, crank.balance().on(2 * k)),
                new CrankshaftFigures.Web(pin, figures.main(k + 1) + half, pin.from(),
                        crank.balance().on(2 * k + 1))));
    }

    private OnCrank.Bolted moved(final OnCrank.Bolted end, final double by) {
        return new OnCrank.Bolted(end.from() + by, end.to() + by, end.radius(), end.bolts(), end.out(), end.hole());
    }
}
