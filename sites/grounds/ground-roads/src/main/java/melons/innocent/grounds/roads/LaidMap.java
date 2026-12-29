package melons.innocent.grounds.roads;

import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Matching;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Requirement;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * A map of roads with the groundworks that are specified for it. The network leads: what there is to be laid is its
 * sections, every one of them, and one with nothing under any of it is a fault.
 *
 * @param map      the roads
 * @param works    the groundworks
 * @param usual    what a section has besides its pavement where nobody says
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 * @param surfaced what a road of a class is surfaced with; one of a class that is not among them, with asphalt
 */
public record LaidMap(RoadMap map, List<Supporting> works, Dressing usual, double datum,
                      Map<Requirement, Surfacing> surfaced) {

    private static final double METRE = 100;

    public LaidMap {
        works = List.copyOf(works);
        surfaced = Map.copyOf(surfaced);
    }

    /** One all of asphalt. */
    public LaidMap(final RoadMap map, final List<Supporting> works, final Dressing usual, final double datum) {
        this(map, works, usual, datum, Map.of());
    }

    private Map<String, Owned> sections() {
        final Map<String, Owned> sections = new LinkedHashMap<>();
        map.sections().forEach(one -> sections.put(one.section().name(), one));
        return sections;
    }

    /** Each groundwork with what it supports on it. */
    public List<Laying> laid() {
        final Map<String, Owned> sections = sections();
        return works.stream().map(work -> laid(work, sections)).toList();
    }

    private Laying laid(final Supporting work, final Map<String, Owned> sections) {
        if (work instanceof Formation formation) {
            return new LaidJunction(formation, (JunctionSection) section(formation.of(), sections).section(), datum);
        }
        return road(work, sections);
    }

    /** One that is written down or is yet to be, with the road on it. */
    public LaidRoad road(final Supporting work) {
        return road(work, sections());
    }

    private LaidRoad road(final Supporting work, final Map<String, Owned> sections) {
        return new LaidRoad(work, work.supports().stream().map(Part::of).map(name -> section(name, sections)).map(one ->
                new LaidRoad.Of(one.section(), map.dressed(one).or(usual), surfaced.getOrDefault(map.asked(one),
                        new Surfacing()))).toList(), datum);
    }

    private Owned section(final String name, final Map<String, Owned> sections) {
        return Optional.ofNullable(sections.get(name)).orElseThrow(() -> new IllegalStateException(
                "there is no section called " + name));
    }

    /** How the groundworks match the roads, each gone along as a route. */
    public Matching matching() {
        final Map<String, Double> built = new LinkedHashMap<>();
        map.sections().forEach(one -> built.put(one.section().name(), length(one.section())));
        return new Matching(built, works);
    }

    private double length(final Section section) {
        return section.works() instanceof Lengthwise along ? along.length() / METRE : Formation.WHOLE;
    }

    /** What is wrong, in words: something supported twice, or that there is not; and whatever nothing supports. */
    public List<String> problems() {
        final Matching matching = matching();
        final List<String> problems = new ArrayList<>(matching.problems());
        matching.missing().forEach(part -> problems.add("nothing is under " + part.name()));
        return problems;
    }
}
