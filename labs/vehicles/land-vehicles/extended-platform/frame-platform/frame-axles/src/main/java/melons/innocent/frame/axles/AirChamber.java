package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.List;

/**
 * A round chamber the air pushes in to work a brake. In centimetres.
 *
 * @param round how far round it is
 * @param deep  how deep
 */
public record AirChamber(double round, double deep) {

    private static final int ROUND = 48;
    /** How thick its sheet is. */
    private static final double SHEET = 0.35;

    /** It, from {@code at} in: two dished halves and the ring that clamps them, and where the air comes in. */
    public Mesh mesh(final Vec3 at, final Shapes shapes) {
        final double full = round - 0.6;
        final double half = -deep / 2;
        final double in = full - SHEET;
        return shapes.joined(List.of(new Turned(List.of(new Spot(-SHEET, 0), new Spot(0, 0), new Spot(0, full * 0.6),
                        new Spot(-1.6, full * 0.92), new Spot(half + 0.9, full), new Spot(half + 0.9, round),
                        new Spot(half - 0.9, round), new Spot(half - 0.9, full), new Spot(-deep + 1.6, full * 0.92),
                        new Spot(-deep, full * 0.6), new Spot(-deep, 0), new Spot(-deep + SHEET, 0),
                        new Spot(-deep + SHEET, in * 0.6), new Spot(-deep + 1.6 + SHEET, in * 0.92),
                        new Spot(half - 0.9, in), new Spot(half + 0.9, in), new Spot(-1.6 - SHEET, in * 0.92),
                        new Spot(-SHEET, in * 0.6)), at, ROUND).mesh(),
                shapes.drum(at.plus(new Vec3(-deep - 1.6, 0, 0)), at.plus(new Vec3(-deep + 0.3, 0, 0)), 1.1)));
    }
}
