package melons.innocent.houses.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Units;

import java.util.List;
import java.util.stream.IntStream;

/**
 * The rooms of a house, one to each storey, there being no wall within it: within its posts, from the floor to the
 * underside of the floor over it, or to the tops of the tie beams under the roof, which is open over them.
 */
public record HouseRoomsOf(Attribute skeleton, Attribute frame) implements Derivation {

    @Override
    public String name() {
        return "the rooms of a house";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, frame)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton lines = (Skeleton) given.get(0);
        final double post = ((Framed) given.get(1)).post();
        return new Units(IntStream.range(0, lines.storeys()).mapToObj(storey -> new Units.Unit(0, storey, new Bounds(
                new Spot(post - lines.wide(), lines.levels().get(storey), post - lines.deep()), new Spot(
                        lines.wide() - post, lines.levels().get(storey + 1) - (storey + 1 < lines.storeys()
                                ? Carpentry.FLOOR : 0), lines.deep() - post)))).toList());
    }
}
