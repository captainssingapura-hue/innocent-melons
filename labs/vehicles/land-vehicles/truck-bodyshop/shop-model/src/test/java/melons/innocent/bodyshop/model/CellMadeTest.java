package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.existences.CabParts;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.parts.core.Apart;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cab's safety cell as it is made: every form closed; all put together, each part touching what it is joined to and
 * none in another, however thick; as big outside whatever its walls; and as heavy as its bars' sections say.
 */
class CellMadeTest {

    private static final double FINE = 0.15;
    /** What is no more than a corner's plate laid not quite square on a bar, in cubic centimetres. */
    private static final double LEAST = 0.2;
    private final CellMade made = new CellMade();

    /** A part's form where it stands in the cab. */
    private record Standing(PartAt part, Mesh form) {
    }

    @Test
    void everyPartReachedAndMeetingWhereItIsJoined() {
        final Assembled built = made.assembled();
        assertEquals(List.of(), made.platform().problems());
        assertEquals(List.of(), built.problems(1e-9));
        assertEquals(41, built.placed().size(), "20 bars, 9 of them pairs, and 6 pairs of plates");
        assertTrue(built.placed().keySet().stream().allMatch(p -> p.part().kind().isPresent()));
        final var tree = new CabParts().tree();
        assertEquals(tree.leaves().size() - tree.under(new CabParts.FrontWall()).size()
                        - tree.under(new CabParts.SleeperFrame()).size()
                        - tree.under(new CabParts.Skins()).size() - tree.under(new CabParts.Doors()).size()
                        - tree.under(new CabParts.Glazing()).size() - tree.under(new CabParts.Hardware()).size()
                        - tree.under(new CabParts.Mirrors()).size(),
                built.placed().keySet().stream()
                .map(p -> p.part().kind().orElseThrow()).distinct().count(),
                "of every kind but the front wall's, a sleeper's and its covering's one at least");
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.4, 1.2})
    void everyFormClosedAndNoneInAnother(final double thick) {
        final List<Standing> all = standing(all(thick));
        for (final Standing s : all) {
            new Closed(s.form()).checked();
            assertTrue(new Weighing().volume(s.form()) > 0, s.part().said() + " facing out");
        }
        final List<Standing> right = all.stream().filter(s -> s.part().side() != Side.LEFT).toList();
        assertEquals(List.of(), IntStream.range(0, right.size()).parallel().boxed()
                .flatMap(i -> right.subList(i + 1, right.size()).stream().map(o -> both(right.get(i), o)))
                .filter(s -> !s.isEmpty()).toList());
    }

    @Test
    void eachPartTouchingWhatItIsJoinedTo() {
        final Map<String, Mesh> forms = new HashMap<>();
        standing(new SafetyCell()).stream().filter(s -> s.part().side() != Side.LEFT)
                .forEach(s -> forms.put(s.part().part().name(), s.form()));
        final List<String> loose = new ArrayList<>();
        for (final Connection c : made.platform().connections()) {
            final double apart = new Apart(forms.get(c.carrier().name()), forms.get(c.carried().name())).least();
            if (apart > 0.05) {
                loose.add(String.format(Locale.ROOT, "%s: %.2f", c.name(), apart));
            }
        }
        assertEquals(List.of(), loose);
    }

    @Test
    void asBigOutsideHoweverThickAndHeavierByAsMuch() {
        final Assembled thin = new CellMade(all(0.3)).assembled();
        final Assembled thick = new CellMade(all(0.6)).assembled();
        for (final double way : new double[] {-1, 1}) {
            assertEquals(far(thin, new Vec3(way, 0, 0)), far(thick, new Vec3(way, 0, 0)), 1e-9);
            assertEquals(far(thin, new Vec3(0, way, 0)), far(thick, new Vec3(0, way, 0)), 1e-9);
        }
        final double ratio = new Weighing().kilograms(thick) / new Weighing().kilograms(thin);
        assertTrue(ratio > 1.85 && ratio < 2, "nearly twice: " + ratio);
        final double as = new Weighing().kilograms(made.assembled());
        assertEquals(180, as, 3, "kilograms");
    }

    private double far(final Assembled built, final Vec3 way) {
        return built.placed().entrySet().stream().filter(e -> !e.getKey().part().name().endsWith("gusset"))
                .flatMap(e -> e.getKey().shape().form().points().stream().map(p -> p.plus(e.getValue())))
                .mapToDouble(p -> p.dot(way)).max().orElseThrow();
    }

    private SafetyCell all(final double thick) {
        SafetyCell cell = new SafetyCell();
        for (final var kind : new CabParts().tree().leaves()) {
            cell = cell.thickened(kind, thick);
        }
        return cell;
    }

    private List<Standing> standing(final SafetyCell cell) {
        return new CellMade(cell).assembled().placed().entrySet().stream().map(e -> {
            final Mesh form = e.getKey().shape().form();
            return new Standing(e.getKey(), new Mesh(form.points().stream().map(p -> p.plus(e.getValue())).toList(),
                    form.facings(), form.corners(), form.ons()));
        }).toList();
    }

    private String both(final Standing one, final Standing other) {
        final double volume = new Shared(one.form(), other.form(), FINE).volume();
        return volume < LEAST ? "" : String.format(Locale.ROOT, "%s in %s: %.2f", one.part().said(),
                other.part().said(), volume);
    }
}
