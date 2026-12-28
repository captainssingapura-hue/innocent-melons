package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.frame.axles.Turned;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's driven hub: as its front one is outside ({@link TruckHub}), with a longer pilot for the two wheels on it;
 * but turning on a hollow spindle, its shaft in that, and open at its end, where the shaft's flange is bolted on. In
 * centimetres, all of it from the inner wheel's middle.
 *
 * @param by    what its outside is as
 * @param bore  how far round its bore is at its bearings
 * @param cored how far round between them
 * @param inner how far round its spindle is at the inner one
 * @param outer how far round at the outer
 * @param hole  how far round the hole through that is
 */
record DriveHub(TruckHub by, double bore, double cored, double inner, double outer, double hole) {

    private static final int ROUND = 48;
    private static final double GAP = 0.05;
    /** How far beyond the wheels its pilot goes, and how far short of its end the spindle stops. */
    private static final double PAST = 0.3;
    private static final double SHORT = 2.7;

    /** How far out it ends. */
    double end() {
        return by.face() + by.wheel() + PAST;
    }

    /** It, on an inner wheel whose middle is {@code at}. */
    Mesh mesh(final Vec3 at, final Shapes shapes) {
        final double hat = by.hat();
        final List<Mesh> made = new ArrayList<>(List.of(
                turned(at, new Spot(-by.deep(), bore), new Spot(1, bore), new Spot(1.6, cored), new Spot(10, cored),
                        new Spot(10.6, bore), new Spot(end(), bore), new Spot(end(), by.pilot()),
                        new Spot(by.face(), by.pilot()), new Spot(by.face(), by.flange()),
                        new Spot(by.face() - 1.8, by.flange()), new Spot(by.face() - 3, hat + 0.3),
                        new Spot(by.seat() + 2.2, hat + 0.3), new Spot(by.seat() + 2.2, hat + 4),
                        new Spot(by.seat(), hat + 4), new Spot(by.seat(), hat - 0.1), new Spot(-by.deep(), hat - 0.1)),
                turned(at, new Spot(-3, inner + GAP), new Spot(0.5, inner + GAP), new Spot(0.5, bore + 0.1),
                        new Spot(-3, bore + 0.1)),
                turned(at, new Spot(11.5, outer + GAP), new Spot(14.5, outer + GAP), new Spot(14.5, bore + 0.1),
                        new Spot(11.5, bore + 0.1))));
        made.addAll(by.studded(at, shapes));
        return shapes.joined(made);
    }

    /** The spindle it turns on, from {@code in} inboard of the wheel's middle {@code at}, and the nut on its end. */
    Mesh spindle(final Vec3 at, final double in) {
        final double far = end() - SHORT;
        return turned(at, new Spot(-in, hole), new Spot(far, hole), new Spot(far, bore - 1.4),
                new Spot(far - 1.5, bore - 1.4), new Spot(far - 1.5, outer), new Spot(10, outer), new Spot(1.5, inner),
                new Spot(-by.deep() - 0.6, inner), new Spot(-by.deep() - 1.2, bore + 0.4), new Spot(-in, bore + 0.4));
    }

    private Mesh turned(final Vec3 at, final Spot... section) {
        return new Turned(List.of(section), at, ROUND).mesh();
    }
}
