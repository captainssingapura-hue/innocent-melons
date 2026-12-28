package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A bulldozer: its tracks round their wheels, a bonnet and a cab over them, and its blade on two arms ahead. */
record Bulldozers() implements Look {

    private static final double CM = 100;
    private static final int ROUND = 8;
    private static final int WHEELS = 6;
    /** How thick a track is, and how far apart the bars across it are, about. */
    private static final double THICK = 7;
    private static final double BARS = 22;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room under = new Room(sheet, "underneath");
        final Room bonnet = new Room(sheet, "bonnet");
        final Room cab = new Room(sheet, "cab");
        final double front = bonnet.front();
        to.put(Shape.Sort.BODY, "bonnet", new Loft(new Rib(bonnet.back(), bonnet.low(), bonnet.high(), bonnet.half(),
                0.86 * bonnet.half()), new Rib(front - 30, bonnet.low(), bonnet.up(0.9), bonnet.half(), 0.8 * bonnet
                        .half()), new Rib(front - 4, bonnet.low(), bonnet.up(0.76), 0.94 * bonnet.half(), 0.74 * bonnet
                                .half())).mesh());
        to.box(Shape.Sort.UNDER, "grille", new Vec3(-0.64 * bonnet.half(), bonnet.up(0.08), front - 8), new Vec3(0.64
                * bonnet.half(), bonnet.up(0.62), front - 1));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.3 * bonnet.half(), bonnet.up(0.64), front - 10), new Vec3(0.6
                * bonnet.half(), bonnet.up(0.74), front - 1));
        to.box(Shape.Sort.UNDER, "underneath", new Vec3(-under.half(), under.low(), under.back()), new Vec3(under
                .half(), under.high(), under.front()));
        new Cabs(cab, 0.34).drawn(to);
        final Forms forms = new Forms();
        final double top = cab.high() - 45;
        to.put(Shape.Sort.METAL, "exhaust", forms.moved(new Turned(Turned.About.UP, 7, top - bonnet.up(0.8)).mesh(),
                new Vec3(0.4 * bonnet.half(), (top + bonnet.up(0.8)) / 2, bonnet.along(0.45))));
        blade(sheet, to);
        final Carried.OnTracks on = (Carried.OnTracks) sheet.carried();
        track("left", -1, on, to);
        track("right", 1, on, to);
    }

    private void blade(final Sheet sheet, final Shapes to) {
        final Room blade = new Room(sheet, "blade");
        final Room arms = new Room(sheet, "blade's arms");
        final Forms forms = new Forms();
        final double all = blade.half();
        final double face = blade.front();
        // hollow, as a blade is: its edge and its top ahead of its middle
        final double[][] curve = {{blade.low(), face - 2}, {blade.up(0.25), face - 11}, {blade.up(0.6), face - 14},
            {blade.high(), face - 4}};
        final List<Mesh> panes = new ArrayList<>();
        for (int pane = 0; pane + 1 < curve.length; pane++) {
            panes.add(forms.pane(4, new Vec3(-all, curve[pane][0], curve[pane][1]), new Vec3(all, curve[pane][0],
                    curve[pane][1]), new Vec3(all, curve[pane + 1][0], curve[pane + 1][1]), new Vec3(-all,
                            curve[pane + 1][0], curve[pane + 1][1])));
        }
        to.put(Shape.Sort.LOAD, "blade", panes);
        to.pair(Shape.Sort.LOAD, "blade's ends", new Vec3(all - 3, blade.low() + 3, face - 14), new Vec3(all, blade
                .high() - 3, face));
        final double out = arms.half() - 6;
        final double pivot = -40;
        final Vec3 end = new Vec3(out, arms.up(0.5), face - 13);
        final Vec3 from = new Vec3(out, arms.up(0.7), pivot);
        final Vec3 ram = new Vec3(0.75 * new Room(sheet, "bonnet").half(), blade.high() + 15, new Room(sheet,
                "bonnet").front() - 14);
        final Vec3 push = new Vec3(ram.x() + 12, blade.up(0.62), face - 14);
        to.put(Shape.Sort.LOAD, "blade's arms", forms.bar(from, end, 9, 16), forms.bar(to.left(from), to.left(end), 9,
                16));
        to.put(Shape.Sort.METAL, "blade's rams", forms.bar(ram, push, 6), forms.bar(to.left(ram), to.left(push), 6));
    }

    /** A track, as long and as high as the sheet has it, and the wheels in it. */
    private void track(final String which, final int side, final Carried.OnTracks on, final Shapes to) {
        final double radius = on.high() / 2 * CM;
        final double half = on.wide() / 2 * CM;
        final double middle = side * on.track() / 2 * CM;
        final double end = on.along() / 2 * CM;
        final double at = -on.middle() * CM;
        final Forms forms = new Forms();
        final List<Mesh> belt = new ArrayList<>();
        final double long2 = 2 * end;
        for (final double up : new double[] {0, 2 * radius - THICK}) {
            belt.add(forms.box(new Vec3(middle - half, up, at - end), new Vec3(middle + half, up + THICK, at + end)));
        }
        belt.add(forms.guard(new Vec3(middle, radius, at + end), radius - THICK, new double[] {2 * half, THICK}, 0,
                180));
        belt.add(forms.guard(new Vec3(middle, radius, at - end), radius - THICK, new double[] {2 * half, THICK},
                -180, 0));
        to.put(Shape.Sort.TRACK, which + " track", belt);
        final List<Mesh> bars = new ArrayList<>();
        final int many = (int) (long2 / BARS);
        for (int bar = 0; bar <= many; bar++) {
            final double along = at - end + long2 * bar / many;
            bars.add(forms.box(new Vec3(middle - half, 2 * radius - 1, along - 2), new Vec3(middle + half, 2 * radius
                    + 2.5, along + 2)));
        }
        for (int bar = 1; bar < ROUND; bar++) {
            for (final int way : new int[] {-1, 1}) {
                final double round = Math.PI * bar / ROUND;
                final Vec3 out = new Vec3(0, Math.cos(round), way * Math.sin(round));
                final Vec3 foot = new Vec3(middle, radius, at + way * end).plus(out.times(radius - 1));
                bars.add(forms.bar(foot, foot.plus(out.times(2.5)), 2 * half, 4));
            }
        }
        to.put(Shape.Sort.UNDER, which + " track's bars", bars);
        wheels(which, middle, half, new double[] {at, end, radius - THICK}, to);
    }

    private void wheels(final String which, final double middle, final double half, final double[] of,
                        final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> wheels = new ArrayList<>();
        for (final int way : new int[] {-1, 1}) {
            wheels.add(forms.moved(new Turned(Turned.About.ACROSS, of[2], 1.5 * half).mesh(), new Vec3(middle, of[2]
                    + THICK, of[0] + way * of[1])));
        }
        final double small = 0.3 * of[2];
        for (int wheel = 0; wheel < WHEELS; wheel++) {
            wheels.add(forms.moved(new Turned(Turned.About.ACROSS, small, 1.5 * half).mesh(), new Vec3(middle, THICK
                    + small, of[0] + of[1] * (-0.62 + 1.24 * wheel / (WHEELS - 1)))));
        }
        to.put(Shape.Sort.WHEEL, which + " track's wheels", wheels);
        to.box(Shape.Sort.BODY, which + " track's frame", new Vec3(middle - 0.6 * half, of[2] * 0.7, of[0] - of[1]),
                new Vec3(middle + 0.6 * half, of[2] * 1.35, of[0] + of[1]));
    }
}
