package melons.innocent.earth.climates;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Perhaps;

import java.util.List;

/**
 * The climate of a location by the globe: that of the region it is in; none, where it is in no region.
 *
 * @param location where a location is read
 * @param globe    the globe
 */
public record ByGlobe(Attribute location, GlobeClimates globe) implements Derivation {

    @Override
    public String name() {
        return "the globe's region there";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(location)));
    }

    @Override
    public ValueObject computed(final Told told) {
        return globe.at(told.one(0, Location.class)).map(Perhaps::new).orElseGet(Perhaps::new);
    }
}
