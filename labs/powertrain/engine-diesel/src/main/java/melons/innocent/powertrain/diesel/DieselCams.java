package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.Camshaft;
import melons.innocent.powertrain.parts.Rolled;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleUnaryOperator;

/**
 * What a diesel's {@link Camshaft}s are made to: a journal in each of its housing's bearings; a lobe under each
 * cylinder's rocker, and on the exhausts' one under its brake's, each cut to what that rocker's roller is to do
 * ({@link Rolled}); and behind the block a flange for its gear. It turns half as fast as the crank.
 *
 * @param plan where all is on the head
 * @param in   the inlets' camshaft, or the exhausts'
 */
record DieselCams(HeadPlan plan, boolean in) {

    /** It. Its points: its middle, and the back of its flange. */
    Part part() {
        final TopFigures.Cams cams = plan.top().cams();
        final double half = cams.journal().v() / 2;
        final List<Camshaft.Length> round = new ArrayList<>(List.of(cams.behind()));
        for (int j = 0; j <= plan.figures().cylinders().count(); j++) {
            round.add(new Camshaft.Length(plan.figures().main(j) - half, plan.figures().main(j) + half,
                    cams.journal().u()));
        }
        final List<Camshaft.Lobe> lobes = new ArrayList<>();
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            lobes.add(new Camshaft.Lobe(plan.figures().along(k), cams.lobe(), lobe(k)));
            if (!in) {
                lobes.add(new Camshaft.Lobe(plan.figures().along(k) + plan.top().brake().rocker().fork().along(),
                        plan.top().brake().lobe(), braking(k)));
            }
        }
        return new Camshaft(new Camshaft.Length(cams.behind().to(), plan.figures().length() - cams.ahead(),
                cams.shaft()), Optional.empty(), round, lobes, cams.round(), cams.made())
                .part(plan.figures().name() + (in ? " inlet" : " exhaust") + " camshaft", this::axis,
                        List.of(new Point("middle", axis(plan.figures().length() / 2)),
                                new Point("gear", axis(cams.behind().from()))), new EngineParts.Camshaft());
    }

    /** How far it has gone from where it was made, the crank turned {@code turned} degrees on from rest. */
    Mat4 moved(final double turned) {
        return new Mat4(axis(0)).times(new Turned(HeadPlan.ALONG, gone(turned)).matrix())
                .times(new Mat4(axis(0).times(-1)));
    }

    /** Cylinder {@code k}'s lobe as it stands at rest, about its middle. */
    List<Spot> lobe(final int k) {
        return cut(turned -> plan.lift(in, k, turned));
    }

    /** The same of its brake's. */
    List<Spot> braking(final int k) {
        return cut(turned -> plan.top().brake().pushed(plan.since(k, turned)));
    }

    /** A lobe that pushes a rocker's nose down as far as {@code down} says at each turn of the crank. */
    private List<Spot> cut(final DoubleUnaryOperator down) {
        final TopFigures.Cams cams = plan.top().cams();
        final Vec3 middle = axis(0);
        final List<Spot> rolled = new ArrayList<>();
        for (int j = 0; j < cams.steps(); j++) {
            final double turned = ValveTimes.CYCLE * j / cams.steps();
            final Vec3 roller = plan.at(in, plan.swinging(in).roller(down.applyAsDouble(turned)), 0).minus(middle);
            final double back = -Math.toRadians(gone(turned));
            rolled.add(new Spot(roller.x() * Math.cos(back) - roller.y() * Math.sin(back),
                    roller.x() * Math.sin(back) + roller.y() * Math.cos(back)));
        }
        return new Rolled(plan.top().rockers().roller()).under(cams.turns() > 0 ? rolled : rolled.reversed());
    }

    private double gone(final double turned) {
        return turned * plan.top().cams().turns();
    }

    private Vec3 axis(final double z) {
        return plan.at(in, plan.swinging(in).cam(), z);
    }
}
