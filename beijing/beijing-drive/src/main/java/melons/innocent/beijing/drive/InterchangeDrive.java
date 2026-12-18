package melons.innocent.beijing.drive;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.driving.roads.RoadDrive;

import java.io.IOException;
import java.util.Map;

/**
 * One of the 2nd Ring's interchanges, with only what is round it, driven: {@code -Dbeijing.interchange=} which, as it
 * is kept (Chaoyangmen's, unless said), from a street that comes to it.
 *
 * <pre>mvn -pl beijing-drive exec:java -Dexec.mainClass=melons.innocent.beijing.drive.InterchangeDrive
 *     -Dbeijing.interchange=dongsishitiao</pre>
 */
public final class InterchangeDrive {

    /** A road to start on, and how far along it, in metres. */
    private record Start(String road, double at) {
    }

    private static final Map<String, Start> STARTS = Map.of("chaoyangmen", new Start("朝阳门内大街 2", 250),
            "dongsishitiao", new Start("东四十条 1", 150), "dongzhimen", new Start("东直门内大街 1", 150));

    private InterchangeDrive() {
    }

    public static void main(final String[] args) throws IOException {
        final String key = System.getProperty("beijing.interchange", "chaoyangmen");
        final Start start = STARTS.get(key);
        if (start == null) {
            throw new IllegalArgumentException("beijing.interchange is one of " + STARTS.keySet().stream().sorted()
                    .toList());
        }
        new RoadDrive("Beijing: " + key + "  (map data © OpenStreetMap contributors)", "beijing", start.road(),
                start.at(), BeijingDefaults.LAND).driven(new Kept().interchange(key));
    }
}
