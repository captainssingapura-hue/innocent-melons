package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * What a mock rolls on: its tyres, each a ring where the sheet has a wheel; the wheels in them, their spokes showing
 * how far they have turned; and what goes across between them, where that is seen.
 *
 * @param on what the sheet has it carried by
 */
record Rolling(Carried.OnWheels on) {

    private static final double CM = 100;
    private static final int SPOKES = 5;
    /** How big the wheel in a tyre is, for that. */
    private static final double RIM = 0.62;
    /** How far from its tyre an arch or a mudguard is, for the tyre's own radius. */
    private static final double CLEAR = 1.14;
    private static final double HITCH = 12;

    Rolling(final Sheet sheet) {
        this((Carried.OnWheels) sheet.carried());
    }

    /** How far ahead {@code axle} is; the hindmost, of less than nothing. */
    double along(final int axle) {
        return -its(axle).behind() * CM;
    }

    double radius(final int axle) {
        return its(axle).tyre().radius() * CM;
    }

    double wide(final int axle) {
        return its(axle).tyre().width() * CM;
    }

    /** How far to the right the middle of the outermost wheel of {@code axle} is. */
    double out(final int axle) {
        return its(axle).across().getLast() * CM;
    }

    /** How far to the right the innermost side of its right wheels is. */
    double in(final int axle) {
        return its(axle).across().stream().filter(across -> across > 0).mapToDouble(across -> across * CM).min()
                .orElse(0) - wide(axle) / 2;
    }

    private Axle its(final int axle) {
        return on.axles().get(axle < 0 ? on.axles().size() + axle : axle);
    }

    /** The arches a body needs to be clear of its wheels. */
    List<Shell.Arch> arches() {
        return on.axles().stream().map(axle -> new Shell.Arch(-axle.behind() * CM, axle.tyre().radius() * CM,
                axle.tyre().radius() * CM * CLEAR)).toList();
    }

    void drawn(final Shapes to) {
        final Forms forms = new Forms();
        for (int axle = 0; axle < on.axles().size(); axle++) {
            final Axle its = on.axles().get(axle);
            for (int wheel = 0; wheel < its.across().size(); wheel++) {
                final String name = "wheel " + (wheel + 1) + " of axle " + (axle + 1);
                final Vec3 middle = new Vec3(its.across().get(wheel) * CM, radius(axle), along(axle));
                final Shape.Turns turns = new Shape.Turns(radius(axle), its.lock() > 0);
                to.turning(Shape.Sort.TYRE, "tyre of " + name, tyre(radius(axle), wide(axle) / 2), middle, turns);
                to.turning(Shape.Sort.WHEEL, name, wheel(radius(axle) * RIM, wide(axle) / 2), middle, turns);
            }
        }
        for (final Hitch hitch : on.hitches()) {
            if (hitch.draws() && hitch.sort() == Hitch.Sort.EYE) {
                to.put(Shape.Sort.UNDER, "drawbar", forms.bar(new Vec3(0, hitch.up() * CM, -hitch.behind() * CM),
                        new Vec3(0, hitch.up() * CM, 80 - hitch.behind() * CM), 9, 4));
            }
            if (hitch.draws() && hitch.sort() == Hitch.Sort.PLATE) {
                // slit from behind for the pin, and lying back a little with nothing on it
                final double top = hitch.up() * CM;
                final double at = -hitch.behind() * CM;
                final Mesh[] halves = new Mesh[2];
                for (int side = 0; side < 2; side++) {
                    final int way = side == 0 ? -1 : 1;
                    halves[side] = forms.pane(5, new Vec3(way * 3, top - 9, at - 46), new Vec3(way * 45, top - 9, at -
                            40), new Vec3(way * 45, top - 1, at + 34), new Vec3(way * 3, top - 1, at + 40));
                }
                to.put(Shape.Sort.HITCH, "plate", halves);
                continue;
            }
            to.put(Shape.Sort.HITCH, hitch.draws() ? "what it draws by" : "what it is drawn by", forms.moved(
                    new Turned(Turned.About.UP, HITCH / 2, HITCH).mesh(), new Vec3(0, hitch.up() * CM, -hitch.behind()
                            * CM)));
        }
    }

    /** What goes across under it to its wheels on every axle from {@code first} on, so thick. */
    void across(final Shapes to, final int first, final double thick) {
        final Forms forms = new Forms();
        final List<Mesh> tubes = new ArrayList<>();
        for (int axle = first; axle < on.axles().size(); axle++) {
            tubes.add(forms.moved(new Turned(Turned.About.ACROSS, thick / 2, 2 * out(axle)).mesh(), new Vec3(0,
                    radius(axle), along(axle))));
            tubes.add(forms.moved(new Turned(Turned.About.ALONG, thick, 1.6 * thick).mesh(), new Vec3(0,
                    radius(axle), along(axle))));
        }
        to.put(Shape.Sort.UNDER, "axles", tubes);
    }

    /** A ring, and in it what is dark behind the spokes. */
    private Mesh tyre(final double radius, final double half) {
        final double rim = radius * RIM;
        final Mesh ring = new Turned(Turned.About.ACROSS, new double[] {radius, -0.7 * half}, new double[] {radius,
            0.7 * half}, new double[] {0.93 * radius, half}, new double[] {rim, half}, new double[] {rim, -half},
                new double[] {0.93 * radius, -half}, new double[] {radius, -0.7 * half}).mesh();
        return new Merged(List.of(whole(ring), whole(new Turned(Turned.About.ACROSS, 0.9 * rim, half * 0.5).mesh())))
                .mesh();
    }

    /** A rim, a hub, and between them spokes. */
    private Mesh wheel(final double rim, final double half) {
        final List<Merged.Placed> parts = new ArrayList<>();
        final double lip = 0.86 * rim;
        parts.add(whole(new Turned(Turned.About.ACROSS, new double[] {rim, -half * 0.96}, new double[] {rim,
            half * 0.96}, new double[] {lip, half * 0.96}, new double[] {lip, -half * 0.96},
                new double[] {rim, -half * 0.96}).mesh()));
        parts.add(whole(new Turned(Turned.About.ACROSS, rim * 0.24, half * 1.7).mesh()));
        final Forms forms = new Forms();
        for (int spoke = 0; spoke < SPOKES; spoke++) {
            final double round = 2 * Math.PI * spoke / SPOKES;
            parts.add(whole(forms.bar(new Vec3(0, 0, 0), new Vec3(0, lip * Math.cos(round), lip * Math.sin(round)),
                    half * 1.4, rim * 0.2)));
        }
        return new Merged(parts).mesh();
    }

    private Merged.Placed whole(final Mesh mesh) {
        return new Merged.Placed(mesh, new Mat4());
    }
}
