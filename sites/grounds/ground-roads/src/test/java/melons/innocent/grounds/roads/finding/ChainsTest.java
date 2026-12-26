package melons.innocent.grounds.roads.finding;

import melons.innocent.grounds.works.under.Part;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up map's network followed from section to section. */
class ChainsTest {

    private final RoadMap town = new TownMap().map();
    private final List<Chain> chains = new Chains(new MapWorks(town)).all();

    @Test
    void everySectionThatGoesAlongIsInOneOfThem() {
        final List<String> all = chains.stream().flatMap(chain -> chain.sections().stream()).map(Section::name).sorted()
                .toList();
        assertEquals(town.sections().stream().map(one -> one.section()).filter(one -> !(one instanceof JunctionSection))
                .map(Section::name).sorted().toList(), all);
        assertTrue(chains.size() < all.size() / 4, chains.size() + " of " + all.size());
    }

    @Test
    void wholeItIsEveryPartAndNothingTwice() {
        for (final Chain chain : chains) {
            final Chain.Gone gone = chain.gone();
            final double half = gone.length() / 2;
            assertEquals(chain.sections().stream().map(Section::name).toList(), gone.parts(0, gone.length()).stream()
                    .map(Part::of).toList());
            double so = 0;
            for (final List<Part> parts : List.of(gone.parts(0, half), gone.parts(half, gone.length()))) {
                for (final Part part : parts) {
                    so += part.to() - part.from();
                }
            }
            assertEquals(gone.length(), so, 0.002 * (chain.sections().size() + 1));
        }
    }
}
