package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The units of any building whose kind says none of its own, from its skeleton alone: each storey between two of its
 * levels, divided by the lines across it, each room within the columns on its lines and under the floor over it,
 * through the building's whole depth. A kind that knows its rooms better says its own.
 */
public record UnitsOf(Attribute skeleton) implements Derivation {

    @Override
    public String name() {
        return "the units of a building, from its skeleton";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Skeleton frame = (Skeleton) told.all(0, ValueObject.class).getFirst();
        final List<Units.Unit> all = new ArrayList<>();
        final double half = Skeleton.COLUMN / 2;
        for (int storey = 0; storey < frame.storeys(); storey++) {
            // as everything is made, the street is at the most along, so its left is the most across
            for (int division = 0; division + 1 < frame.across().size(); division++) {
                final double from = frame.across().get(frame.across().size() - 2 - division) + half;
                final double to = frame.across().get(frame.across().size() - 1 - division) - half;
                all.add(new Units.Unit(division, storey, new Bounds(new Spot(from, frame.levels().get(storey),
                        -frame.deep()), new Spot(to, frame.levels().get(storey + 1) - Skeleton.SLAB, frame.deep()))));
            }
        }
        return new Units(all);
    }
}
