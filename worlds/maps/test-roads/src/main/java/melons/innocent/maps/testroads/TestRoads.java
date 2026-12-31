package melons.innocent.maps.testroads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.listed.ListedGroundworks;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.SectionId;
import melons.innocent.road.sections.Tours;
import melons.innocent.road.sections.dressing.CommonDressing;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.listed.Classes;
import melons.innocent.road.sections.listed.ListedRoads;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.common.CommonRoad;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * The made-up map's roads as they are made on level land, and the groundworks that are specified for them there: a list
 * of the roads' sections, and one of what is under each, both written down beside this and read from there. The town's
 * roads as they are specified for any land know nothing of this one; it is from those that {@link Finding} writes them.
 */
public record TestRoads() implements StatelessFunctionalObject {

    /** Where they are written down, beside this: the sections, what those point at, and what is under them. */
    static final String SECTIONS = "sections.tsv";
    static final String PAGE = "roads.tsv";
    static final String WORKS = "groundworks.tsv";

    /** What the classes of road are called there. */
    Classes classes() {
        return new Classes(Map.of("expressway 100", new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_100),
                "expressway 80", new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80), "slip 60", slip(
                        CommonRoad.Slip.Speed.KMH_60), "slip 40", slip(CommonRoad.Slip.Speed.KMH_40), "slip 30", slip(
                                CommonRoad.Slip.Speed.KMH_30), "arterial street 50", street(CommonRoad.Role.ARTERIAL,
                                        CommonRoad.Street.Speed.KMH_50), "collector street 40", street(
                                                CommonRoad.Role.COLLECTOR, CommonRoad.Street.Speed.KMH_40),
                "collector street 30", street(CommonRoad.Role.COLLECTOR, CommonRoad.Street.Speed.KMH_30),
                "access street 30", street(CommonRoad.Role.ACCESS, CommonRoad.Street.Speed.KMH_30)));
    }

    private Requirement slip(final CommonRoad.Slip.Speed at) {
        return new CommonRoad.Slip(at);
    }

    private Requirement street(final CommonRoad.Role role, final CommonRoad.Street.Speed at) {
        return new CommonRoad.Street(role, at);
    }

    /** The roads, as they are written. */
    public RoadMap map() {
        return new ListedRoads(written(PAGE), written(SECTIONS)).map(classes());
    }

    /**
     * A tour of them, ending where it began: the town's streets and junctions of three ways to six, a loop of a
     * street, the roundabout, the bridge, the circus and its underpass; a slip past a square, a loop of the
     * cloverleaf; and out by the expressways over the stacks.
     */
    public MapWorks.Course tour(final MapWorks map) {
        return new Tours(map).through(Stream.of(new SectionId("Long Avenue 1", 1), new SectionId("East Street 1", 1),
                new SectionId("North Street 1", 1), new SectionId("Middle Street 1", 1), new SectionId(
                        "Rose Circle, from Terminus Road to Rose Road", 1), new SectionId("Rose Bridge 1", 1),
                new SectionId("Mill Circus 1", 1),
                    new SectionId("Mill Square, slip from High Street 1 to Mill Street 2",
                        1), new SectionId("Station Interchange, loop from Station Avenue eastbound to Ring Road"
                                + " northbound", 2), new SectionId("West Stack, 2nd Ring 2 to Diagonal 1", 3),
                new SectionId("Long Avenue 1", 1)).map(SectionId::name).toList());
    }

    /** What a road has besides its pavement: nobody says, so what is usual for any. */
    public Dressing usual() {
        return new CommonDressing().dressing();
    }

    /** The groundworks, as they are written. */
    public List<Supporting> works() {
        return under(map());
    }

    private List<Supporting> under(final RoadMap map) {
        return new ListedGroundworks(written(WORKS)).under(map);
    }

    private String written(final String name) {
        try (InputStream in = Optional.ofNullable(TestRoads.class.getResourceAsStream(name)).orElseThrow(() ->
                new IllegalStateException("nothing is written down: " + name))) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + name, failed);
        }
    }

    /** The roads on those. */
    public LaidMap laid() {
        final RoadMap map = map();
        return new LaidMap(map, under(map), usual(), new LevelLand().datum());
    }
}
