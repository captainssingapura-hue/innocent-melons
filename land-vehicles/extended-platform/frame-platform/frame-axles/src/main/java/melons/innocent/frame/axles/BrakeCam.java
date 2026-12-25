package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What pushes a drum brake's shoes out: a cam shaped as an S on the end of a long shaft behind the axle, a roller of
 * each shoe on it; and the lever on the shaft's other end, that takes up what the linings wear and that the air
 * chamber's rod turns. In centimetres.
 *
 * @param far  how long the shaft is behind the cam's head
 * @param arm  how long the lever is
 * @param wide how wide the cam's head is
 */
record BrakeCam(double far, double arm, double wide) {

    /** How far behind the axle the shaft is, and how far round; and how far round a shoe's roller. */
    static final double BEHIND = 15.5;
    static final double SHAFT = 1.9;
    static final double ROLLER = 2.05;
    /** How far in from the shaft's end the lever's middle is; how thick its boss and its arm are, how far round. */
    static final double LEVER_IN = 1.5;
    private static final double BOSS = 2.6;
    private static final double BOSS_ROUND = 3.6;
    private static final double THICK = 1.4;
    /** The pin at its end. */
    static final double PIN = 0.63;
    /** The S: how far out it is where it is least and most, and where round it a lobe begins, in degrees. */
    private static final double LEAST = 1.5;
    private static final double MOST = 3.9;
    private static final double BEGIN = 40;
    private static final int STEPS = 36;
    private static final int ROUND = 32;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** A trailer's: its shaft 20.47 inches long, as listed for such an axle, its lever 6. */
    BrakeCam() {
        this(52, 15.24, 3.9);
    }

    /** Where a roller's middle is from the shoes', the brake off: resting on the S, over it if {@code up} is one. */
    Vec3 roller(final int up) {
        double high = 0;
        for (final Spot at : outline()) {
            if (Math.abs(at.u()) < ROLLER) {
                high = Math.max(high, at.v() + Math.sqrt(ROLLER * ROLLER - at.u() * at.u()));
            }
        }
        return new Vec3(0, up * (high + 0.02), -BEHIND);
    }

    /** The cam and its shaft, the shoes' middle {@code at}. */
    Mesh mesh(final Vec3 at) {
        final Vec3 head = at.minus(AHEAD.times(BEHIND));
        final Shapes shapes = new Shapes(ROUND);
        return shapes.joined(List.of(new Plate(outline(), List.of(), head, AHEAD, UP, wide).mesh(),
                shapes.drum(end(at), head, SHAFT)));
    }

    /** The shaft's inner end, and the middle of the lever on it; and the pin at that one's end. */
    Vec3 end(final Vec3 at) {
        return at.minus(AHEAD.times(BEHIND)).minus(ACROSS.times(wide / 2 + far));
    }

    Vec3 lever(final Vec3 at) {
        return end(at).plus(ACROSS.times(LEVER_IN));
    }

    Vec3 pin(final Vec3 at) {
        return lever(at).plus(UP.times(arm));
    }

    /** The lever, straight up. */
    Mesh levered(final Vec3 at) {
        final Vec3 middle = lever(at);
        final List<Spot> drawn = List.of(new Spot(-2.4, 2.4), new Spot(2.4, 2.4), new Spot(1.4, arm + 0.6),
                new Spot(0.6, arm + 1.4), new Spot(-0.6, arm + 1.4), new Spot(-1.4, arm + 0.6));
        return new Shapes(ROUND).joined(List.of(new Sleeve(middle, ACROSS, BOSS, BOSS_ROUND, SHAFT + 0.02, ROUND)
                .mesh(), new Plate(drawn, List.of(new Outlines(16).circle(new Spot(0, arm), PIN + 0.03)), middle,
                AHEAD, UP, THICK).mesh()));
    }

    /** The S, a half turn of it like the other. */
    private List<Spot> outline() {
        final List<Spot> all = new ArrayList<>();
        for (int half = 0; half < 2; half++) {
            for (int k = 0; k <= STEPS; k++) {
                final double turn = Math.toRadians(BEGIN + 180 * half + 180.0 * k / STEPS);
                final double out = LEAST + (MOST - LEAST) * k / STEPS;
                all.add(new Spot(out * Math.cos(turn), out * Math.sin(turn)));
            }
        }
        return all;
    }
}
