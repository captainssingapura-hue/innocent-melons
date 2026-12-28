package melons.innocent.shophouses.walk;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.towers.walk.StoodAlone;

import java.util.List;

/** The row of shop houses, for the catalogue. */
public record ShopHousesCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new StoodAlone(new ShopHouse()).in(new Entry("shop house row", new Buildings.ShopHouse(),
                "Shops side by side along a street, with what is let over them, in one building.")));
    }
}
