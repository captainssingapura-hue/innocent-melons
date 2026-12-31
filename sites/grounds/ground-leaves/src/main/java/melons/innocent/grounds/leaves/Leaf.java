package melons.innocent.grounds.leaves;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Slot;

/**
 * One thing that has to be known of a place, and that nothing here works out.
 *
 * @param attribute what it is called
 * @param slot      what its value is an instance of; and what it is where nothing is said, unless it has to be
 * @param unit      what its figures are in
 * @param reach     how far from what is said of it anything can come of it, in metres
 */
public record Leaf(Attribute attribute, Slot slot, String unit, double reach) {
}
