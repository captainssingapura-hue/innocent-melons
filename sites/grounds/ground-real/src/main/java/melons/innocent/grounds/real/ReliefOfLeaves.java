package melons.innocent.grounds.real;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.Leaf;
import melons.innocent.grounds.leaves.NaturalLand;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The relief of a real land, {@code fine} halvings finer than its points, out of all its leaves but those that make no
 * shape: what its peaks are called and what its climate is.
 */
record ReliefOfLeaves(int fine) implements Derivation {

    private List<Attribute> read() {
        final NaturalLand land = new NaturalLand();
        final List<Attribute> shapeless = List.of(land.peaks(), land.climate());
        return land.leaves().stream().map(Leaf::attribute).filter(leaf -> !shapeless.contains(leaf)).toList();
    }

    @Override
    public String name() {
        return "relief of the land's leaves";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(read()));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> values = told.all(0, ValueObject.class);
        final Map<Attribute, ValueObject> given = new HashMap<>();
        for (int at = 0; at < values.size(); at++) {
            given.put(read().get(at), values.get(at));
        }
        return new RealLand(new LandLeaves(given), fine).relief();
    }
}
