package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;

import java.util.List;
import java.util.Locale;

/**
 * A tower's own shape, one way or another, from its size alone: as it is met, its shaft, and as it is drawn, its parts.
 *
 * @param which which way
 * @param size  the tower's size
 */
public record TowerShapeOf(Which which, Attribute size) implements Derivation {

    /** What is derived. */
    public enum Which { BOXES, SOLID, DRAWN }

    @Override
    public String name() {
        return "a tower's shape as " + which.name().toLowerCase(Locale.ROOT);
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(size)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Size of = told.one(0, Size.class);
        return switch (which) {
            case BOXES -> new Boxes(List.of(of.shaft()));
            case SOLID -> new Blocks(List.of(of.shaft()));
            case DRAWN -> new Drawn(of.gauge()).tower(of.high());
        };
    }
}
