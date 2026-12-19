package melons.innocent.grounds.works;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.core.scene.Boxes;

import java.util.List;

/**
 * One aspect of a groundwork, from its block and piers and what it is filled with. Its box model is its block,
 * always: there it is a brick under the building. Its shape and its faces are what it is filled with: the block
 * itself, or the piers alone with room between them.
 */
public record WorkAspectOf(Attribute anchors, Attribute filled, Which which) implements Derivation {

    /** How far within the building's own sides a solid block's faces are drawn, so the two do not lie in one plane. */
    private static final double WITHIN = 1;

    /** Which aspect. */
    public enum Which { BOXES, SOLID, FACES }

    @Override
    public String name() {
        return "an aspect of a groundwork: " + which.name().toLowerCase();
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(anchors, filled)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> own = told.all(0, ValueObject.class);
        final Anchors worked = (Anchors) own.get(0);
        final List<Bounds> shape = own.get(1) instanceof Filled.Solid ? List.of(worked.block()) : worked.piers();
        return switch (which) {
            case BOXES -> new Boxes(List.of(worked.block()));
            case SOLID -> new Blocks(shape);
            case FACES -> new Faces(shape.stream().map(box -> new Panel(within(box), new Cover(
                    new Materials.Concrete()))).toList());
        };
    }

    private Bounds within(final Bounds box) {
        return new Bounds(box.least().plus(new Spot(WITHIN, 0, WITHIN)), box.most().plus(new Spot(-WITHIN, -WITHIN,
                -WITHIN)));
    }
}
