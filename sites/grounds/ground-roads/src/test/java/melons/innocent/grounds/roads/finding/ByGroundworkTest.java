package melons.innocent.grounds.roads.finding;

import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.listed.ListedGroundworks;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Lengthwise;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The town's roads cut by what is under them: here one earthwork under all that goes along alike. */
class ByGroundworkTest {

    private static final Sides.Side SIDE = new Sides.Side(1, 2);

    private final RoadMap town = new TownMap().map();
    private final List<Supporting> works = Stream.concat(new Chains(new MapWorks(town)).all().stream().map(
            this::under), town.sections().stream().map(one -> one.section()).filter(JunctionSection.class::isInstance)
                    .map(one -> new Formation("under " + one.name(), one.name(), SIDE, SIDE, 1))).toList();
    private final ByGroundwork.Cut cut = new ByGroundwork(town, works).cut();

    private Supporting under(final Chain chain) {
        final Chain.Gone gone = chain.gone();
        final List<Part> parts = gone.parts(0, gone.length());
        final Sides sides = new Sides(List.of(new Sides.At(0, SIDE, SIDE)));
        return new Earthwork("under " + parts.getFirst().of(), parts, Optional.empty(), sides, sides, 1);
    }

    @Test
    void thereIsOneUnderEachSectionAndNothingElse() {
        assertEquals(works.size(), cut.map().sections().size());
        assertTrue(works.size() < town.sections().size() / 3, works.size() + " of " + town.sections().size());
        for (int k = 0; k < works.size(); k++) {
            final List<Part> supports = cut.works().get(k).supports();
            assertEquals(List.of(cut.map().sections().get(k).section().name()), supports.stream().map(Part::of)
                    .toList());
        }
        assertEquals(List.of(), new LaidMap(cut.map(), cut.works(), new Dressing(), 0).problems());
    }

    @Test
    void theRoadsAreAsLongAsTheyWere() {
        assertEquals(length(town), length(cut.map()), 1);
    }

    @Test
    void whatIsUnderThemIsReadAsItWasWritten() {
        assertEquals(cut.works(), new ListedGroundworks(cut.works()).under(cut.map()));
    }

    private double length(final RoadMap map) {
        return map.sections().stream().map(one -> one.section()).map(Section::works)
                .filter(Lengthwise.class::isInstance)
                .mapToDouble(works -> ((Lengthwise) works).length()).sum();
    }
}
