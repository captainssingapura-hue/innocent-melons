package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Lathed;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/** How a piston's crown is made: flat, dished, or with a bowl to burn in and grooves cut in it for its rings. */
public sealed interface Crown {

    /** Its forms, the middle of its top at {@code top}, {@code up} its bore, {@code round} flat sides round. */
    List<Mesh> forms(Vec3 top, Vec3 up, int round, List<PistonFigures.Ring> rings);

    /**
     * A flat one, solid.
     *
     * @param radius how far round it is
     * @param deep   how deep
     */
    record Flat(double radius, double deep) implements Crown {
        @Override
        public List<Mesh> forms(final Vec3 top, final Vec3 up, final int round, final List<PistonFigures.Ring> rings) {
            return List.of(new Shapes(round).drum(top.minus(up.times(deep)), top, radius));
        }
    }

    /**
     * One dished, its wall going on down past the middle of it.
     *
     * @param radius how far round it is
     * @param inner  how far round its dish is, and the hollow under it
     * @param dish   how deep its dish is
     * @param thin   how far down the middle of it goes
     * @param deep   how far its wall does
     */
    record Dished(double radius, double inner, double dish, double thin, double deep) implements Crown {
        @Override
        public List<Mesh> forms(final Vec3 top, final Vec3 up, final int round, final List<PistonFigures.Ring> rings) {
            final Vec3 foot = top.minus(up.times(deep));
            final Vec3 floor = top.minus(up.times(thin));
            return List.of(new Shapes(round).drum(floor, top.minus(up.times(dish)), radius),
                    new Sleeve(foot.plus(floor).times(0.5), up, deep - thin, radius, inner, round).mesh(),
                    new Sleeve(top.minus(up.times(dish / 2)), up, dish, radius, inner, round).mesh());
        }
    }

    /**
     * One with a bowl in it, hollow under it, its rings' grooves cut in its side.
     *
     * @param radius how far round it is
     * @param bowl   the bowl
     * @param under  how far down its underside is
     * @param side   how far down its side goes
     * @param rim    how thick its side is at its foot
     * @param play   how much room a ring has in its groove: over and under it, and behind it
     */
    record Bowled(double radius, Bowl bowl, double under, double side, double rim, Spot play) implements Crown {
        @Override
        public List<Mesh> forms(final Vec3 top, final Vec3 up, final int round, final List<PistonFigures.Ring> rings) {
            final List<Spot> all = new ArrayList<>(bowl.floor());
            all.add(new Spot(0, radius));
            for (final PistonFigures.Ring ring : rings) {
                final double over = ring.down() - ring.high() / 2 - play.u();
                final double foot = ring.down() + ring.high() / 2 + play.u();
                final double in = ring.inner() - play.v();
                all.addAll(List.of(new Spot(over, radius), new Spot(over, in), new Spot(foot, in),
                        new Spot(foot, radius)));
            }
            all.addAll(List.of(new Spot(side, radius), new Spot(side, radius - rim), new Spot(under, radius - 2 * rim),
                    new Spot(under, 0.02)));
            return List.of(new Lathed(top, up.times(-1), all, round).mesh());
        }
    }
}
