package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Theirs;
import melons.innocent.core.attributes.Told;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Where;

import java.util.List;

/**
 * What a part of what closes a house in is made of, in its own frame: from which part and where on it, and from the
 * house it is attached to, its lines, what its frame and its walls are of, its roof and its openings. A roof's is
 * told its own tiles besides, for what holds them.
 */
public record EnclosureOf(Part part, Attribute of, Attribute where, List<Attribute> tiles, House house)
        implements Derivation {

    public EnclosureOf {
        tiles = List.copyOf(tiles);
    }

    @Override
    public String name() {
        return "what a house's " + part.kind() + " is made of";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(of, where)), new Theirs(0, 0, List.of(house.skeleton(), house.frame(),
                house.roof(), house.infill(), house.doorway(), house.windows())), new Own(tiles));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> theirs = told.all(1, ValueObject.class);
        final Skeleton skeleton = (Skeleton) theirs.get(0);
        final Framed framed = (Framed) theirs.get(1);
        final Infill infill = (Infill) theirs.get(3);
        final Roofline line = new Roofline(skeleton, framed, (Gable) theirs.get(2));
        final Infilling filling = new Infilling(new Opening(skeleton, framed, (Where) told.all(0, ValueObject.class)
                .get(1)), infill, (Doorway) theirs.get(4), (Windows) theirs.get(5));
        return switch (part) {
            case WALL -> filling.wall();
            case PANE -> filling.pane();
            case GABLE -> new Gabled(line, infill).fabric();
            case ROOF -> new Covering(line, told.one(2, Tiled.class)).fabric();
        };
    }
}
