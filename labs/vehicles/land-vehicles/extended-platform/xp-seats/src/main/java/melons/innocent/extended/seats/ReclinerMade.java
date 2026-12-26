package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What a car seat's back turns on: a disc on either side between the back's frame and an ear up from the pan, a rod
 * from one to the other through that frame, and a knob outside the outer ear.
 *
 * @param seat  the seat, its back as it leans
 * @param turn  what that turns about
 * @param walls how thick its sheet is
 */
record ReclinerMade(SeatLines seat, CarSeatLines.Turn turn, SeatWalls walls) {

    private static final int ROUND = 32;
    private static final double HAIR = 0.1;
    /** The rod's radius, a disc's and how thick it is, the knob's and how far out it stands. */
    private static final double ROD = 0.6;
    private static final double DISC = 3.5;
    private static final double THICK = 1.2;
    private static final double KNOB = 3;
    private static final double OUTER = 2.2;
    /** How far round the pin an ear goes, and how far ahead of the cushion's back end its foot does. */
    private static final double EAR = 4.3;
    private static final double FOOT = -1;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** How far off the seat's middle the pan's sides are, that the ears stand on. */
    double half() {
        return ear() + walls.of(new SeatParts.SeatPan());
    }

    /** One side of the back's frame, up along it and ahead: deepest where it turns, narrower on up to the shoulder. */
    List<Spot> side() {
        final double top = seat.back().from() - 2;
        return List.of(new Spot(-4.5, 0), new Spot(top, 0), new Spot(top, 1.2), new Spot(16, 4), new Spot(3, 6.5),
                new Spot(-4.5, 6.5));
    }

    /** The hole in that for the rod. */
    List<Spot> hole() {
        return new Outlines(ROUND).circle(new Spot(turn.up(), turn.ahead()), ROD + HAIR);
    }

    /** {@code sheet} with the two ears on. */
    Mesh pan(final Mesh sheet) {
        final double thick = walls.of(new SeatParts.SeatPan());
        final Vec3 pin = pin();
        final Vec3 back = seat.cushioned(-CarSeatMade.BEHIND, 0);
        final Vec3 front = seat.cushioned(FOOT, 0);
        final List<Spot> ear = new ArrayList<>(List.of(new Spot(back.z(), back.y()), new Spot(front.z(), front.y())));
        for (int k = 0; k <= ROUND / 2; k++) {
            final double a = 2 * Math.PI * k / ROUND;
            ear.add(new Spot(pin.z() + EAR * Math.cos(a), pin.y() + EAR * Math.sin(a)));
        }
        final List<List<Spot>> holes = List.of(new Outlines(ROUND).circle(new Spot(pin.z(), pin.y()), ROD + HAIR));
        final double off = ear() + thick / 2;
        return new Blocks().joined(List.of(sheet,
                new Plate(ear, holes, new Vec3(pin.x() - off, 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(ear, holes, new Vec3(pin.x() + off, 0, 0), AHEAD, UP, thick).mesh()));
    }

    /** The rod, its discs and its knob. */
    Mesh mesh() {
        final double in = disc();
        final double out = in + THICK;
        final double knob = half() + HAIR;
        return new Blocks().joined(List.of(drum(-out, -in, DISC), drum(-in, in, ROD), drum(in, out, DISC),
                drum(out, knob, ROD), drum(knob, knob + OUTER, KNOB)));
    }

    /** Where it is bolted to the outer ear, and where the back's frame turns on it. */
    Vec3 bolted() {
        return pin().plus(OUT.times(ear())).plus(UP.times(DISC / 2));
    }

    Vec3 turned() {
        return pin().plus(OUT.times(disc())).plus(UP.times(DISC / 2));
    }

    private Mesh drum(final double from, final double to, final double radius) {
        return new Shapes(ROUND).drum(pin().plus(OUT.times(from)), pin().plus(OUT.times(to)), radius);
    }

    /** How far off the middle the discs' inner faces are, and the ears'. */
    private double disc() {
        return seat.back().wide() / 2 + walls.of(new SeatParts.SeatBackFrame()) + HAIR;
    }

    private double ear() {
        return disc() + THICK + HAIR;
    }

    private Vec3 pin() {
        return seat.leant(turn.up(), turn.ahead());
    }
}
