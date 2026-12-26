package melons.innocent.singapore.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.rising.Height;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.RoadSection;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.defaults.Defaults;
import melons.innocent.road.standard.defaults.Lookup;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The expressways kept with their heights are those there are, all of each, and lie where the map has them but for what
 * little each was moved aside to have room: so text left behind by a change to the others is found out. They are
 * written as they are read.
 */
@Tag("slow")
class RaisedTest {

    /** How far a road may end from where the map has it, and how far along another it may leave it, in centimetres. */
    private static final double ASIDE = 2_000;

    private final Standards standards = new SingaporeDefaults().standards();
    private final Expressways expressways = new Expressways();
    private final Layout whole = new Layout(expressways.network(), standards);
    private final Network level = new Done().of(expressways, whole);
    private final RoadText text = new RoadText();
    private final Network raised = text.raised();

    @Test
    void theSameRoadsAllButWhereTheMapHasThem() {
        assertEquals(level.roads().stream().map(Road::name).toList(), raised.roads().stream().map(Road::name)
                .toList());
        assertEquals(level.forks().size(), raised.forks().size());
        for (int k = 0; k < level.forks().size(); k++) {
            final Fork flat = level.forks().get(k);
            final Fork high = raised.forks().get(k);
            assertEquals(flat.gate() + flat.road() + flat.side(), high.gate() + high.road() + high.side());
            assertEquals(flat.at(), high.at(), ASIDE, flat.name());
        }
        final Layout low = new Layout(level, standards);
        final Layout laid = new Layout(raised, standards);
        for (final Alignment line : laid.lines().values()) {
            final Alignment flat = low.lines().get(line.road().road().name());
            assertEquals(flat.end().x(), line.end().x(), ASIDE, line.road().road().name());
            assertEquals(flat.end().z(), line.end().z(), ASIDE, line.road().road().name());
        }
        assertTrue(laid.lines().get("CTE 1").at(1_250_000).up() < -1_000, "not under the ground in its tunnel");
    }

    /** Each section whose elevation is said by hand lies so, told as it is from where the flat ground is. */
    @Test
    void asHighAsIsSaidByHand() {
        final SectionValues<Height> said = new StatedText().elevations();
        assertEquals(List.of(), said.problems(level));
        assertEquals(2, said.said().size());
        final Layout laid = new Layout(raised, standards);
        for (final SectionValues.Said<Height> one : said.said()) {
            final RoadSection section = one.section();
            for (double s = section.from() + 2_000; s <= section.to() - 2_000; s += 1_000) {
                assertEquals(((Height.Up) one.value()).elevation().up(), laid.lines().get(section.road()).at(s).up(),
                        30, section.road() + " at " + s);
            }
        }
        assertEquals(new Height.Over(Height.Level.SEABED, -1_400), new StatedText().elevations(List.of(
                "# a note", "elevation\tMCE 1\t2040\t2460\tseabed\t-14")).said().getFirst().value());
    }

    /** Each tunnel said to be lined is there, and what it is lined with is said; one that is not said is refused. */
    @Test
    void linedWhereThereAreTunnels() {
        final Defaults<Optional<Lining>> said = new StatedText().linings();
        assertEquals(List.of(), new Lookup(raised, standards).problems(said));
        assertEquals(14, said.roads().size());
        for (final String road : said.roads().keySet()) {
            assertTrue(raised.road(road).orElseThrow().carried().stream().anyMatch(stretch ->
                    stretch.carrier() instanceof Carrier.Tunnel), road + " is in no tunnel");
        }
        assertThrows(IllegalArgumentException.class, () -> new StatedText().linings(List.of(
                "lined\tKPE 1\tgold")));
        final List<String> twice = List.of("lining\twhite\t1\t2 3 #ffffff 0", "lined\tKPE 1, KPE 2\twhite",
                "lined\tKPE 2\twhite");
        assertEquals(2, new StatedText().linings(twice.subList(0, 2)).roads().size());
        assertThrows(IllegalArgumentException.class, () -> new StatedText().linings(twice));
    }

    @Test
    void everySlipRoadOfItAndNoWayThroughAJunction() {
        final List<String> names = new Entire(List.of("CTE")).of(expressways, whole).roads().stream()
                .map(Road::name).toList();
        assertTrue(names.containsAll(List.of("CTE 1", "CTE 2", "PIE 1", "AYE 2", "SLE 1")));
        assertFalse(names.stream().anyMatch(name -> name.startsWith("KPE") || name.startsWith("MCE")));
        assertEquals(71, names.stream().filter(name -> name.startsWith("slip ")).count());
        assertThrows(IllegalArgumentException.class, () -> new Entire(List.of("XYZ")).of(expressways, whole));
    }

    @Test
    void writtenAsTheyAreRead() {
        assertEquals(text.written(raised), text.written(text.raised(text.written(raised))));
    }
}
