package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Fan;

import java.util.ArrayList;
import java.util.List;

/**
 * One rotor of an aircraft that has several, in its hoop, in centimetres: the hoop, round at its lip, which guides the
 * air in; the motor in the middle of it, finned, on the arm that comes from the frame and two stays more; and the
 * blades.
 *
 * @param fan    it
 * @param hoop   the room its hoop has
 * @param number which of them it is, from one
 */
record Hooped(Fan fan, Room hoop, int number) {

    private static final double CM = 100;
    /** How far apart its blades and its hoop are. */
    private static final double CLEAR = 1.6;
    private static final int FINS = 4;

    /** It in {@code to}, its arm from {@code from}. */
    void drawn(final Vec3 from, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 hub = new Vec3(fan.at().across(), fan.at().up(), fan.at().along()).times(CM);
        to.put(Shape.Sort.WING, "hoop " + number, forms.moved(ring(hub.y()), hub));
        final double low = hoop.low() + 3;
        final Vec3 foot = new Vec3(hub.x(), low, hub.z());
        final Vec3 in = new Vec3(from.x() - hub.x(), 0, from.z() - hub.z()).unit();
        final Vec3 edge = foot.plus(in.times(hoop.half() - 1));
        final Vec3 aside = new Vec3(in.z(), 0, -in.x());
        final List<Mesh> arm = new ArrayList<>(List.of(forms.bar(from, edge, 9, 5.4), forms.bar(edge, foot, 5, 5)));
        for (final int side : new int[] {-1, 1}) {
            // the other two of three, evenly round
            final Vec3 out = in.times(-0.5).plus(aside.times(side * Math.sqrt(0.75)));
            arm.add(forms.bar(foot.plus(out.times(7)), foot.plus(out.times(hoop.half() - 1)), 2.6, 4.4));
        }
        to.put(Shape.Sort.UNDER, "arm " + number, arm);
        // what its motor is fed through
        to.put(Shape.Sort.HITCH, "cable " + number, forms.bar(from.plus(new Vec3(0, 3.6, 0)), foot.plus(in.times(9))
                .plus(new Vec3(0, 3.2, 0)), 1.6));
        motor(hub, to);
        blades(hub, to);
    }

    /** About the way up, its middle at the rotor's. */
    private Mesh ring(final double hub) {
        final double in = fan.reach() * CM + CLEAR;
        final double out = hoop.half();
        final double low = hoop.low() - hub;
        final double high = hoop.high() - hub;
        return new Turned(Turned.About.UP, new double[] {in + 0.6, low}, new double[] {out - 1, low}, new double[] {out,
            low + 3}, new double[] {out, high - 5}, new double[] {out - 0.2, high - 2}, new double[] {out - 1.2, high},
                new double[] {in + 1.2, high}, new double[] {in + 0.4, high - 1.2}, new double[] {in, high - 5},
                new double[] {in, low + 3}, new double[] {in + 0.6, low}).mesh();
    }

    private void motor(final Vec3 hub, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> metal = new ArrayList<>();
        metal.add(forms.moved(new Turned(Turned.About.UP, new double[] {0, -13}, new double[] {4, -13}, new double[] {8,
            -10}, new double[] {8, -2.2}, new double[] {0, -2.2}).mesh(), hub));
        for (int fin = 0; fin < FINS; fin++) {
            metal.add(forms.moved(new Turned(Turned.About.UP, 10, 0.8).mesh(), hub.plus(new Vec3(0, -9.2 + 2 * fin,
                    0))));
        }
        to.put(Shape.Sort.METAL, "motor " + number, metal);
    }

    /** Its blades, drawn about their hub, about which they turn, and the cap over that. */
    private void blades(final Vec3 hub, final Shapes to) {
        final Blade blade = new Blade(fan.reach() * CM, fan.blade() * CM / fan.blades(), fan.pitch(), fan.way());
        final List<Mesh> all = new ArrayList<>();
        for (int k = 0; k < fan.blades(); k++) {
            all.add(blade.mesh(2 * Math.PI * k / fan.blades()));
        }
        all.add(new Turned(Turned.About.UP, new double[] {0, -2}, new double[] {9.5, -2}, new double[] {9.5, 2.4},
                new double[] {7.6, 5}, new double[] {4, 7}, new double[] {0, 7.6}).mesh());
        to.spinning(Shape.Sort.ROTOR, "rotor " + number, all, hub, Shape.Spins.FAN);
    }
}
