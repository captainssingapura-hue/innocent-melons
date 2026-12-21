package melons.innocent.maps.testroads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Tours;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.town.TownMap;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * The made-up map's roads, and the groundworks that are specified for them on level land. The roads are as they are
 * specified for any land, and know nothing of this one.
 */
public record TestRoads() implements StatelessFunctionalObject {

    /** Where the groundworks are written down, beside this. */
    static final String WORKS = "groundworks.txt";

    public RoadMap map() {
        return new TownMap().map();
    }

    /**
     * A tour of them, ending where it began: the town's streets and junctions of three ways to six, a loop of a
     * street, the roundabout, the bridge, the circus and its underpass; a slip past a square, a loop of the
     * cloverleaf; and out by the expressways over the stacks.
     */
    public MapWorks.Course tour(final MapWorks map) {
        return new Tours(map).through(List.of("Long Avenue 1, 42.5 m along", "East Street 1, 27.2 m along",
                "North Street 1, 27.2 m along", "Middle Street 1, 27.2 m along",
                "Rose Circle, from Terminus Road to Rose Road", "Rose Bridge 1, 27.2 m along",
                "Mill Circus 1, 0.0 m along", "Mill Square, slip from High Street 1 to Mill Street 2, round its curve",
                "Station Interchange, loop from Station Avenue eastbound to Ring Road northbound, round its curve",
                "West Stack, 2nd Ring 2 to Diagonal 1, 496.293 m along", "Long Avenue 1, 42.5 m along"));
    }

    /** What a road has besides its pavement: nobody says, so what is usual for any. */
    public Dressing usual() {
        return new CommonDressing().dressing();
    }

    /** The groundworks, as they are written. */
    public List<Supporting> works() {
        try (InputStream in = Optional.ofNullable(TestRoads.class.getResourceAsStream(WORKS)).orElseThrow(() ->
                new IllegalStateException("nothing is written down: " + WORKS))) {
            return new SupportingText().all(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + WORKS, failed);
        }
    }

    /** The roads on those. */
    public LaidMap laid() {
        return new LaidMap(map(), works(), usual(), new LevelLand().datum());
    }
}
