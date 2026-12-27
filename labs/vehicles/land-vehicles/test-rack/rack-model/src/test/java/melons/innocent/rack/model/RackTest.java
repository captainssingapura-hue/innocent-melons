package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Overlapping;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Heights;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSet;
import melons.innocent.rack.spec.RackSize;
import melons.innocent.rack.spec.Stance;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The rack made: every part of it reached and meeting where it is joined, none where another is however its posts
 * stand, its pans' tops at the height it says, and each post moving nothing but its own.
 */
class RackTest {

    private static final Map<RackSize, Stance> STOOD = Map.of(
            RackSize.LIGHT, new Stance("a pickup", List.of(new Foot("front", 94, 0, 43.6, 31.5),
                    new Foot("rear", 93.5, -369, 43.6, 31.5)),
                    List.of(new Hold("front", 55, -136, 35, 10), new Hold("rear", 78, -250, 21, 0))),
            RackSize.HEAVY, new Stance("a truck", List.of(new Foot("front", 104, 0, 52, 30),
                    new Foot("first drive", 93, -520, 52, 62), new Foot("second drive", 93, -650, 52, 62)),
                    List.of(new Hold("front", 43, -150, 70, 8), new Hold("rear", 43, -585, 80, 8))));

    private RackSet set(final RackSize size) {
        return new RackSet(size.figures(), STOOD.get(size));
    }

    @ParameterizedTest
    @EnumSource(RackSize.class)
    void everyPartReachedAndMeetingAndOfItsKind(final RackSize size) {
        final Rack rack = new Rack(set(size));
        assertEquals(List.of(), rack.platform().problems());
        final Assembled made = rack.assembled();
        assertEquals(List.of(), made.problems(1e-6));
        assertTrue(made.placed().keySet().stream().allMatch(p -> p.part().group() == Group.RACK
                && p.part().kind().isPresent()));
        final int post = size.figures().post().belt().isPresent() ? 11 : 6;
        assertEquals(1 + 2 * (post * set(size).stance().feet().size() + 5 * set(size).stance().holds().size()),
                made.placed().size());
        assertEquals(0, most(made, "rack bed", v -> -v.y()), 1e-9);
        assertTrue(new Weighing().kilograms(made) > 5_000, "heavy enough not to be shaken by what it shakes");
    }

    @ParameterizedTest
    @EnumSource(RackSize.class)
    void nothingWhereAnotherIsHoweverItStands(final RackSize size) {
        final RackSet level = set(size);
        final double reach = size.figures().post().reach();
        for (final RackSet one : List.of(level.holding(true), level.at(new Heights(level.stance().feet().size())
                .both(0, reach).left(1, -reach).right(1, reach)))) {
            final Rack rack = new Rack(one);
            assertEquals(List.of(), new Overlapping(rack.platform(), rack.assembled(), 0.25).found(0.05).stream()
                    .map(p -> p.one().said() + " in " + p.other().said() + ": " + p.volume()).toList());
        }
    }

    @Test
    void theTyresGroundWhereItSaysAndEachPostItsOwn() {
        final RackSet level = set(RackSize.LIGHT);
        final RackFigures rack = level.rack();
        assertEquals(125.2, rack.ground(), 1e-9);
        final Assembled made = new Rack(level.at(new Heights(2).left(0, 12))).assembled();
        assertEquals(rack.ground() + 12, tyre(made, "left front post belt"), 1e-9);
        assertEquals(rack.ground(), tyre(made, "right front post belt"), 1e-9);
        assertEquals(rack.ground(), tyre(made, "left rear post belt"), 1e-9);
        assertEquals(12, tyre(made, "left front post load cell", "top") - tyre(made, "right front post load cell",
                "top"), 1e-9);
    }

    @Test
    void itsJawsRoundWhatTheyHoldAndLetDown() {
        final RackSet level = set(RackSize.LIGHT);
        assertEquals(125.2 + 35, tyre(new Rack(level.holding(true)).assembled(), "right front stand jaw", "held"),
                1e-9);
        assertEquals(125.2 + 15 - 12, tyre(new Rack(level).assembled(), "right front stand jaw", "held"), 1e-9);
    }

    /** Each drum round once as its belt goes as far as it is round, its top backward under a wheel going ahead. */
    @Test
    void itsDrumsAsItsBeltsRun() {
        final Rack rack = new Rack(set(RackSize.LIGHT));
        final Assembled made = rack.assembled();
        assertEquals(8, rack.spinning().size());
        for (final Spinning drum : rack.spinning()) {
            final PartAt part = part(made, drum.part());
            final Vec3 middle = made.at(part).plus(part.point("middle").at());
            assertEquals(0, drum.about().at().minus(middle).length(), 1e-9, drum.part());
            final Vec3 top = middle.plus(new Vec3(0, 5, 0));
            assertTrue(drum.moved(new Turns().on(Map.of(drum.shaft(), 60.0), 0.05)).of(top).z() < top.z() - 1);
            assertEquals(0, drum.moved(new Turns().on(Map.of(drum.shaft(), 60.0), 1)).of(top).minus(top).length(),
                    1e-9);
        }
        assertEquals(12, new Rack(set(RackSize.HEAVY)).spinning().size(), "two drums under each of six feet");
    }

    /** Whether put together so, or put together level and its parts moved: it is the same. */
    @Test
    void itsPartsWhereItSaysTheyHaveMoved() {
        final RackSet level = set(RackSize.LIGHT);
        final RackSet other = level.at(new Heights(2).left(0, 12).right(1, -20));
        final Assembled standing = new Rack(level.holding(true)).assembled();
        final Posture posture = new Rack(other).posture();
        new Rack(other).assembled().placed().forEach((part, at) -> {
            final Vec3 was = standing.at(part(standing, part.said()));
            final Vec3 now = posture.parts().containsKey(part.said())
                    ? posture.parts().get(part.said()).moved().of(was) : was;
            assertEquals(0, now.minus(at).length(), 1e-9, part.said());
        });
    }

    @Test
    void notMadeWhereItCannotStand() {
        assertThrows(IllegalArgumentException.class, () -> new Rack(new RackSet(RackSize.LIGHT.figures(),
                STOOD.get(RackSize.HEAVY))));
    }

    private double tyre(final Assembled made, final String said) {
        return tyre(made, said, "tyre");
    }

    /** How high the point {@code named} of the part called {@code said} is. */
    private double tyre(final Assembled made, final String said, final String named) {
        final PartAt part = part(made, said);
        return made.at(part).plus(part.point(named).at()).y();
    }

    private double most(final Assembled made, final String said, final ToDoubleFunction<Vec3> way) {
        final PartAt part = part(made, said);
        return part.shape().form().points().stream().map(v -> v.plus(made.at(part))).mapToDouble(way).max()
                .orElseThrow();
    }

    private PartAt part(final Assembled made, final String said) {
        return made.placed().keySet().stream().filter(p -> p.said().equals(said)).findFirst().orElseThrow();
    }
}
