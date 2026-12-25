package melons.innocent.extended.belts;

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
 * A pulley for a flat belt: a rim, a web with holes round it where there is room, and a hub; a lip either side of the
 * belt where its ribs run on it, and none where its back does. The grooves are not drawn.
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

    /** The holes in its web: how many, how much of the web's width each is; and how wide a web has none. */
    private static final int HOLES = 6;
    private static final double HOLE = 0.62;
    private static final double NARROW = 1;
    /** The largest a hole is of how far out its middle is: half, and it would meet the next. */
    private static final double APART = 0.47;

    /** It, its middle at {@code at}, turning about {@code way}. */
    public Mesh mesh(final Vec3 at, final Vec3 way) {
        final List<Mesh> made = new ArrayList<>(List.of(
                new Sleeve(at, way, wide, round, round - RIM, ROUND).mesh(),
                web(at, way.unit()),
                new Sleeve(at, way, wide, bore + HUB, bore, ROUND).mesh()));
        if (lipped) {
            for (final int side : List.of(1, -1)) {
                made.add(new Sleeve(at.plus(way.times(side * (wide - LIP_WIDE) / 2)), way, LIP_WIDE, round + LIP, round,
                        ROUND).mesh());
            }
        }
        return new Shapes(ROUND).joined(made);
    }

    /** What joins its rim and its hub, thinner than both. */
    private Mesh web(final Vec3 at, final Vec3 way) {
        final Outlines outlines = new Outlines(ROUND);
        final double out = round - RIM;
        final double in = bore + HUB;
        final double hole = Math.min(HOLE * (out - in) / 2, APART * (out + in) / 2);
        final List<List<Spot>> holes = new ArrayList<>(List.of(outlines.circle(new Spot(0, 0), in)));
        for (int k = 0; k < (out - in > NARROW ? HOLES : 0); k++) {
            final double turn = 2 * Math.PI * k / HOLES;
            holes.add(outlines.circle(new Spot(Math.cos(turn) * (out + in) / 2, Math.sin(turn) * (out + in) / 2),
                    hole));
        }
        final Vec3 across = way.cross(Math.abs(way.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).unit();
        return new Plate(outlines.circle(new Spot(0, 0), out), holes, at, across, way.cross(across), WEB).mesh();
    }
}
