package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A European road tractor: a flat-fronted cab over its front axle, nearly as tall as what it draws, its windscreen
 * high up, two steps by either door; a short frame behind.
 */
record CabOvers() implements Look {

    /** How far up the cab its windscreen begins and ends, and how far back that lies there. */
    private static final double FOOT = 0.5;
    private static final double TOP = 0.755;
    private static final double RAKED = 12;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room cab = new Room(sheet, "cab");
        final Room frame = new Room(sheet, "frame");
        final Room tanks = new Room(sheet, "right tanks");
        final Rolling rolling = new Rolling(sheet);
        final Loads loads = new Loads();
        cab(cab, rolling, to);
        windows(cab, to);
        front(cab, rolling, to);
        loads.frame(frame, to);
        loads.guards(rolling, 1, to);
        to.pair(Shape.Sort.METAL, "tanks", new Vec3(frame.half() + 6, tanks.low(), tanks.back()), new
                Vec3(tanks.middle() + tanks.half(), tanks.high() - 4, tanks.front()));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(frame.half() + 4, frame.up(0.1), frame.back()), new Vec3(frame
                .half() + 40, frame.up(0.5), frame.back() + 6));
        to.box(Shape.Sort.UNDER, "tail lamps' bar", new Vec3(-frame.half() - 40, frame.up(0.2), frame.back() + 6),
                new Vec3(frame.half() + 40, frame.up(0.4), frame.back() + 12));
        rolling.across(to, 0, 18);
        rolling.drawn(to);
    }

    /** How far ahead the cab is so far {@code up}: upright to its windscreen, lying back a little from there. */
    private double fore(final Room cab, final double up) {
        final double past = Math.max(0, up - cab.up(FOOT));
        return cab.front() - 6 - RAKED * past / (cab.up(TOP) - cab.up(FOOT));
    }

    private void cab(final Room cab, final Rolling rolling, final Shapes to) {
        final double front = cab.front() - 6;
        final double top = cab.up(TOP);
        final Line half = new Line(new double[] {front - 34, cab.half()}, new double[] {front, cab.half() - 9});
        to.put(Shape.Sort.BODY, "cab", new Shell(cab.back(), front, new Line(cab.low() + 6), new Line(new double[] {
            front - RAKED, top}, new double[] {front, cab.up(FOOT)}), half, 1, List.of(rolling.arches().getFirst()))
                    .mesh());
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(cab.back(), top - 1, cab.high() - 5, cab.half(), cab.half()
                - 8), new Rib(cab.back() + 40, top - 1, cab.high(), cab.half(), cab.half() - 10), new Rib(front - 70,
                        top - 1, cab.high() - 6, cab.half(), cab.half() - 14), new Rib(front - RAKED - 1, top - 1, top
                                + 26, cab.half() - 7, cab.half() - 18)).mesh());
        to.box(Shape.Sort.UNDER, "underneath the cab", new Vec3(4 - rolling.in(0), cab.low() + 14, cab.back() + 6),
                new Vec3(rolling.in(0) - 4, rolling.arches().getFirst().top() + 2, front - 10));
        final Forms forms = new Forms();
        final List<Mesh> seams = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double seam : new double[] {front - 34, front - 138}) {
                seams.add(forms.box(new Vec3(side * (cab.half() - 3), rolling.arches().getFirst().top() + 4, seam -
                        0.8), new Vec3(side * (cab.half() + 0.5), top - 8, seam + 0.8)));
            }
        }
        to.put(Shape.Sort.UNDER, "door seams", seams);
        to.pair(Shape.Sort.METAL, "door handles", new Vec3(cab.half() - 2, cab.up(0.42), front - 132), new Vec3(cab
                .half() + 2, cab.up(0.42) + 5, front - 112));
        // behind its doors, as far as its bed goes: what turns the wind past the load
        to.pair(Shape.Sort.WING, "side wings", new Vec3(cab.half() - 7, cab.up(0.2), cab.back() - 42), new Vec3(cab
                .half() - 2, cab.high() - 26, cab.back()));
    }

    private void windows(final Room cab, final Shapes to) {
        final Forms forms = new Forms();
        final double foot = cab.up(FOOT) + 3;
        final double top = cab.up(TOP) - 8;
        final double all = cab.half() - 14;
        to.put(Shape.Sort.GLASS, "windscreen", forms.pane(3, new Vec3(-all, foot, fore(cab, foot)), new Vec3(all, foot,
                fore(cab, foot)), new Vec3(all - 2, top, fore(cab, top)), new Vec3(2 - all, top, fore(cab, top))));
        final Mesh[] sides = new Mesh[2];
        for (int side = 0; side < 2; side++) {
            final double across = (side == 0 ? -1 : 1) * (cab.half() - 0.6);
            sides[side] = forms.pane(2, new Vec3(across, foot - 12, cab.front() - 138), new Vec3(across, foot - 18, cab
                    .front() - 48), new Vec3(across, top, cab.front() - 50), new Vec3(across, top, cab.front() - 138));
        }
        to.put(Shape.Sort.GLASS, "side windows", sides);
        to.put(Shape.Sort.UNDER, "sun visor", forms.pane(2.5, new Vec3(-all, top + 6, fore(cab, top) - 1), new Vec3(all,
                top + 6, fore(cab, top) - 1), new Vec3(all, top - 9, cab.front() - 2), new Vec3(-all, top - 9, cab
                        .front() - 2)));
        to.pair(Shape.Sort.UNDER, "mirrors", new Vec3(cab.half() - 7, foot + 6, cab.front() - 22), new Vec3(cab.half()
                + 5, top - 12, cab.front() - 12));
    }

    private void front(final Room cab, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = cab.half() - 9;
        final double front = cab.front();
        final List<Mesh> slats = new ArrayList<>();
        for (int slat = 0; slat < 5; slat++) {
            final double up = cab.up(0.17 + 0.055 * slat);
            slats.add(forms.box(new Vec3(-0.74 * all, up, front - 8), new Vec3(0.74 * all, up + 0.036 * cab.tall(),
                    front - 3)));
        }
        to.put(Shape.Sort.UNDER, "grille", slats);
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-all - 4, cab.low(), front - 22), new Vec3(all + 4, cab.up(
                0.15), front));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.62 * all, cab.up(0.05), front - 10), new Vec3(0.96 * all, cab
                .up(0.115), front + 0.6));
        final List<Mesh> steps = new ArrayList<>();
        final double hind = -rolling.arches().getFirst().radius() - 4;
        for (final int side : new int[] {-1, 1}) {
            for (int step = 0; step < 2; step++) {
                steps.add(forms.box(new Vec3(side * (cab.half() - 20), cab.low() + 8 + 34 * step, front - 74), new Vec3(
                        side * (cab.half() + 1), cab.low() + 13 + 34 * step, front - 26)));
            }
            steps.add(forms.box(new Vec3(side * (cab.half() - 10), cab.low() + 4, cab.back() + 2), new Vec3(side * (cab
                    .half() + 0.6), cab.low() + 40, hind)));
        }
        to.put(Shape.Sort.UNDER, "steps", steps);
    }
}
