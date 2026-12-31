package melons.innocent.maps.testroads;

import melons.innocent.grounds.roads.finding.ByGroundwork;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.roads.listed.ListedGroundworks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.listed.ListedRoads;
import melons.innocent.road.sections.town.TownMap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Finds the groundworks for the made-up map's roads on level land, cuts the roads by them, so that there is one under
 * each section, and writes both down in the directory told.
 */
public record Finding() {

    /** The roads as they are specified for any land, cut by what is found under them on this one. */
    ByGroundwork.Cut cut() {
        final LevelLand land = new LevelLand();
        final RoadMap town = new TownMap().map();
        return new ByGroundwork(town, new RoadGroundworks(town, new TestRoads().usual(), land.relief(), land.datum())
                .found()).cut();
    }

    /** All that is written of {@code cut}, by where. */
    Map<String, String> texts(final ByGroundwork.Cut cut) {
        final ListedRoads roads = new ListedRoads(cut.map(), new TestRoads().classes());
        final Map<String, String> texts = new LinkedHashMap<>();
        texts.put(TestRoads.PAGE, roads.page());
        texts.put(TestRoads.SECTIONS, roads.sections());
        texts.put(TestRoads.WORKS, new ListedGroundworks(cut.works()).text());
        return texts;
    }

    public static void main(final String[] args) throws IOException {
        final Finding finding = new Finding();
        for (final Map.Entry<String, String> one : finding.texts(finding.cut()).entrySet()) {
            Files.writeString(Path.of(args[0], one.getKey()), one.getValue());
        }
    }
}
