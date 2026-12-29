package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.powertrain.mocks.Laid;
import melons.innocent.powertrain.mocks.MotorSheet;

import java.util.ArrayList;
import java.util.List;

/**
 * An engine as a mock shows it where it is seen, all of it worked out from its sheet: as many cylinders as it has, as
 * large as they are and laid out as they are, each with its fins and its head; the case they stand on, the gearbox, and
 * a pipe from each to where its exhaust goes. An engine of one cylinder, and a V of two, has its crank across.
 *
 * @param in    the engine, and where it is
 * @param gears which way from it its gearbox is: ahead, one; behind, minus one
 */
record MotorForm(InIt in, int gears) {

    private static final double CM = 100;
    /** How far either bank of a V leans, in degrees. */
    private static final double LEANS = 26;
    /** Where along it a cylinder begins, ends and its head does, from the crank, and where its fins are, in bores. */
    private static final double FOOT = 0.7;
    private static final double TOP = 2.3;
    private static final double HEAD = 3.1;
    private static final double FINS = 0.35;

    /** One cylinder: where its crank is under it, and which way up it is. */
    private record One(Vec3 foot, Vec3 up) {

        private Vec3 at(final double far) {
            return foot.plus(up.times(far));
        }
    }

    private MotorSheet sheet() {
        return in.unit().engine();
    }

    private boolean across() {
        return sheet().cylinders() == 1 || sheet().laid() == Laid.VEE && sheet().along() == 1;
    }

    /** It in {@code to}, its exhaust ending at {@code out}. */
    void drawn(final Shapes to, final Vec3 out) {
        final Forms forms = new Forms();
        final double bore = sheet().bore();
        final List<Mesh> barrels = new ArrayList<>();
        final List<Mesh> metal = new ArrayList<>();
        final List<Mesh> pipes = new ArrayList<>();
        final double low = crank().y() - 1.25 * bore;
        final double aside = 0.95 * bore + 4;
        final Vec3 bend = new Vec3(aside, low, crank().z());
        for (final One one : cylinders()) {
            barrels.add(bar(forms, one, FOOT * bore, TOP * bore, 1.15 * bore));
            for (double fin = FOOT + FINS; fin < TOP; fin += FINS) {
                metal.add(bar(forms, one, fin * bore, (fin + 0.14) * bore, 1.55 * bore));
            }
            metal.add(bar(forms, one, TOP * bore, HEAD * bore, 1.45 * bore));
            final Vec3 port = one.at(0.9 * HEAD * bore).plus(new Vec3(one.up().x() == 0 ? 0.6 * bore : 0, 0, 0));
            pipes.add(forms.bar(port, bend, 3.5));
        }
        pipes.add(forms.bar(bend, out, 5));
        to.put(Shape.Sort.UNDER, "engine's case", cases(forms, bore));
        to.put(Shape.Sort.UNDER, "engine's cylinders", barrels);
        to.put(Shape.Sort.METAL, "engine's heads and fins", metal);
        to.put(Shape.Sort.METAL, "engine's covers", forms.moved(new Turned(across() ? Turned.About.ACROSS
                : Turned.About.ALONG, 0.8 * bore, 2 * half() + 3).mesh(), crank()));
        to.put(Shape.Sort.METAL, "exhaust", pipes);
    }

    private Mesh bar(final Forms forms, final One one, final double from, final double to, final double thick) {
        return forms.bar(one.at(from), one.at(to), thick);
    }

    /** Its crankcase, and the gearbox at one end of that. */
    private List<Mesh> cases(final Forms forms, final double bore) {
        final double deep = 0.95 * bore;
        final Vec3 size = across() ? new Vec3(half(), 1.1 * bore, deep) : new Vec3(deep, 1.1 * bore, half());
        final Vec3 box = new Vec3(0.8 * size.x(), 0.9 * bore, 1.3 * bore);
        final Vec3 middle = crank().plus(new Vec3(0, -0.1 * bore, gears * (size.z() + box.z() - 1)));
        return List.of(forms.box(crank().minus(size), crank().plus(size)), forms.box(middle.minus(box), middle.plus(
                box)));
    }

    /** Half as long as its crankcase is, along its crank. */
    private double half() {
        return sheet().along() * sheet().spacing() / 2 + 3;
    }

    /** The middle of its crank: under the middle of it all, but where it lies flat. */
    private Vec3 crank() {
        final Vec3 middle = new Vec3(in.at().across(), in.at().up(), in.at().along()).times(CM);
        return sheet().laid() == Laid.FLAT ? middle : middle.minus(new Vec3(0, sheet().bore(), 0));
    }

    private List<One> cylinders() {
        final double leans = Math.toRadians(sheet().laid() == Laid.FLAT ? 90 : LEANS);
        final List<One> all = new ArrayList<>();
        for (int along = 0; along < sheet().along(); along++) {
            final double off = (along - (sheet().along() - 1) / 2.0) * sheet().spacing();
            final Vec3 foot = crank().plus(across() ? new Vec3(off, 0, 0) : new Vec3(0, 0, off));
            if (sheet().laid() == Laid.IN_LINE) {
                all.add(new One(foot, new Vec3(0, 1, 0)));
                continue;
            }
            for (final int side : new int[] {-1, 1}) {
                final double out = side * Math.sin(leans);
                final double up = sheet().laid() == Laid.FLAT ? 0 : Math.cos(leans);
                all.add(new One(foot, across() ? new Vec3(0, up, out) : new Vec3(out, up, 0)));
            }
        }
        return all;
    }
}
