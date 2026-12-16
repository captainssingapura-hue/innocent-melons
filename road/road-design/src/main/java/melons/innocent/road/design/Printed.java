package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.math.fingerprint.Fingerprint;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Eased;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.RoadProfileAttribute;
import melons.innocent.road.core.Seam;
import melons.innocent.road.core.Width;
import melons.innocent.road.spec.Pose;

import java.util.function.ToDoubleFunction;

/**
 * A road's line as its fingerprint is taken: every place it was worked out at, then each attribute along it, where it
 * changes and what it is through each change.
 *
 * @param line it
 */
record Printed(Alignment line) implements Scalar {

    /** Where through a change its value is taken. */
    private static final double[] THROUGH = {0.25, 0.5, 1};

    Fingerprint fingerprint() {
        Fingerprint print = new Fingerprint();
        for (final Pose knot : line.knots()) {
            print = print.with(knot.x()).with(knot.z()).with(knot.up()).with(knot.heading());
        }
        print = along(print, line.road().slope(), Grade::percent);
        print = along(print, line.road().bend(), Curvature::value);
        for (final Eased<Crossfall> fall : line.road().falls()) {
            print = along(print, fall, Crossfall::percent);
        }
        for (final Eased<Width> width : line.road().widths()) {
            print = along(print, width, Width::wide);
        }
        return print;
    }

    private <A extends RoadProfileAttribute<A>> Fingerprint along(final Fingerprint before, final Eased<A> eased,
                                                                  final ToDoubleFunction<A> value) {
        Fingerprint print = before.with(value.applyAsDouble(eased.first())).with(eased.seams().size());
        for (final Seam<A> seam : eased.seams()) {
            print = print.with(seam.at()).with(seam.length());
            for (final double part : THROUGH) {
                print = print.with(value.applyAsDouble(eased.at(seam.begins() + part * seam.length())));
            }
        }
        return print;
    }
}
