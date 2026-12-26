package melons.innocent.demos.basemap;

import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Rim;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.towers.core.Generic;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;

/**
 * What is built on the base map: a house of four storeys on the plateau's rim, on its groundwork; and a town beside
 * the dry river's channel where it comes into the basin, of three streets of shop houses let throughout, with lamps,
 * and twelve towers. To build more there, add to these lists; each thing asked is set on the land where it says.
 */
public record OnTheBaseMap(Rim rim, Town town) {

    public OnTheBaseMap(final Tower tower) {
        this(new Rim(new Rim().natural(), tower), new ShopHouse());
    }

    private OnTheBaseMap(final Rim rim, final ShopHouse rows) {
        this(rim, new Town(rim.natural(), rows, rim.tower()));
    }

    /** The kinds of building there are on it. */
    public List<Generic> kinds() {
        return List.of(rim.tower(), town.rows());
    }

    public List<Sited.Asked> composed() {
        final List<Sited.Asked> all = new ArrayList<>(List.of(rim.asked()));
        all.addAll(town.asked());
        return all;
    }

    /** What is let in the town's rows. */
    public Lettings lettings() {
        return town.lettings();
    }

    /** What stands on the land and is no building: the town's lamps. */
    public Furniture furniture() {
        return town.lamps();
    }
}
