package melons.innocent.houses.walk;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.existence.Buildings;
import melons.innocent.houses.core.House;
import melons.innocent.towers.walk.StoodAlone;

import java.util.List;

/** The village house, for the catalogue. */
public record HousesCatalogued() {

    /** It alone. */
    public List<Entry> entries() {
        return List.of(new StoodAlone(new House()).in(new Entry("village house", new Buildings.House(),
                "A home in a village: a frame of timber, its walls between the posts, its roof of tiles.")));
    }
}
