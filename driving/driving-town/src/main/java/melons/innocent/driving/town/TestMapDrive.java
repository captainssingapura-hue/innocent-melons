package melons.innocent.driving.town;

import melons.innocent.driving.roads.RoadDrive;
import melons.innocent.road.design.Layout;
import melons.innocent.road.tiles.Roads;

import java.io.IOException;

/**
 * The GLM test drive's car driven about the made-up map for roads of every kind ({@link TestMap}), its roads as high as
 * its spec says they are. What a run may say of it, {@code -Dtestmap.road=} and the rest, {@link RoadDrive} has.
 */
public final class TestMapDrive {

    /** How far along the first road the car starts, in metres. */
    private static final double AT = 200;

    private TestMapDrive() {
    }

    public static void main(final String[] args) throws IOException {
        final TestMap map = new TestMap();
        new RoadDrive("A made-up map for roads of every kind", "testmap", "Station Avenue 1", AT).driven(new Roads(
                new Layout(map.network(), map.standards())));
    }
}
