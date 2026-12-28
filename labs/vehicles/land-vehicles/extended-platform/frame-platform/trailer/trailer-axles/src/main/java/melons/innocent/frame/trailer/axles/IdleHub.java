package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.TruckHub;
import melons.innocent.frame.axles.Turned;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A hub that nothing drives, for twin wheels, iron, turning on two bearings: its flange with the studs that a brake's
 * drum and the two wheels are bolted on by, a step the drum is centred on and a longer one for the wheels, and a cap
 * that keeps its oil in. And the spindle in it, hollow. In centimetres, all of it from the inner wheel's middle. Its
 * bearings' bores are as listed for a trailer's; how far apart they are and its castings' shape chosen.
 *
 * @param by its flange, its studs and what its wheels are centred on, and how thick what is bolted on it is
 * @param drum how far out the drum's face is, which the inner wheel is bolted to
 * @param step how far round what the drum is centred on is
 */
record IdleHub(TruckHub by, double drum, double step) {

    private static final int ROUND = 48;
    private static final double GAP = 0.05;
    /** Where it begins and ends. */
    private static final double FROM = -3.5;
    private static final double END = 21;
    /** Its bearings: where each begins, how long it is, how far round inside, and outside. */
    private static final double INNER_AT = 0;
    private static final double INNER_LONG = 4.1;
    private static final double INNER = 4.498;
    private static final double INNER_OUT = 7.35;
    private static final double OUTER_AT = 16.9;
    private static final double OUTER_LONG = 3.4;
    private static final double OUTER = 3.334;
    private static final double OUTER_OUT = 6.11;

    /** It, on an inner wheel whose middle is {@code at}. */
    Mesh mesh(final Vec3 at, final Shapes shapes) {
        final double face = by.face();
        final double flange = by.flange();
        final List<Mesh> made = new ArrayList<>(List.of(
                turned(at, new Spot(FROM, INNER_OUT), new Spot(4.2, INNER_OUT), new Spot(4.2, 6.9), new Spot(14.5, 6.9),
                        new Spot(15.5, 5.6), new Spot(OUTER_AT - 0.1, 5.6), new Spot(OUTER_AT - 0.1, OUTER_OUT),
                        new Spot(END, OUTER_OUT), new Spot(END, by.pilot()), new Spot(drum, by.pilot()),
                        new Spot(drum, step), new Spot(face, step), new Spot(face, flange),
                        new Spot(face - 1.9, flange), new Spot(face - 2.9, 12.4), new Spot(8, 9.4),
                        new Spot(FROM, 9.1)),
                bearing(at, INNER_AT, INNER_LONG, INNER, INNER_OUT),
                bearing(at, OUTER_AT, OUTER_LONG, OUTER, OUTER_OUT),
                turned(at, new Spot(END - 0.1, 6.2), new Spot(END + 4.6, 6.2), new Spot(END + 4.6, 0),
                        new Spot(END + 5.6, 0), new Spot(END + 5.6, 6.8), new Spot(END + 5, 7.6),
                        new Spot(END - 0.1, 7.6))));
        made.addAll(by.studded(at, shapes));
        return shapes.joined(made);
    }

    /** A bearing, all of it as one ring. */
    private Mesh bearing(final Vec3 at, final double from, final double wide, final double in, final double out) {
        return turned(at, new Spot(from, in + GAP), new Spot(from + wide, in + GAP), new Spot(from + wide, out + 0.05),
                new Spot(from, out + 0.05));
    }

    /**
     * The spindle it turns on, from the end of an axle's tube, {@code in} inboard of the wheel's middle {@code at}, as
     * far round as that is and {@code bored} as wide; and the nut on its end.
     */
    Mesh spindle(final Vec3 at, final double in, final double tube, final double bored) {
        final double end = OUTER_AT + OUTER_LONG;
        return turned(at, new Spot(-in, bored), new Spot(-6.5, bored), new Spot(-4.2, 2), new Spot(end + 2, 2),
                new Spot(end + 2, 4.6), new Spot(end + 0.2, 4.6), new Spot(end + 0.2, OUTER),
                new Spot(OUTER_AT - 0.5, OUTER), new Spot(OUTER_AT - 1.5, INNER - 0.4),
                new Spot(INNER_AT + INNER_LONG + 0.2, INNER - 0.4), new Spot(INNER_AT + INNER_LONG + 0.2, INNER),
                new Spot(INNER_AT - 0.2, INNER), new Spot(INNER_AT - 0.2, 5.4), new Spot(FROM - 0.4, 5.4),
                new Spot(FROM - 1.1, tube), new Spot(-in, tube));
    }

    private Mesh turned(final Vec3 at, final Spot... section) {
        return new Turned(List.of(section), at, ROUND).mesh();
    }
}
