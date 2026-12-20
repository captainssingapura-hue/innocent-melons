package melons.innocent.demos.basemap;

import melons.innocent.shophouses.core.Arcade;
import melons.innocent.shophouses.core.Finish;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.towers.core.Storeys;

import java.util.List;

/**
 * One row of shop houses as a street of the town plans it: which side of the street it is on, what it is called, how
 * many bays, its storeys, arcade and finish, whether its flats have balconies, and its shops' signage from the
 * street's left.
 */
record Terrace(String side, String called, int bays, Storeys storeys, Arcade arcade, Finish finish,
               boolean balconies, List<Signage> shops) {

    Terrace {
        shops = List.copyOf(shops);
    }

    /** Whether it is on the street's south side, fronting the other way from the north side's. */
    boolean south() {
        return side.equals("south");
    }
}
