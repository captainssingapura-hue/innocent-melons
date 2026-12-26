package melons.innocent.demos.everest;

import melons.innocent.grounds.real.Camp;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.brands.Overrides;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.tenancies.core.Rough;
import melons.innocent.tenancies.lettings.Letting;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * What is built on Mount Everest: a tower of glass at the base camp, a tourist centre under a hotel, and a commercial
 * street of shop houses north of it. To build more there, add to this list; each thing asked is set on the land where
 * it says, the land cut for it, and is of one of the kinds said here.
 */
public record OnEverest(Camp camp, CampStreet street) {

    /** How many divisions each storey of the camp's tower has: one to each of its five bays. */
    private static final int DIVISIONS = 5;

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

    /** What stands on the land and is no building: the street's lamps. */
    public Furniture furniture() {
        return street.lamps();
    }

    /**
     * What is let in what is built, as the map's set-up says: the street's shops, restaurants and flats; and the base
     * camp's tower divided roughly, each use across every division of its storeys, a tourist centre on its two lowest
     * and a hotel on the six over them, the tower kept as it is in both and each named on a board before it.
     */
    public Lettings lettings() {
        final List<Letting> all = new ArrayList<>(street.lettings().all());
        final String tower = camp.asked().building().id().address();
        all.add(new Letting(tower, 0, DIVISIONS, 0, 2, "the base camp's tourist centre", new Rough("a tourist centre",
                new Signs.Board("ASK-A-YAK VISITOR CENTRE", 0.92, 0.70, 0.18))));
        all.add(new Letting(tower, 0, DIVISIONS, 2, 6, "the base camp's hotel", new Rough("a hotel", new Signs.Board(
                "CREVASSE & BREAKFAST", 0.10, 0.22, 0.45))));
        return new Lettings(all, street.lettings().kind());
    }

    public List<Sited.Asked> composed() {
        final List<Sited.Asked> all = new ArrayList<>(List.of(camp.asked()));
        all.addAll(street.asked());
        return all;
    }
}
