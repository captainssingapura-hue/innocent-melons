package melons.innocent.extended.controls;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.extended.existences.VehicleParts;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What a vehicle is steered by, made to the figures of a car, two pickups and a truck: the same parts in each, every
 * form closed, every piece at what it is joined to and none in another; and its levers in reach of its rim.
 */
class SteeringMadeTest {

    private static final double LEAST = 0.2;
    private static final double GLUE = 0.65;
    private static final double FINE = 0.2;
    private static final Vec3 MIDDLE = new Vec3(40, 90, -100);

    static Stream<SteeringLines> all() {
        final SteeringSizes sizes = new SteeringSizes();
        return Stream.of(sizes.car(MIDDLE), sizes.pickup(MIDDLE), sizes.heavyPickup(MIDDLE), sizes.truck(MIDDLE));
    }

    @ParameterizedTest
    @MethodSource("all")
    void ofEveryKindAndEveryFormClosedAndFacingOut(final SteeringLines lines) {
        final List<Piece> pieces = pieces(lines, new SteeringWalls());
        assertEquals(new HashSet<>(new VehicleParts().tree().under(new ControlParts.SteeringControl())),
                new HashSet<>(pieces.stream().map(Piece::kind).toList()));
        pieces.forEach(p -> {
            assertEquals(0, new Closing().open(p.form()), p.name());
            assertTrue(new Weighing().volume(p.form()) > 0, p.name());
        });
    }

    @ParameterizedTest
    @MethodSource("all")
    void everyPieceAtWhatItIsJoinedTo(final SteeringLines lines) {
        final List<Piece> pieces = pieces(lines, new SteeringWalls());
        final List<Joint> joints = new ArrayList<>(new SteeringMade(lines, new SteeringWalls()::of).joints());
        joints.add(bracket(lines, 0.3).joint());
        final List<String> loose = new ArrayList<>();
        for (final Joint j : joints) {
            for (final String name : List.of(j.carrier(), j.carried())) {
                final double off = off(pieces.stream().filter(p -> p.name().equals(name)).findFirst().orElseThrow()
                        .form(), j.at());
                if (off > GLUE) {
                    loose.add(j.carrier() + " to " + j.carried() + ": " + name + " is " + off + " off");
                }
            }
        }
        assertEquals(List.of(), loose);
    }

    @ParameterizedTest
    @MethodSource("all")
    void noneInAnother(final SteeringLines lines) {
        assertEquals(List.of(), met(pieces(lines, new SteeringWalls())));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.8})
    void noneInAnotherHoweverThick(final double thick) {
        SteeringWalls walls = new SteeringWalls();
        for (final Leaf<?> kind : new VehicleParts().tree().under(new ControlParts.SteeringControl())) {
            walls = walls.has(kind) ? walls.with(kind, thick) : walls;
        }
        final SteeringWalls so = walls;
        assertEquals(List.of(), all().flatMap(lines -> met(pieces(lines, so)).stream()).toList());
    }

    /** A hand on the rim has the end of either lever by its fingers: no more than 13 cm from the rim. */
    @ParameterizedTest
    @MethodSource("all")
    void theLeversInReachOfTheRim(final SteeringLines lines) {
        for (final ColumnLines.Stalk s : lines.column().stalks()) {
            final double end = s.down() - 3;
            final double out = Math.abs(lines.wheel().round() - lines.wheel().grip() - s.to());
            assertTrue(Math.hypot(out, end) < 13, s.name() + " " + Math.hypot(out, end) + " off the rim's middle");
            assertTrue(end - s.round() - lines.wheel().grip() > 3.5, s.name() + " leaves room for a hand on the rim");
        }
    }

    /** Four sizes of one wheel: each larger than the last, and none but the truck's flat or so near level. */
    @Test
    void eachToItsOwnFigures() {
        final List<SteeringLines> all = all().toList();
        assertEquals(List.of(38L, 39L, 41L, 45L), all.stream().map(l -> Math.round(2 * l.wheel().round())).toList());
        assertEquals(List.of(65.0, 62.0, 62.0, 30.0), all.stream().map(SteeringLines::tilt).toList());
        all.forEach(l -> assertEquals(2 * l.wheel().round(), across(l), 0.02));
    }

    private double across(final SteeringLines lines) {
        final Mesh rim = new SteeringMade(lines, new SteeringWalls()::of).pieces().stream()
                .filter(p -> p.name().equals(SteeringMade.RIM)).findFirst().orElseThrow().form();
        final double most = rim.points().stream().mapToDouble(Vec3::x).max().orElseThrow();
        return most - rim.points().stream().mapToDouble(Vec3::x).min().orElseThrow();
    }

    /** All of it, and a bracket to a flat face ahead. */
    private List<Piece> pieces(final SteeringLines lines, final SteeringWalls walls) {
        final List<Piece> pieces = new ArrayList<>(new SteeringMade(lines, walls::of).pieces());
        pieces.add(bracket(lines, walls.bracket()).piece());
        return pieces;
    }

    private BracketMade bracket(final SteeringLines lines, final double thick) {
        final Vec3 end = lines.at(0, 44, 0).plus(new Vec3(0, 14, 12));
        return new BracketMade(new BracketLines(end.minus(new Vec3(8, 0, 0)), end.plus(new Vec3(8, 0, 0)), 8, 28, 40),
                lines, thick);
    }

    private List<String> met(final List<Piece> pieces) {
        final List<String> all = new ArrayList<>();
        for (int a = 0; a < pieces.size(); a++) {
            for (int b = a + 1; b < pieces.size(); b++) {
                final double volume = new Shared(pieces.get(a).form(), pieces.get(b).form(), FINE).volume();
                if (volume > LEAST) {
                    all.add(pieces.get(a).name() + " in " + pieces.get(b).name() + " by " + volume);
                }
            }
        }
        return all;
    }

    /** How far {@code at} is from the nearest of a form's triangles, as near as looking at points on each tells. */
    private double off(final Mesh form, final Vec3 at) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = 0; k + 2 < form.corners().size(); k += 3) {
            final Vec3 a = form.points().get(form.corners().get(k));
            final Vec3 ab = form.points().get(form.corners().get(k + 1)).minus(a);
            final Vec3 ac = form.points().get(form.corners().get(k + 2)).minus(a);
            final int steps = (int) Math.ceil(Math.max(ab.length(), ac.length()) / 0.5);
            for (int i = 0; i <= steps; i++) {
                for (int j = 0; j <= steps - i; j++) {
                    least = Math.min(least, a.plus(ab.times((double) i / steps)).plus(ac.times((double) j / steps))
                            .minus(at).length());
                }
            }
        }
        return least;
    }
}
