package melons.innocent.beijing.drive;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.driving.roads.RoadDrive;

import java.io.IOException;

/**
 * The GLM test drive's car driven on Beijing's 2nd Ring, round and round, either way: under the streets at the old
 * gates and over others. It starts a little before Andingmen, or where the run says: {@link RoadDrive} has what it may,
 * {@code -Dbeijing.road=} and the rest. Map data (c) OpenStreetMap contributors, available under the Open Database
 * License (ODbL).
 */
public final class RingDrive {

    private static final String TITLE = "Beijing: the 2nd Ring"
            + "  (map data © OpenStreetMap contributors)";
    private static final double AT = 29_700;

    private RingDrive() {
    }

    public static void main(final String[] args) throws IOException {
        new RoadDrive(TITLE, "beijing", "2nd Ring 1", AT, BeijingDefaults.LAND).driven(new Kept().roads());
    }
}
