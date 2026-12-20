package melons.innocent.demos.everest;

import melons.innocent.grounds.real.Camp;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.brands.Overrides;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * What is built on Mount Everest: a tower of glass at the base camp, and a commercial street of shop houses north of
 * it. To build more there, add to this list; each thing asked is set on the land where it says, the land cut for it,
 * and is of one of the kinds said here.
 */
public record OnEverest(Camp camp, CampStreet street) {

    public OnEverest(final RealLand real, final Tower tower) {
        this(real, tower, new Overrides());
    }

    /** The same, its street's signs as {@code overrides} say where they say otherwise. */
    public OnEverest(final RealLand real, final Tower tower, final Overrides overrides) {
        this(new Camp(real, tower), overrides);
    }

    private OnEverest(final Camp camp, final Overrides overrides) {
        this(camp, new CampStreet(camp.real().relief(), camp.across(), camp.along(), overrides));
    }

    /** The kinds of building there are on it. */
    public List<Generic> kinds() {
        return List.of(camp.tower(), street.kind());
    }

    /** What is let in what is built, as the map's set-up says: the street's shops, restaurants and flats. */
    /** What stands on the land and is no building: the street's lamps. */
    public Furniture furniture() {
        return street.lamps();
    }

    public Lettings lettings() {
        return street.lettings();
    }

    public List<Sited.Asked> composed() {
        final List<Sited.Asked> all = new ArrayList<>(List.of(camp.asked()));
        all.addAll(street.asked());
        return all;
    }
}
