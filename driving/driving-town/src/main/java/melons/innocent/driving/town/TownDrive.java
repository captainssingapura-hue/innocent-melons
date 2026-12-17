package melons.innocent.driving.town;

import melons.innocent.driving.roads.RoadDrive;
import melons.innocent.road.design.Layout;
import melons.innocent.road.tiles.Roads;

import java.io.IOException;

/**
 * The GLM test drive's car driven about a few made-up streets, through junctions of three ways, four, five and six
 * ({@link Town}). What a run may say of it, {@code -Dtown.road=} and the rest, {@link RoadDrive} has.
 */
public final class TownDrive {

    private static final double AT = 200;

    private TownDrive() {
    }

    public static void main(final String[] args) throws IOException {
        final Town town = new Town();
        new RoadDrive("A made-up town: junctions", "town", "Long Avenue 2", AT).driven(new Roads(new Layout(town
                .network(), town.standards())));
    }
}
