package melons.innocent.ropeways.station;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;

import java.util.List;

/**
 * One thing a station is derived to have, from its sizes alone: its lines, where it bears, the room it wants dug, or
 * its faces.
 *
 * @param hall  the station's sizes
 * @param which which of them
 * @param with  what else of the station is had with it, so that whoever asks for this has those worked out too
 */
public record HallPartOf(Attribute hall, Which which, List<Attribute> with) implements Derivation {

    public HallPartOf {
        with = List.copyOf(with);
    }

    /** From its sizes alone. */
    public HallPartOf(final Attribute hall, final Which which) {
        this(hall, which, List.of());
    }

    /** What is derived. */
    public enum Which { SKELETON, BEARS, HOLLOW, FACES, SOLID, BOXES }

    @Override
    public String name() {
        return "a lift station's " + which.name().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public List<Stage> stages() {
        final List<Attribute> own = new java.util.ArrayList<>(List.of(hall));
        own.addAll(with);
        return List.of(new Own(own));
    }

    @Override
    public ValueObject computed(final Told told) {
        final HallMade made = new HallMade((Hall) told.all(0, ValueObject.class).getFirst());
        return switch (which) {
            case SKELETON -> made.skeleton();
            case BEARS -> made.bears();
            case HOLLOW -> made.hollow();
            case FACES -> made.faces();
            case SOLID -> made.solid();
            case BOXES -> made.solid().round();
        };
    }
}
