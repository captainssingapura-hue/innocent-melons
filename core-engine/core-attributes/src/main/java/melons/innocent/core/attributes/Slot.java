package melons.innocent.core.attributes;

import hue.captains.singapura.tao.ontology.ValueObject;

/**
 * What a plan says of one attribute.
 *
 * @param value  what its value is an instance of
 * @param source where that comes from, where it is not given
 */
public record Slot(Class<? extends ValueObject> value, Source source) {
}
