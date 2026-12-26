package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * One of the two jaws that shut round the trailer's pin, said as the right one: it turns on a pin of its own down from
 * the deck, half the trailer's pin's neck in it, a tail behind that the pin pushes open as it comes in, and an arm out
 * that the yoke holds. Shaped after its maker's picture.
 *
 * @param at    the middle of the fifth wheel's top, where the trailer's pin is
 * @param holds the trailer's pin
 */
record LockJaw(Vec3 at, TrailerPin holds) {

    /** Where the pin it turns on is, out and ahead of the trailer's; and how far round that is. */
    static final Spot PIN = new Spot(7, 4.6);
    static final double ROUND = 1.85;
    /** Its outline but for what the trailer's pin is in, from there round by its tail and its arm to its front. */
    private static final List<Spot> OUTLINE = List.of(new Spot(0.6, -4.4), new Spot(2.9, -8.3), new Spot(4.7, -8.6),
            new Spot(5.4, -6.6), new Spot(10, -6.2), new Spot(10, -3.8), new Spot(6.6, -2.4), new Spot(7.4, 1.2),
            new Spot(9, 2.6), new Spot(9.7, 4.6), new Spot(9, 6.5), new Spot(7, 7.3), new Spot(5, 6.5),
            new Spot(3.6, 5.4), new Spot(0.6, 5.2));
    /** Half the slit between the two of them, and how far off the neck they are. */
    private static final double SLIT = 0.1;
    private static final double OFF = 0.05;
    /** How far down the pin it turns on begins, and how far under the jaw it ends. */
    private static final double SUNK = 0.15;
    private static final double PAST = 0.5;
    private static final int POINTS = 40;

    /** It and the pin it turns on, each a closed form. */
    List<Mesh> meshes() {
        final Vec3 pin = at.plus(new Vec3(PIN.u(), 0, PIN.v()));
        final double middle = (holds.from() + holds.to()) / 2;
        final double thick = holds.to() - holds.from() - 4 * OFF;
        return List.of(new Plate(outline(), List.of(new Outlines(POINTS).circle(PIN, ROUND + OFF)),
                at.minus(FifthWheel.UP.times(middle)), FifthWheel.RIGHT, FifthWheel.AHEAD, thick).mesh(),
                new Shapes(POINTS).drum(pin.minus(FifthWheel.UP.times(SUNK)),
                        pin.minus(FifthWheel.UP.times(holds.to() + PAST)), ROUND));
    }

    /** Where the pin it turns on goes through the deck. */
    Vec3 turns() {
        return at.plus(new Vec3(PIN.u(), 0, PIN.v()));
    }

    private List<Spot> outline() {
        final double round = holds.neck() + OFF;
        final double end = Math.acos(SLIT / round);
        final List<Spot> all = new ArrayList<>(OUTLINE);
        all.add(new Spot(SLIT, 4.8));
        for (int k = 0; k <= POINTS / 2; k++) {
            final double angle = end - 2 * end * k / (POINTS / 2.0);
            all.add(new Spot(round * Math.cos(angle), round * Math.sin(angle)));
        }
        all.add(new Spot(SLIT, -3.9));
        return all;
    }
}
