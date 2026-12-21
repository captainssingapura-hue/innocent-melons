package melons.innocent.maps.testroads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.RoadMap;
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
