package melons.innocent.building.scenes;

import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.testkit.Site;

import java.util.Optional;

/**
 * What ground suits a building, by what kind of building it is: said of the kind itself or of any branch it is under,
 * and the nearest that says one has it. So a kind of building more needs nothing said here.
 *
 * @param thing what kind it is
 */
public record Suiting(Leaf<?> thing) {

    /** The site it is stood in unless another is chosen. */
    public Site site() {
        return thing.lineage().stream().map(this::said).flatMap(Optional::stream).findFirst().orElse(Site.CITY);
    }

    private Optional<Site> said(final Node node) {
        return Optional.ofNullable(switch (node) {
            case Buildings.House house -> Site.VILLAGE;
            case Buildings.Farmhouse farmhouse -> Site.VILLAGE;
            case Buildings.CourtyardHouse house -> Site.VILLAGE;
            case Buildings.OfficeTower tower -> Site.CITY;
            case Buildings.HotelTower tower -> Site.CITY;
            case Buildings.MixedTower tower -> Site.CITY;
            case Buildings.IconicTower tower -> Site.CITY;
            case Buildings.Commerce commerce -> Site.VILLAGE;
            case Buildings.Temple temple -> Site.COURT;
            case Buildings.Church church -> Site.PARK;
            case Buildings.Pavilion pavilion -> Site.PARK;
            case Buildings.Fortification fortification -> Site.EARTH;
            case Buildings.Infrastructure infrastructure -> Site.EARTH;
            default -> null;
        });
    }
}
