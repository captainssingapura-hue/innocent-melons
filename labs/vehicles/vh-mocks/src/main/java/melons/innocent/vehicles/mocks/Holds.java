package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aeroplane's hold, hollow, open behind under its raised tail: shut there by a ramp let down behind it to the
 * ground,
 * and by a door behind that, which goes up into the tail. In centimetres, but for its gates.
 *
 * @param room the room it has
 * @param tail the room the tail has behind it
 */
record Holds(Room room, Room tail) {

    /** How thick its skin is, and how high its floor. */
    private static final double SKIN = 6;
    private static final double FLOOR = 105;
    /** How far the ramp reaches behind the hold and how high that end is, shut; and the door behind it. */
    private static final double RAMP = 300;
    private static final double RISES = 251;
    private static final double DOOR = 660;
    private static final double HANGS = 334;
    /** How far apart the ramp and the door are, and how wide they are, to either side. */
    private static final double GAP = 2;
    private static final double WIDE = 126;
    private static final double CM = 100;

    /** That of the aeroplane with that {@code sheet}. */
    Holds(final Sheet sheet) {
        this(new Room(sheet, "hold"), new Room(sheet, "tail"));
    }

    /** What of an aeroplane with that {@code sheet} opens: nothing, where it has no hold. */
    static final class Of {

        private final Sheet sheet;

        Of(final Sheet sheet) {
            this.sheet = sheet;
        }

        List<Gate> gates() {
            return sheet.blocks().stream().anyMatch(block -> block.name().equals("hold")) ? new Holds(sheet).gates() :
                    List.of();
        }
    }

    /** The ramp, let down till its end is on level ground, and the door, up as far again as it hung. */
    List<Gate> gates() {
        final double hinge = FLOOR - 11;
        final double rises = RISES - hinge;
        final double ground = Math.asin((hinge - 9) / Math.hypot(RAMP, rises));
        return List.of(new Gate(spot(ramp()), Math.atan2(rises, RAMP) + ground), new Gate(spot(door()), 2 * Math.atan2(
                HANGS - RISES, DOOR - RAMP - GAP)));
    }

    private Spot spot(final Vec3 at) {
        return new Spot(at.x() / CM, at.y() / CM, at.z() / CM);
    }

    private Vec3 ramp() {
        return new Vec3(0, FLOOR - 11, room.back());
    }

    private Vec3 door() {
        return new Vec3(0, HANGS, room.back() - DOOR);
    }

    void drawn(final Shapes to) {
        final Hoop back = new Hoop(room.back(), room.low() + 6, room.high(), room.half());
        final List<Mesh> skin = panes(back, new Hoop(room.front(), room.low(), room.high(), room.half()), 0);
        to.put(Shape.Sort.BODY, "hold", skin);
        final Hoop meets = new Hoop(room.back(), 214, room.high(), room.half());
        final Hoop ends = new Hoop(tail.back() + 380, 340, 454, 92);
        final List<Mesh> hind = panes(ends, meets, 1);
        // its foot only behind where the door hangs
        hind.add(pane(ends, ends.towards(meets, (room.back() - DOOR - ends.along()) / (meets.along() - ends.along())),
                0));
        hind.addAll(List.of(new Loft(0, List.of(tip().foot(), ends.foot())).mesh(), new Loft(0, List.of(tip().side(),
                ends.side())).mesh(), new Loft(0, List.of(tip().top(), ends.top())).mesh()));
        to.put(Shape.Sort.BODY, "tail", hind);
        inside(to);
        gates(to);
    }

    private Hoop tip() {
        return new Hoop(tail.back(), 408, 452, 26);
    }

    /** All its sides from the {@code from}th on, and what closes the seams between them. */
    private List<Mesh> panes(final Hoop one, final Hoop next, final int from) {
        final List<Mesh> panes = new ArrayList<>(IntStream.range(from, Hoop.CORNERS).mapToObj(k -> pane(one, next, k))
                .toList());
        IntStream.range(0, Hoop.CORNERS).forEach(k -> panes.add(new Forms().bar(one.corner(k), next.corner(k), SKIN
                - 0.5)));
        return panes;
    }

    private Mesh pane(final Hoop one, final Hoop next, final int k) {
        return new Forms().pane(SKIN, one.corner(k), one.corner(k + 1), next.corner(k + 1), next.corner(k));
    }

    private void inside(final Shapes to) {
        final Forms forms = new Forms();
        to.put(Shape.Sort.DECK, "hold's floor", forms.box(new Vec3(-143, FLOOR - 10, room.back()), new Vec3(143, FLOOR,
                room.front() - 60)));
        final Hoop front = new Hoop(room.front() - 58, room.low(), room.high() - 4, room.half() - 3);
        to.put(Shape.Sort.CABIN, "hold's front", forms.pane(8, IntStream.range(0, Hoop.CORNERS).mapToObj(front::corner)
                .toArray(Vec3[]::new)));
        final List<Mesh> ribs = new ArrayList<>();
        for (double at = room.back() + 90; at < room.front() - 100; at += 150) {
            for (final int side : new int[] {-1, 1}) {
                ribs.add(forms.bar(new Vec3(side * (room.half() - 6), 172, at), new Vec3(side * (room.half() - 6), 344,
                        at), 7));
            }
        }
        to.put(Shape.Sort.CABIN, "hold's ribs", ribs);
        final List<Mesh> sides = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            sides.add(forms.pane(SKIN, new Vec3(side * 140, room.low() + 30, room.back()), new Vec3(side * 192, 300,
                    room.back()), new Vec3(side * 150, 330, room.back() - 330), new Vec3(side * 126, 254, room.back()
                            - 302)));
        }
        to.put(Shape.Sort.BODY, "hold's hind sides", sides);
    }

    /** Both about their hinges, shut. */
    private void gates(final Shapes to) {
        final Vec3 ramp = ramp();
        final Forms forms = new Forms();
        to.spinning(Shape.Sort.WING, "ramp", List.of(new Loft(new Rib(-RAMP, RISES - ramp.y() - 5, RISES - ramp.y() + 5,
                WIDE), new Rib(0, -11, 11, 122, 138)).mesh()), ramp, Shape.Spins.SHAFT);
        final Vec3 door = door();
        final double falls = RISES - door.y();
        to.spinning(Shape.Sort.WING, "ramp's door", List.of(forms.pane(8, new Vec3(-96, 0, 0), new Vec3(96, 0, 0), new
                Vec3(WIDE, falls, DOOR - RAMP - GAP), new Vec3(-WIDE, falls, DOOR - RAMP - GAP))), door,
                Shape.Spins.SHAFT);
    }
}
