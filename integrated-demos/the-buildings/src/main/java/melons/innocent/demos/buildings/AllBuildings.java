package melons.innocent.demos.buildings;

import melons.innocent.building.bench.Catalogue;
import melons.innocent.building.bench.Offered;
import melons.innocent.building.container.ContainerHouse;
import melons.innocent.building.container.ContainerHouseSpec;
import melons.innocent.building.container.Finish;
import melons.innocent.building.container.Size;

import java.util.List;

/**
 * Every building there is, in one catalogue: all that the buildings' own has, a house of containers, those made before
 * there were specifications, and the towers of Marina Bay. A list more of buildings is a line more here, and whoever
 * offers buildings, a bench or a town, has it.
 */
public record AllBuildings() {

    public Catalogue offered() {
        return new Catalogue().with(List.of(new Offered(new ContainerHouse(), new ContainerHouseSpec<>(Size.FORTY,
                250, 500, Finish.CREAM, Finish.GUN_METAL, Finish.GUN_METAL)))).with(new OlderBuildings().offered())
                .with(new OfficeTowers().offered());
    }
}
