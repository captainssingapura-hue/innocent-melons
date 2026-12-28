package melons.innocent.building.bench;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Design;

import java.util.List;

/**
 * The buildings that are put together of parts, for the catalogue: each the bench offers, built from the specification
 * it is offered with, and those that have a name and are built by nothing yet.
 */
public record BuildingsCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return List.of(
                built("house", new Buildings.House(), "One household's home, standing on its own or in a row."),
                built("farmhouse", new Buildings.Farmhouse(),
                        "A home in the country, its sheds and yard with it."),
                built("shop house", new Buildings.ShopHouse(),
                        "A shop on the street with a home over it or behind it."),
                built("wine house", new Buildings.WineHouse(),
                        "Drink and meals sold, its rooms over a hall, its front made to be seen."),
                built("tea house", new Buildings.TeaHouse(), "Tea and food sold at tables, open to the street."),
                built("warehouse", new Buildings.Warehouse(), "Goods kept, by a road or a quay."),
                new Entry("courtyard house", new Buildings.CourtyardHouse(),
                        "A household's halls and rooms round a courtyard, behind a gate."),
                new Entry("temple", new Buildings.Temple(), "A hall or halls for rites, on a platform, round a court."),
                new Entry("church", new Buildings.Church(),
                        "A hall for a congregation, its tower or spire with it."),
                new Entry("courthouse", new Buildings.Courthouse(), "Courtrooms and their offices."),
                built("slab block", new Buildings.SlabBlock(), "A long, narrow block of flats, its homes side by side"
                        + " along a common corridor on one face, storey on storey, the corridor reached by stairs and"
                        + " lifts at its cores: the corridor-access block of public housing."),
                built("point block", new Buildings.PointBlock(), "A compact block of flats, a few homes on each"
                        + " storey, three to five, set round a central core of stairs and lifts that reaches each"
                        + " directly, with no corridor; a tower standing apart from its neighbours."),
                new Entry("homes tower", new Buildings.HomesTower(), "Many homes stacked, reached by lifts."),
                new Entry("hotel tower", new Buildings.HotelTower(),
                        "A hotel's rooms stacked over its lobby and its halls."),
                new Entry("mixed tower", new Buildings.MixedTower(),
                        "A tower of more than one use, stacked: offices under homes or a hotel."),
                new Entry("Republic Plaza", new Buildings.RepublicPlaza(), "Republic Plaza, at Raffles Place in"
                        + " Singapore: offices in an octagon 66 storeys high."),
                built("stall", new Buildings.Stall(), "A seller's stand, light and put up for the day."),
                new Entry("pavilion", new Buildings.Pavilion(), "An open hall to stand or sit under."),
                built("festive gateway", new Buildings.FestiveGateway(),
                        "A decorated frame before a wine house's door, announcing it."),
                built("gate tower", new Buildings.GateTower(), "A gate through a wall, and the tower over it."));
    }

    /** One the bench offers, built when it is asked for. */
    private Entry built(final String name, final Design<?> design, final String said) {
        return new Entry(name, design, said).giving(Gives.PARTS, Structure.class, () -> {
            final Offered offered = new Catalogue().of(design).orElseThrow();
            return offered.built(offered.sample());
        });
    }
}
