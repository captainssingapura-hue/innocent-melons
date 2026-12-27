package melons.innocent.glm.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.controls.BracketLines;
import melons.innocent.extended.controls.BracketMade;
import melons.innocent.extended.controls.HandWheel;
import melons.innocent.extended.controls.OnTheLeft;
import melons.innocent.extended.controls.SteeringCoats;
import melons.innocent.extended.controls.SteeringLines;
import melons.innocent.extended.controls.SteeringMade;
import melons.innocent.extended.controls.SteeringSizes;
import melons.innocent.extended.controls.SteeringWalls;
import melons.innocent.extended.existences.ControlParts;
import melons.innocent.extended.seats.CarSeatWalls;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Joint;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Piece;
import melons.innocent.parts.core.Pieced;
import melons.innocent.vehiclelab.forms.Coat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * What the retro saloon is steered by, on the left: a car's wheel ahead of the driver's seat, on a column that hangs
 * from the bulkhead. The middle of its wheel is as high over the heel, 64.6 cm, as in the middling saloon a study of
 * drivers sat them in; and as far behind the ball of the foot, 55 cm, with that a little ahead of the bulkhead. Its
 * shaft ends short of the bulkhead: the joints from there to the steering gear are not made.
 *
 * @param lines where the shell runs
 */
record SantanaSteering(ShellLines lines) {

    /** What the bulkhead calls where the column hangs from it. */
    static final String PLACE = "column bracket";
    private static final String ON = "bulkhead";
    private static final double OVER = 64.6;
    private static final double BEHIND = 60;
    /** How far the wheel turns for the road wheels: what the kindred saloon with power steering had. */
    private static final double GEARS = 17.2;
    /** The bracket's plate: how far either way of the column, how far over the floor its middle is, how high it is. */
    private static final double PLATE = 8;
    private static final double UP = 53;
    private static final double HIGH = 10;
    /** How far down the column its cheeks begin and end. */
    private static final double FROM = 26;
    private static final double TO = 40;
    /** How far the bulkhead's face is behind its middle, and the plate off that. */
    private static final double FACE = 0.1;

    /** The figures, as if the driver sat on the right. */
    SteeringLines figures() {
        return new SteeringSizes().car(new Vec3(new SantanaSeats(lines, new CarSeatWalls()).front().rested().hip().x(),
                lines.floor() + OVER, lines.bulkhead() - BEHIND));
    }

    /** How its wheel turns. */
    HandWheel turning() {
        return new HandWheel(figures(), GEARS).onTheLeft();
    }

    /** Where on the bulkhead its bracket is bolted. */
    Vec3 place() {
        return new OnTheLeft().of(bracket().middle());
    }

    /** It, joined to {@code bulkhead}. */
    List<Connection> joined(final Part bulkhead) {
        final OnTheLeft left = new OnTheLeft();
        final SteeringWalls walls = new SteeringWalls();
        final SteeringMade made = new SteeringMade(figures(), walls::of);
        final BracketMade bracket = new BracketMade(bracket(), figures(), walls.of(new ControlParts.ColumnBracket()));
        final List<Piece> pieces = Stream.concat(Stream.of(bracket.piece()), made.pieces().stream()).map(left::of)
                .toList();
        final List<Joint> joints = Stream.concat(Stream.of(bracket.joint()), made.joints().stream()).map(left::of)
                .toList();
        final List<Connection> own = new Pieced("steering", BracketMade.BRACKET, pieces, joints, List.of(
                new Pieced.Held(BracketMade.BRACKET, ON, place(), true))).connections();
        final List<Connection> all = new ArrayList<>(List.of(new Connection(PLACE, bulkhead, PLACE,
                own.getFirst().carrier(), ON, Joining.BOLTED)));
        all.addAll(own);
        return all;
    }

    /** {@code seen}, and these parts as they come. */
    Finishes seen(final Finishes seen) {
        Finishes all = seen;
        for (final Piece piece : new SteeringMade(figures(), new SteeringWalls()::of).pieces()) {
            final Optional<Coat> coat = new SteeringCoats().of(piece.kind());
            if (coat.isPresent()) {
                all = all.with(piece.name(), coat.get());
            }
        }
        return all;
    }

    private BracketLines bracket() {
        final double middle = figures().middle().x();
        final double up = lines.floor() + UP;
        final double along = lines.bulkhead() - FACE;
        return new BracketLines(new Vec3(middle - PLATE, up, along), new Vec3(middle + PLATE, up, along), HIGH, FROM,
                TO);
    }
}
