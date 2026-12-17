package melons.innocent.beijing.drive;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.driving.roads.RoadDrive;

import java.io.IOException;
import java.util.Map;

/**
 * The GLM test drive's car driven on Beijing's 2nd Ring and Chang'an Avenue, and from the one onto the other at
 * Fuxingmen and Jianguomen. It starts on the ring, going north to Jianguomen; or as {@code -Dbeijing.going=} says:
 * {@code ring} so, {@code back} the other way round the ring, to Fuxingmen, {@code east} or {@code west} on the avenue;
 * or where else the run says: {@link RoadDrive} has what it may. Map data (c) OpenStreetMap contributors, available
 * under the Open Database License (ODbL).
 */
public final class CityDrive {

    private static final String TITLE = "Beijing: the 2nd Ring and Chang'an Avenue"
            + "  (map data © OpenStreetMap contributors)";

    /** A road to start on, and how far along it, in metres. */
    private record Start(String road, double at) {
    }

    /** Streets' names do not come through every console, and so there are plain ways to say where. */
    private static final Map<String, Start> STARTS = Map.of("ring", new Start("2nd Ring 1", 22_700), "back",
            new Start("2nd Ring 2", 28_900), "east", new Start("复兴门内大街 1-1", 150), "west",
            new Start("建国门内大街 2-1", 150));

    private CityDrive() {
    }

    public static void main(final String[] args) throws IOException {
        final Start start = STARTS.get(System.getProperty("beijing.going", "ring"));
        if (start == null) {
            throw new IllegalArgumentException("beijing.going is one of " + STARTS.keySet().stream().sorted().toList());
        }
        new RoadDrive(TITLE, "beijing", start.road(), start.at(), BeijingDefaults.LAND).driven(new Kept().city());
    }
}
