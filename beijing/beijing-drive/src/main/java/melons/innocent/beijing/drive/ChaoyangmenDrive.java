package melons.innocent.beijing.drive;

import melons.innocent.beijing.roads.BeijingDefaults;
import melons.innocent.driving.roads.RoadDrive;

import java.io.IOException;

/**
 * Chaoyangmen's roundabout over the 2nd Ring, with only what is round it, driven: from the city, on the avenue.
 *
 * <pre>mvn -pl beijing-drive exec:java -Dexec.mainClass=melons.innocent.beijing.drive.ChaoyangmenDrive</pre>
 */
public final class ChaoyangmenDrive {

    private ChaoyangmenDrive() {
    }

    public static void main(final String[] args) throws IOException {
        new RoadDrive("Beijing: Chaoyangmen  (map data © OpenStreetMap contributors)", "beijing", "朝阳门内大街 2", 250,
                BeijingDefaults.LAND).driven(new Kept().chaoyangmen());
    }
}
