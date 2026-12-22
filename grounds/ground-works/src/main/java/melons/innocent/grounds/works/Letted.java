package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Existence;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Generic;

import java.util.List;
import java.util.Optional;

/**
 * What is let in the buildings sited on a land, as the map's set-up says: each row of shop houses told which of its
 * floors are left out for what is let over several of its storeys, before it is worked out; and every tenancy worked
 * out from the rows as they are then, to be set in the scene in its row. Nothing, where nothing is let.
 *
 * @param kinds    the kinds of building sited
 * @param lettings what is let where
 */
record Letted(List<Generic> kinds, Lettings lettings) {

    private Optional<ShopHouse> rows() {
        return kinds.stream().filter(ShopHouse.class::isInstance).map(ShopHouse.class::cast).findFirst();
    }

    /** Each building as it is asked, a row of shop houses told which of its floors are left out. */
    List<Sited.Asked> opened(final List<Sited.Asked> asked) {
        return rows().map(rows -> asked.stream().map(one -> new Sited.Asked(lettings.opened(one.building(), rows),
                one.said(), one.across(), one.along(), one.filled(), one.level(), one.facing())).toList()).orElse(asked);
    }

    /** Every tenancy let, worked out from the rows as they are asked; nothing, where nothing is. */
    Optional<Tenants> tenants(final List<Sited.Asked> asked) {
        if (lettings.all().isEmpty()) {
            return Optional.empty();
        }
        final ShopHouse rows = rows().orElseThrow(() -> new IllegalArgumentException("what is let is let in rows of"
                + " shop houses, and none are sited"));
        final List<Existence> hosts = opened(asked).stream().map(Sited.Asked::building).toList();
        return Optional.of(lettings.let(rows, hosts));
    }
}
