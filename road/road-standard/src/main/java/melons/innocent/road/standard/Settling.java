package melons.innocent.road.standard;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Limits;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * A road settled by its rules: whatever it leaves unstated that its standard says, stated so; and whatever it states,
 * kept. Settled twice it is as settled once.
 *
 * @param rules what it keeps to
 */
public record Settling(Rules rules) implements StatelessFunctionalObject {

    /** How much of the grip there is a bend may take and its crown still be kept, as on a straight. */
    private static final double SLIGHT = 1.0 / 3;

    /** {@code road} settled: its headroom, and each section's falls, pavement and limits. */
    public Road settled(final Road road) {
        return road.laid(road.sections().stream().map(section -> settled(road, section)).toList())
                .clear(road.headroom().or(rules.room().headroom()));
    }

    private Section settled(final Road road, final Section section) {
        final List<Laid> laid = new ArrayList<>();
        for (int k = 0; k < section.laid().size(); k++) {
            final Laid strip = section.laid().get(k);
            final Strip kind = road.strips().listed().get(k);
            laid.add(new Laid(strip.wide(), new Given.Stated<>(strip.fall().or(fall(kind, k < road.strips().line(),
                    section.bend().curvature()))), new Given.Stated<>(strip.pavement().or(rules.built().of(kind)))));
        }
        final Limits own = section.limits();
        return section.across(laid).within(new Limits(either(own.bank(), rules.limits().bank()),
                either(own.cutting(), rules.limits().cutting()), either(own.land(), rules.limits().land())));
    }

    /** How a strip falls across, to the left of the road's line or not, in a bend of {@code curvature}. */
    private Crossfall fall(final Strip strip, final boolean left, final double curvature) {
        return new Crossfall(switch (strip) {
            case Strip.Lane lane -> carriageway(left, curvature);
            case Strip.Shoulder shoulder -> carriageway(left, curvature);
            case Strip.Footway footway -> left ? rules.falls().footway() : -rules.falls().footway();
            case Strip.Kerb kerb -> 0;
            case Strip.Barrier barrier -> 0;
        });
    }

    /**
     * How the carriageway falls: from its line to either side on a straight and in a slight bend; in any other, all of
     * it into the bend, by its camber at least, and as much more as shares the push sideways between its banking and
     * its tyres as the tightest bend does. In percent, to the right above nothing.
     */
    public double carriageway(final boolean left, final double curvature) {
        final Falls falls = rules.falls();
        final double push = Math.abs(rules.motion().push(curvature));
        final double grip = rules.motion().grip();
        if (curvature == 0 || push + falls.camber() / 100 <= grip * SLIGHT) {
            return left ? -falls.camber() : falls.camber();
        }
        final double share = falls.banking() / (falls.banking() + 100 * grip);
        return Math.signum(curvature) * Math.clamp(100 * push * share, falls.camber(), falls.banking());
    }

    private Given<Double> either(final Given<Double> own, final Given<Double> standard) {
        return own.stated().isPresent() ? own : standard;
    }
}
