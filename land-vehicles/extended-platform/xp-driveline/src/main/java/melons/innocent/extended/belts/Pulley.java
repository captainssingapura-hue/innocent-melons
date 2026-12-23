package melons.innocent.extended.belts;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.List;

/**
 * A pulley for a flat belt: a rim, a web and a hub; a lip either side of the belt where its ribs run on it, and none
 * where its back does. The grooves are not drawn.
 *
 * @param round  how far round the belt lies on it
 * @param wide   how wide its rim is
 * @param bore   how far round its bore is
 * @param lipped whether it has lips
 */
public record Pulley(double round, double wide, double bore, boolean lipped) {

    private static final int ROUND = 48;
    private static final double RIM = 0.5;
    private static final double WEB = 0.6;
    private static final double LIP = 0.4;
    private static final double LIP_WIDE = 0.2;
    private static final double HUB = 0.7;

    /** It, its middle at {@code at}, turning about {@code way}. */
    public Mesh mesh(final Vec3 at, final Vec3 way) {
        final List<Mesh> made = new ArrayList<>(List.of(
                new Sleeve(at, way, wide, round, round - RIM, ROUND).mesh(),
                new Sleeve(at, way, WEB, round - RIM, bore + HUB, ROUND).mesh(),
                new Sleeve(at, way, wide, bore + HUB, bore, ROUND).mesh()));
        if (lipped) {
            for (final int side : List.of(1, -1)) {
                made.add(new Sleeve(at.plus(way.times(side * (wide - LIP_WIDE) / 2)), way, LIP_WIDE, round + LIP, round,
                        ROUND).mesh());
            }
        }
        return new Shapes(ROUND).joined(made);
    }
}
