package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Skeleton;

import java.util.List;

/** How the covering of a roof is tiled, from the house it is on. */
public record TilesOf(Attribute of, House house) implements Derivation {

    @Override
    public String name() {
        return "the tiles of a roof";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of)), new Theirs(0, 0, List.of(house.skeleton(), house.frame(), house.roof(),
                house.tile(), house.coursing(), house.clay())));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        return new Tiling(new Roofline((Skeleton) theirs.get(0), (Framed) theirs.get(1), (Gable) theirs.get(2)),
                (SmallTile) theirs.get(3), (Coursing) theirs.get(4), (Clay) theirs.get(5)).tiled();
    }
}
