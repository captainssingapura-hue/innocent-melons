package melons.innocent.building.scenes;

import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.existence.Earthworks;
import com.example.fxsuite.taxonomy.Concrete;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.testkit.Site;

import java.util.Optional;

/**
 * What ground suits a building: said of its kind, and of the few designs that want another than the rest of their kind,
 * the nearer having it. So a design more needs nothing said here.
 *
 * @param thing the design it is
 */
public record Suiting(Concrete thing) {

    /** The site it is stood in unless another is chosen. */
    public Site site() {
        return thing.lineage().stream().map(this::said).flatMap(Optional::stream).findFirst().orElse(Site.CITY);
    }

    private Optional<Site> said(final Node node) {
        return Optional.ofNullable(switch (node) {
            case Buildings.Temple temple -> Site.COURT;
            case Buildings.Church church -> Site.PARK;
            case Buildings.Courthouse courthouse -> Site.CITY;
            case Buildings.LowBuilding low -> Site.VILLAGE;
            case Buildings.TallBuilding tall -> Site.CITY;
            case Buildings.Pavilion pavilion -> Site.PARK;
            case Buildings.Shelter shelter -> Site.VILLAGE;
            case Buildings.GateTower tower -> Site.EARTH;
            case Buildings.Gateway gateway -> Site.VILLAGE;
            case Earthworks.Quay quay -> Site.EARTH;
            default -> null;
        });
    }
}
