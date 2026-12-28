package melons.innocent.glm.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.seats.BenchLines;
import melons.innocent.extended.seats.BenchMade;
import melons.innocent.extended.seats.BenchRoom;
import melons.innocent.extended.seats.CarSeatLines;
import melons.innocent.extended.seats.CarSeatMade;
import melons.innocent.extended.seats.CarSeatRoom;
import melons.innocent.extended.seats.CarSeatWalls;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Pieced;
import melons.innocent.parts.core.Side;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * The retro saloon's seats: two in front, bolted to the floor's two members, and a bench behind, hooked to its pan and
 * to the wall behind that. Where the hips are is worked out from the room over heads and for legs that the original was
 * sold as having, made as much larger as the car is.
 *
 * @param lines where the shell runs
 * @param walls how thick their sheet is
 */
record SantanaSeats(ShellLines lines, CarSeatWalls walls) {

    private static final String FRONT = "front seat";
    private static final String REAR = "rear seat";
    /** Where hips are: in front out from the middle, up and along; and behind, up and along. */
    private static final Vec3 HIPS = new Vec3(39, 53, -134);
    private static final Vec3 BEHIND = new Vec3(0, 56, -205);
    /** How wide the bench's cushion and its back are. */
    private static final double WIDE = 132;
    private static final double BACK = 126;

    /** The front seat's figures. */
    CarSeatLines front() {
        return new CarSeatLines(HIPS, new CarSeatRoom(lines.crossTop(), lines.crosses().getLast(),
                lines.crosses().getFirst()));
    }

    /** The bench's. */
    BenchLines bench() {
        return new BenchLines(BEHIND, new BenchRoom(lines.seat(), lines.heel(), lines.seatWall(), lines.overAxle(),
                lines.tunnelX(), lines.tunnelY()),
                WIDE, BACK);
    }

    /** Where they are fixed to the shell, each place by its name on that. */
    Map<String, Vec3> places() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Pieced.Held at : seat().held()) {
            named.put(Side.RIGHT.named(on(at)), at.at());
            named.put(Side.LEFT.named(on(at)), new Vec3(-at.at().x(), at.at().y(), at.at().z()));
        }
        rear().held().forEach(at -> named.put(on(at), at.at()));
        return named;
    }

    /** They, joined to {@code root}. */
    List<Connection> joined(final Part root) {
        final CarSeatMade seat = seat();
        final BenchMade rear = rear();
        final List<Connection> front = new Pieced(FRONT, seat.tracks(), seat.pieces(), seat.joints(), seat.held())
                .connections();
        final List<Connection> behind = new Pieced(REAR, REAR, rear.pieces(), rear.joints(), rear.held())
                .connections();
        final List<Connection> all = new ArrayList<>();
        Stream.concat(seat.held().stream(), rear.held().stream()).forEach(at -> all.add(new Connection(at.piece()
                + " on the " + at.name(), root, on(at), named(front, behind, at.piece()), at.name(),
                at.piece().equals(seat.tracks()) ? Joining.BOLTED : Joining.SEATED)));
        all.addAll(front);
        all.addAll(behind);
        return all;
    }

    private Part named(final List<Connection> front, final List<Connection> behind, final String name) {
        return Stream.concat(front.stream(), behind.stream()).map(Connection::carrier)
                .filter(p -> p.name().equals(name)).findFirst().orElseThrow();
    }

    /** What a place is called on the shell. */
    private String on(final Pieced.Held at) {
        return at.piece() + ", " + at.name() + (at.at().x() > 0 ? ", right" : "");
    }

    private CarSeatMade seat() {
        return new CarSeatMade(FRONT, front(), walls);
    }

    private BenchMade rear() {
        return new BenchMade(REAR, bench());
    }
}
