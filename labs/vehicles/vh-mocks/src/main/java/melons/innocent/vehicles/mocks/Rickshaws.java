package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * An auto-rickshaw: a tub open at its sides, a hood on posts over it, a nose over its one front wheel, bars to steer it
 * by, a seat for its driver and a bench behind.
 *
 * @param engine what drives it, under the bench
 */
record Rickshaws(InIt engine) implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room tub = new Room(sheet, "tub");
        final Room nose = new Room(sheet, "nose");
        final Room hood = new Room(sheet, "hood");
        final Rolling rolling = new Rolling(sheet);
        tub(tub, rolling, to);
        nose(nose, rolling, to);
        hood(hood, nose, to);
        seats(tub, nose, to);
        new MotorForm(engine, 1).drawn(to, new Vec3(30, tub.low() + 6, tub.back() + 4));
        rolling.drawn(to);
    }

    /** Low at its doors, to be stepped into. */
    private void tub(final Room tub, final Rolling rolling, final Shapes to) {
        final double sill = tub.up(0.2);
        final double door = tub.along(0.78);
        final double behind = tub.along(0.46);
        to.put(Shape.Sort.BODY, "tub", new Shell(tub.back(), tub.front(), new Line(new double[] {tub.back(), tub.up(
                0.25)}, new double[] {tub.back() + 18, tub.low()}, new double[] {tub.front(), tub.low()}), new Line(
                        new double[] {tub.back(), tub.high() - 6}, new double[] {tub.back() + 8, tub.high()}, new
                                double[] {
                            behind, tub.high()}, new double[] {behind + 4, sill}, new double[] {door, sill}, new
                                    double[] {
                                door + 4, tub.up(0.75)}, new double[] {tub.front(), tub.up(0.9)}), new Line(new
                                        double[] {
                                    tub.back(), 0.94 * tub.half()}, new double[] {tub.back() + 15, tub.half()},
                                        new double[] {door, tub.half()}, new double[] {tub.front(), 0.62 * tub.half()}),
                0.96, List.of(rolling.arches().getLast())).mesh());
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.68 * tub.half(), tub.up(0.6), tub.back() - 1), new Vec3(0.86
                * tub.half(), tub.up(0.76), tub.back() + 5));
    }

    private void nose(final Room nose, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = nose.half();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(nose.back() - 3, nose.low(), nose.high(), all, 0.95 * all),
                new Rib(nose.along(0.6), nose.low(), nose.high() - 4, 0.75 * all, 0.6 * all), new Rib(nose.front(), nose
                        .up(0.1), nose.up(0.72), 0.45 * all, 0.35 * all)).mesh());
        to.put(Shape.Sort.LAMP, "headlamp", forms.moved(new Turned(Turned.About.ALONG, 7, 5).mesh(), new Vec3(0,
                nose.up( 0.5), nose.front())));
        final Vec3 hub = new Vec3(rolling.wide(0) / 2 + 3, rolling.radius(0), rolling.along(0));
        final Vec3 top = new Vec3(rolling.wide(0) / 2 + 3, nose.low() + 6, nose.along(0.3));
        to.put(Shape.Sort.METAL, "fork", forms.bar(hub, top, 4), forms.bar(to.left(hub), to.left(top), 4));
        to.put(Shape.Sort.BODY, "front mudguard", forms.guard(new Vec3(0, rolling.radius(0), rolling.along(0)), rolling
                .radius(0) + 2.5, new double[] {rolling.wide(0) + 4, 1.5}, -85, 60));
        final double high = nose.high() + 6;
        final double at = nose.back() - 14;
        to.put(Shape.Sort.UNDER, "bars", forms.bar(new Vec3(0, nose.high() - 6, nose.back()), new Vec3(0, high, at), 5),
                forms.bar(new Vec3(-30, high, at), new Vec3(30, high, at), 3.5));
    }

    private void hood(final Room hood, final Room nose, final Shapes to) {
        final Forms forms = new Forms();
        final double all = hood.half();
        final double under = hood.high() - 7;
        final double fore = hood.front() - 16;
        to.put(Shape.Sort.CABIN, "hood", new Loft(new Rib(hood.back() + 6, under - 6, hood.high() - 6, 0.94 * all, 0.8
                * all), new Rib(hood.back() + 28, under - 2, hood.high(), 0.98 * all, 0.82 * all), new Rib(fore - 20,
                        under - 2, hood.high() - 1, 0.98 * all, 0.8 * all), new Rib(fore + 6, under - 3, hood.high() -
                                6, 0.92 * all, 0.78 * all)).mesh(), forms.pane(2, new Vec3(-0.94 * all, hood.low() - 2,
                                        hood .back() + 3), new Vec3(0.94 * all, hood.low() - 2, hood.back() + 3), new
                                                Vec3(0.9 * all, under - 4, hood.back() + 9), new Vec3(-0.9 * all, under
                                                        - 4, hood .back() + 9)));
        final List<Mesh> posts = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            posts.add(forms.bar(new Vec3(side * 0.62 * all, nose.high() - 4, hood.front() - 4), new Vec3(side * 0.84 *
                    all, under, fore), 4));
            posts.add(forms.bar(new Vec3(side * 0.96 * all, hood.low() - 4, hood.along(0.46)), new Vec3(side * 0.92 *
                    all, under, hood.along(0.46)), 4));
        }
        to.put(Shape.Sort.UNDER, "hood's posts", posts);
        to.put(Shape.Sort.GLASS, "windscreen", forms.pane(1.5, new Vec3(-0.6 * all, nose.high(), hood.front() - 5),
                new Vec3(0.6 * all, nose.high(), hood.front() - 5), new Vec3(0.8 * all, under - 2, fore), new Vec3(-0.8
                        * all, under - 2, fore)));
    }

    private void seats(final Room tub, final Room nose, final Shapes to) {
        final Forms forms = new Forms();
        final double floor = tub.up(0.2);
        final double driver = nose.back() - 62;
        to.put(Shape.Sort.SEAT, "driver's seat", forms.box(new Vec3(-24, floor, driver), new Vec3(24, tub.up(0.72),
                driver + 34)), forms.box(new Vec3(-22, tub.up(0.72), driver - 5), new Vec3(22, tub.high() + 26,
                        driver)));
        final double bench = tub.along(0.16);
        to.put(Shape.Sort.SEAT, "bench", forms.box(new Vec3(-0.86 * tub.half(), tub.up(0.5), bench), new Vec3(0.86 * tub
                .half(), tub.up(0.8), bench + 44)), forms.box(new Vec3(-0.86 * tub.half(), tub.up(0.8), bench - 6),
                        new Vec3(0.86 * tub.half(), tub.high() + 36, bench)));
    }
}
