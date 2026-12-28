package melons.innocent.bodyshop.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.bodyshop.existences.InsideParts;
import melons.innocent.bodyshop.spec.Bonnet;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.bodyshop.spec.CabSkins;
import melons.innocent.bodyshop.spec.CabStance;
import melons.innocent.bodyshop.spec.InsideWalls;
import melons.innocent.bodyshop.spec.SafetyCell;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.extended.existences.VehicleParts;
import melons.innocent.frame.truck.spec.CabKind;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is inside a cab: every part there and at what it is joined to, every form closed; and nothing in anything else
 * nor in the cab, however thick, and wherever its seats are slid and however they ride.
 */
class InsideMadeTest {

    private static final double LEAST = 0.2;
    private static final double GLUE = 0.65;
    private static final double FINE = 0.2;

    @ParameterizedTest
    @EnumSource(CabKind.class)
    void everyKindThereAndEveryPartAtWhatItIsJoinedTo(final CabKind kind) {
        final InsideMade made = new InsideMade(new CabInside(new SafetyCell(kind)));
        assertEquals(kinds().stream().filter(k -> kind == CabKind.SLEEPER
                || !(k.parent() instanceof InsideParts.Sleeping)).count(), made.pieces().stream().map(Piece::kind)
                .distinct().count());
        final Stood stood = new Stood(new CabMade(new SafetyCell(kind), true).assembled());
        made.pieces().forEach(p -> assertTrue(stood.forms().containsKey(p.name()), p.name()));
        assertEquals(List.of(), stood.loose(new CabMade(new SafetyCell(kind), true).platform(new CabStance()
                .in(new Bonnet().hang().rest())), GLUE));
    }

    @ParameterizedTest
    @EnumSource(CabKind.class)
    void everyFormClosedAndNoneInAnother(final CabKind kind) {
        assertEquals(List.of(), met(new CabInside(new SafetyCell(kind))));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.2})
    void howeverThick(final double thick) {
        SafetyCell cell = new SafetyCell(CabKind.SLEEPER);
        for (final Leaf<?> part : kinds()) {
            if (new InsideWalls().has(part)) {
                cell = cell.thickened(part, thick);
            }
        }
        assertEquals(List.of(), met(new CabInside(cell)));
    }

    /** Back and ahead along its tracks, and down and up on its spring. */
    @ParameterizedTest
    @CsvSource({"-12, 0", "12, 0", "0, -5", "0, 5", "-12, -5", "12, 5"})
    void whereverTheSeatsAre(final double along, final double up) {
        assertEquals(List.of(), met(new CabInside(new SafetyCell(CabKind.SLEEPER)).moved(along, up)));
        assertEquals(List.of(), met(new CabInside(new SafetyCell()).moved(along, up)));
    }

    /** What is inside a cab of its own, what a truck's seat is made of, and what it is steered by. */
    private List<Leaf<?>> kinds() {
        final List<Leaf<?>> all = new ArrayList<>(new InsideParts().tree().leaves());
        new VehicleParts().tree().under(new SeatParts.Seats()).stream()
                .filter(k -> !(k.parent() instanceof SeatParts.CarSeat)).forEach(all::add);
        all.addAll(new VehicleParts().tree().under(new ControlParts.SteeringControl()));
        return all;
    }

    /** Which of what is inside are in one another, or in what is round them. */
    private List<String> met(final CabInside inside) {
        final Map<String, Mesh> own = right(new InsideMade(inside).pieces());
        final Stood stood = new Stood(own);
        stood.closed();
        final Map<String, Mesh> round = right(new CellMade(inside.cell()).pieces());
        round.putAll(right(new SkinMade(new CabSkins(inside.cell())).pieces()));
        new Stood(new CabMade(inside.cell()).assembled()).forms().forEach(round::putIfAbsent);
        final List<String> all = own.entrySet().parallelStream().flatMap(a -> round.entrySet().stream()
                .filter(b -> new Shared(a.getValue(), b.getValue(), FINE).volume() > LEAST)
                .map(b -> a.getKey() + " in " + b.getKey())).collect(Collectors.toList());
        all.addAll(stood.met(LEAST));
        return all;
    }

    /** Their forms, those that are on the left alone turned over to the right. */
    private Map<String, Mesh> right(final List<Piece> pieces) {
        final Map<String, Mesh> all = new LinkedHashMap<>();
        final Stood turning = new Stood(all);
        pieces.forEach(p -> all.put(p.name(), !p.paired() && p.form().points().stream().allMatch(v -> v.x() < 0)
                ? turning.mirrored(p.form()) : p.form()));
        return all;
    }
}
