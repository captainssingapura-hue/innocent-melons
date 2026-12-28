package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;

/** A truck: a cab over its engine, its windscreen lying back a little; a box behind it, on a frame. */
record Trucks() implements Look {

    /** How far up the cab its windscreen begins, and how far back its top lies. */
    private static final double SCREEN = 0.52;
    private static final double RAKED = 30;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room cab = new Room(sheet, "cab");
        final Room frame = new Room(sheet, "frame");
        final Room box = new Room(sheet, "body");
        final Rolling rolling = new Rolling(sheet);
        final Loads loads = new Loads();
        cab(cab, rolling, to);
        windows(cab, to);
        front(cab, to);
        loads.frame(frame, to);
        loads.box(box, to);
        loads.guards(rolling, 1, to);
        loads.tail(box, frame.low() - 14, to);
        between(cab, frame, box, rolling, to);
        rolling.across(to, 0, 18);
        rolling.drawn(to);
    }

    private void cab(final Room cab, final Rolling rolling, final Shapes to) {
        final double front = cab.front() - 5;
        to.put(Shape.Sort.BODY, "cab", new Shell(cab.back(), front, new Line(cab.low()), new Line(new double[] {
            cab.back(), cab.high()}, new double[] {front - RAKED, cab.high()}, new double[] {front, cab.up(SCREEN)}),
                new Line(cab.half() - 1.5), 1, List.of(rolling.arches().getFirst())).mesh());
        to.box(Shape.Sort.UNDER, "underneath the cab", new Vec3(4 - rolling.in(0), cab.low(), cab.back() + 5),
                new Vec3(rolling.in(0) - 4, rolling.arches().getFirst().top() + 2, front - 10));
        final Forms forms = new Forms();
        final double all = cab.half();
        final Mesh[] seams = new Mesh[4];
        for (int seam = 0; seam < 4; seam++) {
            final int side = seam % 2 == 0 ? -1 : 1;
            final double at = seam < 2 ? cab.back() + 48 : front - RAKED - 6;
            seams[seam] = forms.box(new Vec3(side * (all - 3), rolling.arches().getFirst().top(), at - 0.8), new Vec3(
                    side * all, cab.high() - 14, at + 0.8));
        }
        to.put(Shape.Sort.UNDER, "door seams", seams);
        to.pair(Shape.Sort.METAL, "door handles", new Vec3(all - 3, cab.up(0.46), cab.back() + 54), new Vec3(all + 1,
                cab.up(0.46) + 4, cab.back() + 72));
    }

    private void windows(final Room cab, final Shapes to) {
        final Forms forms = new Forms();
        final double front = cab.front() - 5;
        final double all = cab.half();
        final double foot = cab.up(SCREEN) + 5;
        final double top = cab.high() - 14;
        to.put(Shape.Sort.GLASS, "windscreen", forms.pane(2.5, cab.at(12 - all, foot, screen(cab, foot)), cab.at(all
                - 12, foot, screen(cab, foot)), cab.at(all - 14, top, screen(cab, top)), cab.at(14 - all, top, screen(
                        cab, top))));
        final Mesh[] sides = new Mesh[2];
        for (int side = 0; side < 2; side++) {
            final double across = (side == 0 ? -1 : 1) * (all - 1);
            sides[side] = forms.pane(2, new Vec3(across, foot, cab.back() + 54), new Vec3(across, foot, front - 16),
                    new Vec3(across, top, front - RAKED - 10), new Vec3(across, top, cab.back() + 54));
        }
        to.put(Shape.Sort.GLASS, "side windows", sides);
        to.put(Shape.Sort.UNDER, "sun visor", forms.pane(2, cab.at(6 - all, top + 3, screen(cab, top + 3)), cab.at(
                all - 6, top + 3, screen(cab, top + 3)), cab.at(all - 6, top - 7, screen(cab, top) + 15), cab.at(6
                        - all, top - 7, screen(cab, top) + 15)));
    }

    /** How far ahead the windscreen is so far {@code up}. */
    private double screen(final Room cab, final double up) {
        return cab.front() - 5 - RAKED * (up - cab.up(SCREEN)) / (cab.high() - cab.up(SCREEN));
    }

    private void front(final Room cab, final Shapes to) {
        final Forms forms = new Forms();
        final double all = cab.half();
        final double front = cab.front();
        final Mesh[] slats = new Mesh[4];
        for (int slat = 0; slat < slats.length; slat++) {
            final double up = cab.up(0.2 + 0.07 * slat);
            slats[slat] = forms.box(new Vec3(-0.68 * all, up, front - 8), new Vec3(0.68 * all, up + 0.05 * cab.tall(),
                    front - 2.5));
        }
        to.put(Shape.Sort.UNDER, "grille", slats);
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-all, cab.low(), front - 22), new Vec3(all, cab.up(0.15),
                front - 0.5));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.6 * all, cab.up(0.045), front - 10), new Vec3(0.9 * all, cab
                .up(0.12), front));
    }

    /** What is between its wheels and between its cab and its box: tanks, rails and its exhaust. */
    private void between(final Room cab, final Room frame, final Room box, final Rolling rolling, final Shapes to) {
        final double fore = Math.min(cab.back(), rolling.along(0) - rolling.radius(0)) - 18;
        final double hind = rolling.along(1) + rolling.radius(1) + 20;
        final double end = Math.max(hind, fore - 150);
        to.pair(Shape.Sort.METAL, "tanks", new Vec3(frame.half() + 5, frame.low() - 12, end), new Vec3(cab.half() - 8,
                frame.high() - 6, fore));
        if (end - hind > 60) {
            new Loads().sideRails(cab.half() - 4, frame.low() - 14, hind, end - 12, to);
        }
        final Forms forms = new Forms();
        final double gap = (cab.back() + box.front()) / 2;
        final double foot = frame.high() + 5;
        to.put(Shape.Sort.METAL, "exhaust", forms.moved(new Turned(Turned.About.UP, 7, cab.high() - foot).mesh(),
                new Vec3(cab.half() - 24, (cab.high() + foot) / 2, gap)));
    }
}
