package melons.innocent.demos.leaves;

import melons.innocent.core.attributes.Attribute;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.Leaf;
import melons.innocent.grounds.leaves.NaturalLand;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Which leaves of a land say something, and not only what is usual: nothing at all is said of the others. */
record Known(LandLeaves leaves) {

    Set<String> names() {
        final Set<String> names = new LinkedHashSet<>();
        new NaturalLand().leaves().stream().map(Leaf::attribute).filter(leaves.given()::containsKey).map(
                Attribute::name).forEach(names::add);
        return names;
    }

    /** What was known {@code before} and is not any more. */
    List<String> lostSince(final Known before) {
        final Set<String> now = names();
        return before.names().stream().filter(name -> !now.contains(name)).toList();
    }
}
