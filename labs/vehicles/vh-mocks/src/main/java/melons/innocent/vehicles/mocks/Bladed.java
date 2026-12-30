package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Fan;

/**
 * A helicopter's rotor, in centimetres: straight blades as wide from root to tip, but for the tip, which is swept back;
 * a cuff on each; and the hub that holds them. It is drawn as it stands and turns, square to its shaft.
 *
 * @param fan    it
 * @param called what it is called
 * @param from   how far round from straight ahead the first of its blades stands, in radians
 */
record Bladed(Fan fan, String called, double from) {

    private static final double CM = 100;
    /** Where along it a blade begins, and where its tip does. */
    private static final double ROOT = 0.13;
    private static final double TIP = 0.93;
    /** How thick a blade is, for how wide it is; how high its tip is over its root as it carries; how it is set. */
    private static final double THICK = 0.1;
    private static final double CONES = 0.03;
    private static final double SET = 0.12;

    /** One standing a quarter past straight ahead, so that none of four hides the mast from there. */
    Bladed(final Fan fan, final String called) {
        this(fan, called, Math.PI / 4);
    }

    void drawn(final Shapes to) {
        final Vec3 up = new Vec3(fan.faces().across(), fan.faces().up(), fan.faces().along()).unit();
        final Vec3 ahead = new Vec3(0, 0, 1).minus(up.times(up.z())).unit();
        final Vec3 aside = up.cross(ahead).unit();
        final List<Mesh> blades = new ArrayList<>();
        final List<Mesh> metal = new ArrayList<>();
        for (int k = 0; k < fan.blades(); k++) {
            final double round = from + 2 * Math.PI * k / fan.blades();
            final Vec3 out = ahead.times(Math.cos(round)).plus(aside.times(Math.sin(round))).plus(up.times(CONES))
                    .unit();
            final Vec3 on = up.cross(out).unit().times(fan.way());
            blade(up, out, on.plus(up.times(SET)).unit(), blades, metal);
        }
        final double hub = 0.045 * fan.reach() * CM;
        metal.add(new Forms().bar(up.times(-0.5 * hub), up.times(0.6 * hub), 1.5 * hub));
        final Vec3 at = new Vec3(fan.at().across(), fan.at().up(), fan.at().along()).times(CM);
        to.spinning(Shape.Sort.TYRE, called, blades, at, Shape.Spins.SHAFT);
        to.spinning(Shape.Sort.METAL, called + "'s hub", metal, at, Shape.Spins.SHAFT);
    }

    /** One, reaching {@code out}, its edge that goes first toward {@code on}. */
    private void blade(final Vec3 up, final Vec3 out, final Vec3 on, final List<Mesh> blades, final List<Mesh> metal) {
        final Forms forms = new Forms();
        final double reach = fan.reach() * CM;
        final double wide = fan.blade() * CM / fan.blades();
        final Vec3 first = on.times(0.3 * wide);
        final Vec3 last = on.times(-0.7 * wide);
        final Vec3 root = out.times(ROOT * reach);
        final Vec3 bend = out.times(TIP * reach);
        final Vec3 tip = out.times(reach).minus(on.times(0.35 * wide));
        blades.add(forms.pane(THICK * wide, root.plus(first), bend.plus(first), bend.plus(last), root.plus(last)));
        blades.add(forms.pane(0.8 * THICK * wide, bend.plus(first), tip.plus(first.times(0.8)), tip.plus(last.times(
                0.9)), bend.plus(last)));
        metal.add(forms.bar(out.times(0.02 * reach), out.times((ROOT + 0.02) * reach), 0.45 * wide, 0.3 * wide));
        // what turns it up, from under it at the edge that goes first
        metal.add(forms.bar(out.times(0.07 * reach).plus(on.times(0.5 * wide)), out.times(0.05 * reach).plus(on.times(
                0.4 * wide)).minus(up.times(0.03 * reach)), 0.08 * wide));
    }
}
