package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * One thing a ropeway's line is derived to have.
 *
 * @param which which of them
 * @param lift  the line's lift
 * @param more  what else of the line it goes by, in the order that thing takes it in
 */
public record LinePartOf(Which which, Attribute lift, List<Attribute> more) implements Derivation {

    public LinePartOf {
        more = List.copyOf(more);
    }

    /** What is derived: what else than the lift each goes by, is said in {@link Lines#slots}. */
    public enum Which { HELD, LOOP, TIMETABLE, ROPE, DRIVING_WHEEL, RETURN_WHEEL }

    @Override
    public String name() {
        return "a line's " + which.name().toLowerCase(Locale.ROOT).replace('_', ' ');
    }

    @Override
    public List<Stage> stages() {
        final List<Attribute> own = new ArrayList<>(List.of(lift));
        own.addAll(more);
        return List.of(new Own(own));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> all = told.all(0, ValueObject.class);
        final Lift of = (Lift) all.getFirst();
        return switch (which) {
            case HELD -> new Line(of, (Ends) all.get(1), (Hillside) all.get(2)).held();
            case LOOP -> new Looped(of.gauge(), (Ends) all.get(1), (Held) all.get(2)).loop();
            case TIMETABLE -> new Timetable(of, (Loop) all.get(1));
            case ROPE -> new Drawn(of.gauge()).rope((Ends) all.get(1), (Loop) all.get(2));
            case DRIVING_WHEEL -> new Drawn(of.gauge()).wheel(true);
            case RETURN_WHEEL -> new Drawn(of.gauge()).wheel(false);
        };
    }
}
