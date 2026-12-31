package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.core.vehicles.Fan;

/**
 * A propeller that pulls ahead, in centimetres: its blades set steeply at their roots and flatter to their tips, and
 * the cone over its hub.
 *
 * @param fan    it
 * @param called what it is called
 * @param cone   how wide the cone is at its hind end, to either side
 * @param reach  and how far ahead of the hub it goes
 */
record Propelling(Fan fan, String called, double cone, double reach) {

    private static final double CM = 100;
    private static final double THICK = 0.09;

    /**
     * Where a blade is cut across.
     *
     * @param out  how far out, of all it reaches
     * @param set  how it is set there, in radians from lying across the way it goes
     * @param wide how wide it is there, of its widest
     */
    private record Cut(double out, double set, double wide) {
    }

    void drawn(final Shapes to) {
        final List<Mesh> blades = new ArrayList<>();
        for (int k = 0; k < fan.blades(); k++) {
            blade(2 * Math.PI * k / fan.blades(), blades);
        }
        final Vec3 at = new Vec3(fan.at().across(), fan.at().up(), fan.at().along()).times(CM);
        to.spinning(Shape.Sort.TYRE, called + "'s blades, a rotor of its own", blades, at, Shape.Spins.SHAFT);
        to.spinning(Shape.Sort.METAL, called + "'s cone", List.of(new Turned(Turned.About.ALONG, new double[] {0,
            -0.35 * reach}, new double[] {cone, -0.35 * reach}, new double[] {0.85 * cone, 0.3 * reach}, new double[] {
                0.5 * cone, 0.75 * reach}, new double[] {0, reach}).mesh()), at, Shape.Spins.SHAFT);
    }

    private void blade(final double round, final List<Mesh> blades) {
        final Vec3 out = new Vec3(Math.sin(round), Math.cos(round), 0);
        // the way it goes round, and ahead with that
        final Vec3 on = new Vec3(-Math.cos(round), Math.sin(round), 0).times(fan.way());
        final double wide = 1.25 * fan.blade() * CM / fan.blades();
        final List<List<Vec3>> cuts = new ArrayList<>();
        for (final Cut cut : List.of(new Cut(0.14, 1, 0.55), new Cut(0.55, 0.62, 1), new Cut(1, 0.38, 0.6))) {
            final Vec3 edge = on.times(Math.cos(cut.set())).plus(new Vec3(0, 0, Math.sin(cut.set())));
            final Vec3 half = edge.times(cut.wide() * wide / 2);
            final Vec3 over = out.cross(edge).times(THICK * cut.wide() * wide / 2);
            final Vec3 middle = out.times(cut.out() * fan.reach() * CM);
            cuts.add(List.of(middle.plus(half), middle.plus(over), middle.minus(half), middle.minus(over)));
        }
        blades.add(new Slab(cuts.get(0), cuts.get(1)).mesh());
        blades.add(new Slab(cuts.get(1), cuts.get(2)).mesh());
    }
}
