package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A steering wheel's forms: its rim; its spokes, flat under the pad and rising from there to the rim, on their hub; and
 * the pad.
 *
 * @param lines what it is a part of
 * @param thick how thick its spokes are
 */
record WheelMade(SteeringLines lines, double thick) {

    private static final int ROUND = 24;
    private static final double HAIR = 0.02;
    /** How far from the middle a spoke begins; how far clear of the pad it begins to rise. */
    private static final double FROM = 2;
    private static final double CLEAR = 0.3;
    /** The pad: how much of its height it is at, by how far out it goes there, both to one. */
    private static final List<Spot> PADDED = List.of(new Spot(0, 1), new Spot(0.4, 1), new Spot(0.8, 0.86),
            new Spot(1, 0.55));

    Mesh rim() {
        return new Lathed(lines.at(0, 0, 0), down(), new Outlines(ROUND).circle(new Spot(0,
                is().round() - is().grip()), is().grip()), 4 * ROUND).mesh();
    }

    /** They, and the hub under them. */
    Mesh spokes() {
        final double hub = is().hub().to() - thick / 2;
        final List<Mesh> all = new ArrayList<>(List.of(new Sleeve(lines.at(0, is().dish() + thick / 2 + hub / 2, 0),
                down(), hub, is().hub().round(), lines.column().shaft().round() + HAIR, ROUND).mesh()));
        is().spokes().turns().forEach(turn -> all.addAll(spoke(Math.toRadians(turn))));
        return new Blocks().joined(all);
    }

    /** One going {@code way}: flat, or flat as far as the pad reaches, and up to the rim from there. */
    private List<Mesh> spoke(final double way) {
        final Vec3 along = lines.at(Math.cos(way), 0, Math.sin(way)).minus(lines.at(0, 0, 0));
        final Vec3 hub = lines.at(0, is().dish(), 0);
        if (is().dish() == 0) {
            return List.of(bar(hub, along, FROM, is().inner(), 0));
        }
        final double bend = padded(way) + CLEAR;
        final double rise = Math.atan2(is().dish(), is().inner() - bend);
        return List.of(flat(hub, along, bend), bar(hub.plus(along.times(bend)), along, bend, is().inner(), rise));
    }

    private Mesh flat(final Vec3 hub, final Vec3 along, final double to) {
        final double in = wide(FROM) / 2;
        final double out = wide(to) / 2;
        return new Plate(List.of(new Spot(FROM, -in), new Spot(to, -out), new Spot(to, out), new Spot(FROM, in)),
                List.of(), hub, along, down().cross(along), thick).mesh();
    }

    /**
     * A bar to the rim, its end as round as that is inside: from {@code foot}, {@code from} off the middle, or from
     * the middle itself where it is flat; {@code rise} up toward the driver.
     */
    private Mesh bar(final Vec3 foot, final Vec3 along, final double from, final double to, final double rise) {
        final double nought = rise == 0 ? 0 : from;
        final double in = wide(from) / 2;
        final double out = wide(to) / 2;
        final List<Spot> drawn = new ArrayList<>(List.of(new Spot((from - nought) / Math.cos(rise), -in)));
        for (int k = -2; k <= 2; k++) {
            final double off = out * k / 2;
            drawn.add(new Spot((Math.sqrt(to * to - off * off) - nought) / Math.cos(rise)
                    - thick / 2 * Math.tan(rise), off));
        }
        drawn.add(new Spot((from - nought) / Math.cos(rise), in));
        final Vec3 up = along.times(Math.cos(rise)).minus(down().times(Math.sin(rise)));
        return new Plate(drawn, List.of(), foot, up, down().cross(along), thick).mesh();
    }

    /** How wide a spoke is, so far off the middle. */
    private double wide(final double off) {
        final WheelLines.Spokes s = is().spokes();
        return s.in() + (s.out() - s.in()) * (off - FROM) / (is().inner() - FROM);
    }

    /** How far out the pad goes, {@code way}, across all of a spoke's width. */
    private double padded(final double way) {
        final double half = Math.max(is().spokes().in(), is().spokes().out()) / 2;
        double most = 0;
        for (double off = -half; off <= half; off += half / 4) {
            double out = 0;
            while (within(out * Math.cos(way) - off * Math.sin(way), out * Math.sin(way) + off * Math.cos(way))) {
                out += 0.1;
            }
            most = Math.max(most, out);
        }
        return most;
    }

    private boolean within(final double across, final double up) {
        final WheelLines.Pad pad = is().pad();
        final double beside = Math.max(0, Math.abs(across) - pad.wide() + pad.corner());
        final double over = Math.max(0, Math.abs(up) - pad.high() + pad.corner());
        return Math.hypot(beside, over) < pad.corner();
    }

    /** Flat where it is on the spokes, and round over that. */
    Mesh pad() {
        final double foot = is().dish() - thick / 2;
        final List<List<Vec3>> rings = PADDED.stream().map(p -> outline().stream().map(s -> lines.at(p.v() * s.u(),
                foot - p.u() * is().pad().thick(), p.v() * s.v())).toList()).toList();
        return new Shapes(ROUND).lofted(rings, lines.at(0, foot - is().pad().thick() / 3, 0));
    }

    /** Round the pad: a round one drawn apart at its corners. */
    private List<Spot> outline() {
        final WheelLines.Pad pad = is().pad();
        return new Outlines(2 * ROUND).circle(new Spot(0, 0), pad.corner()).stream().map(s -> new Spot(
                s.u() + (s.u() >= 0 ? 1 : -1) * (pad.wide() - pad.corner()),
                s.v() + (s.v() >= 0 ? 1 : -1) * (pad.high() - pad.corner()))).toList();
    }

    private WheelLines is() {
        return lines.wheel();
    }

    /** Down the shaft. */
    private Vec3 down() {
        return lines.at(0, 1, 0).minus(lines.at(0, 0, 0));
    }
}
