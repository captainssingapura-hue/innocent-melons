package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Existence;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Generic;

import java.util.List;
import java.util.Optional;

/**
 * What is let in the buildings sited on a land, as the map's set-up says: each building, of whatever kind, told which
 * of its units a tenant fits out, and, where its kind has floors to leave out for what is let over several storeys,
 * which, before it is worked out; and every tenancy worked out from the buildings as they are then, to be set in the
 * scene in its building. Nothing, where nothing is let.
 *
 * @param kinds    the kinds of building sited
 * @param lettings what is let where
 */
record Letted(List<Generic> kinds, Lettings lettings) {

    /** Each building as it is asked, told what is let in it. */
    List<Sited.Asked> opened(final List<Sited.Asked> asked) {
        if (lettings.all().isEmpty()) {
            return asked;
        }
        return asked.stream().map(one -> new Sited.Asked(lettings.opened(one.building(), kinds), one.said(),
                one.across(), one.along(), one.filled(), one.level(), one.facing())).toList();
    }

    /** Every tenancy let, worked out from the buildings as they are asked; nothing, where nothing is. */
    Optional<Tenants> tenants(final List<Sited.Asked> asked) {
        if (lettings.all().isEmpty()) {
            return Optional.empty();
        }
        final List<Existence> hosts = opened(asked).stream().map(Sited.Asked::building).toList();
        return Optional.of(lettings.let(kinds, hosts));
    }
}
