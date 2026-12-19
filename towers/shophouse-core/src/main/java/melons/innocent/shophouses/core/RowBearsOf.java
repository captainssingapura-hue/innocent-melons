package melons.innocent.shophouses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Bearings;
import melons.innocent.towers.core.Skeleton;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a row of shop houses bears on what is under it: a strip under each shear wall from its front to its back,
 * and one under its back wall, wherever the row's back is. A row on shear walls bears along lines, where a tower
 * bears on spots.
 */
public record RowBearsOf(Attribute skeleton, Attribute fronts) implements Derivation {

    @Override
    public String name() {
        return "where a row of shop houses bears";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, fronts)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        // its back is at its most along, or at its least where it fronts the other way
        final double back = given.get(1) instanceof Fronts.TowardMore ? -frame.deep() : frame.deep() - Raised.WALL;
        final double wide = frame.wide();
        final double deep = frame.deep();
        final List<Bounds> feet = new ArrayList<>();
        for (final double line : frame.across()) {
            final double from = Math.clamp(line - Raised.WALL / 2, -wide, wide - Raised.WALL);
            feet.add(new Bounds(new Spot(from, 0, -deep), new Spot(from + Raised.WALL, 0, deep)));
        }
        feet.add(new Bounds(new Spot(-wide, 0, back), new Spot(wide, 0, back + Raised.WALL)));
        return new Bearings(feet);
    }
}
