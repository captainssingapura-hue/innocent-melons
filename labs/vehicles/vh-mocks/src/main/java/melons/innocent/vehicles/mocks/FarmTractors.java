package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;

/** A farm's tractor: a long bonnet, a cab of glass between great guards over its back wheels, and a linkage behind. */
record FarmTractors() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room under = new Room(sheet, "underneath");
        final Room bonnet = new Room(sheet, "bonnet");
        final Room cab = new Room(sheet, "cab");
        final Rolling rolling = new Rolling(sheet);
        front(bonnet, under, to);
        new Cabs(cab, 0.3).drawn(to);
        behind(under, cab, rolling, to);
        final Forms forms = new Forms();
        final double at = bonnet.along(0.3);
        final double top = cab.high() - 30;
        to.put(Shape.Sort.METAL, "exhaust", forms.moved(new Turned(Turned.About.UP, 6, top - bonnet.high() + 20).mesh(),
                new Vec3(bonnet.half() - 6, (top + bonnet.high() - 20) / 2, at)));
        to.pair(Shape.Sort.UNDER, "steps", new Vec3(under.half(), under.up(0.05), cab.front() + 4), new Vec3(cab
                .half(), under.up(0.2), cab.front() + 34));
        rolling.across(to, 0, 20);
        rolling.drawn(to);
    }

    private void front(final Room bonnet, final Room under, final Shapes to) {
        final double front = bonnet.front();
        final double all = bonnet.half();
        to.put(Shape.Sort.BODY, "bonnet", new Loft(new Rib(bonnet.back(), bonnet.up(0.3), bonnet.high(), all, 0.8
                * all), new Rib(front - 45, bonnet.up(0.3), bonnet.up(0.94), all, 0.76 * all), new Rib(front - 10,
                        bonnet.up(0.12), bonnet.up(0.78), 0.86 * all, 0.66 * all), new Rib(front - 4, bonnet.up(0.15),
                                bonnet.up(0.6), 0.74 * all, 0.56 * all)).mesh());
        to.box(Shape.Sort.UNDER, "engine", new Vec3(-0.8 * all, under.high() - 2, bonnet.back() + 5), new Vec3(0.8
                * all, bonnet.up(0.32), front - 18));
        to.box(Shape.Sort.UNDER, "grille", new Vec3(-0.5 * all, bonnet.up(0.2), front - 12), new Vec3(0.5 * all,
                bonnet.up(0.5), front - 2.5));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.3 * all, bonnet.up(0.54), front - 14), new Vec3(0.62 * all,
                bonnet.up(0.68), front - 4));
        to.box(Shape.Sort.UNDER, "underneath", new Vec3(-under.half(), under.low(), under.back() + 20), new Vec3(under
                .half(), under.high(), under.front()));
        final Forms forms = new Forms();
        final Mesh[] weights = new Mesh[6];
        for (int weight = 0; weight < weights.length; weight++) {
            final double across = -30 + 10.5 * weight;
            weights[weight] = forms.box(new Vec3(across, under.up(0.15), under.front()), new Vec3(across + 8, under
                    .up(0.98), front));
        }
        to.put(Shape.Sort.UNDER, "weights", weights);
    }

    /** Its guards, its lamps on them, and the arms it draws things by. */
    private void behind(final Room under, final Room cab, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double in = cab.half() - 4;
        final double out = rolling.out(1) + rolling.wide(1) / 2;
        final double radius = rolling.radius(1) + 7;
        final Vec3 hub = new Vec3((in + out) / 2, rolling.radius(1), rolling.along(1));
        final double[] size = {out - in, 4};
        to.put(Shape.Sort.BODY, "back mudguards", forms.guard(hub, radius, size, -70, 52), forms.guard(to.left(hub),
                radius, size, -70, 52));
        final Vec3 fore = new Vec3(rolling.out(0), rolling.radius(0), rolling.along(0));
        final double[] small = {rolling.wide(0) - 4, 2.5};
        to.put(Shape.Sort.BODY, "front mudguards", forms.guard(fore, rolling.radius(0) + 6, small, -60, 20), forms
                .guard(to.left(fore), rolling.radius(0) + 6, small, -60, 20));
        final double lamp = hub.z() - radius * Math.sin(Math.toRadians(58));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(out - 26, hub.y() + 0.52 * radius, lamp - 9), new Vec3(out
                - 8, hub.y() + 0.52 * radius + 12, lamp));
        final Vec3 low = new Vec3(18, under.up(0.1), under.back() + 45);
        final Vec3 end = new Vec3(38, under.low() + 3, under.back() + 2);
        final Vec3 high = new Vec3(0, under.high() + 12, under.back() + 40);
        to.put(Shape.Sort.METAL, "linkage", List.of(forms.bar(low, end, 6), forms.bar(to.left(low), to.left(end), 6),
                forms.bar(high, new Vec3(0, under.up(0.8), under.back() + 4), 5), forms.bar(high.plus(new Vec3(26, 0,
                        4)), low.plus(end).times(0.5), 4), forms.bar(high.plus(new Vec3(-26, 0, 4)), to.left(low.plus(
                                end).times(0.5)), 4), forms.bar(high.plus(new Vec3(-28, 0, 4)), high.plus(new Vec3(28,
                                        0, 4)), 8)));
    }
}
