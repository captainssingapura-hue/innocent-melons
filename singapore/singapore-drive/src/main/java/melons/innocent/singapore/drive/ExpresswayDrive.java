package melons.innocent.singapore.drive;

import melons.innocent.driving.roads.RoadDrive;

import java.io.IOException;

/**
 * The GLM test drive's car driven on Singapore's expressways: every carriageway of them, with the slip roads from one
 * to another, so that the island may be gone round and round; and every slip road of the Central Expressway. It starts
 * on the Central Expressway, on its way to cross over the Pan-Island, or where the run says: {@link RoadDrive} has
 * what it may, {@code -Dsingapore.road=} and the rest. Map data (c) OpenStreetMap contributors, available under the
 * Open Database License (ODbL).
 */
public final class ExpresswayDrive {

    private static final String TITLE = "Singapore: the expressways"
            + "  (map data © OpenStreetMap contributors)";
    private static final double AT = 6_500;

    private ExpresswayDrive() {
    }

    public static void main(final String[] args) throws IOException {
        new RoadDrive(TITLE, "singapore", "CTE 1", AT).driven(new Kept().roads());
    }
}
