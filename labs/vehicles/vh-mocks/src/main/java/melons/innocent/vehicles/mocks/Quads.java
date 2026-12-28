package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A quad, the bot astride it: a narrow middle, a guard over each wheel, racks at both ends and boards for feet. */
record Quads() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room under = new Room(sheet, "underneath");
        final Room bars = new Room(sheet, "bars");
        final Room rider = new Room(sheet, "rider");
        final Rolling rolling = new Rolling(sheet);
        middle(body, under, rider, to);
        guards(body, rolling, to);
        ends(body, to);
        hung(under, rolling, to);
        steering(body, bars, to);
        final double board = under.up(0.32);
        final double hind = rolling.along(1) + rolling.radius(1) + 4;
        final double fore = rolling.along(0) - rolling.radius(0) - 4;
        to.pair(Shape.Sort.UNDER, "foot boards", new Vec3(under.half() - 2, board - 4, hind), new Vec3(body.half()
                - 8, board, fore));
        final double seat = rider.along(0.4);
        new Rider(new Vec3(0, body.high(), seat), new Astride(12, new Vec3(bars.half() - 8, bars.high() - 3 - body
                .high(), bars.along(0.5) - seat), new Vec3(30, board - body.high(), (hind + fore) / 2 - 4 - seat), 18))
                        .drawn(to);
        rolling.drawn(to);
    }

    private void middle(final Room body, final Room under, final Room rider, final Shapes to) {
        final double high = body.high();
        to.put(Shape.Sort.BODY, "body", new Loft(new Rib(body.back() + 14, body.low(), high - 9, 16, 13), new Rib(
                rider.back(), body.low() - 4, high - 6, 17, 13), new Rib(rider.front() + 5, body.low() - 6, high - 6,
                        14, 11), new Rib(rider.front() + 18, body.low() - 6, high + 5, 16, 11), new Rib(body.front()
                                - 28, body.low() - 4, high + 4, 18, 13), new Rib(body.front() - 6, body.low(), high
                                        - 12, 17, 14)).mesh());
        to.put(Shape.Sort.SEAT, "seat", new Loft(new Rib(rider.back() - 24, high - 8, high + 2, 12, 10), new Rib(rider
                .along(0.4), high - 8, high - 1, 14, 12), new Rib(rider.front() + 8, high - 8, high + 1, 11, 9))
                        .mesh());
        final Forms forms = new Forms();
        to.put(Shape.Sort.UNDER, "engine and frame", forms.box(new Vec3(-under.half(), under.low(), under.along(0.2)),
                new Vec3(under.half(), under.up(0.8), under.along(0.72))), forms.box(new Vec3(-0.6 * under.half(),
                        under.up(0.1), under.back()), new Vec3(0.6 * under.half(), under.up(0.55), under.front())));
        to.put(Shape.Sort.METAL, "engine's covers", forms.moved(new Turned(Turned.About.ACROSS, 11, 2 * under.half()
                + 5).mesh(), new Vec3(0, under.up(0.45), under.along(0.5))));
        to.put(Shape.Sort.METAL, "exhaust", forms.moved(new Turned(Turned.About.ALONG, 6, 46).mesh(), new Vec3(under
                .half() + 1, under.up(0.86), body.back() + 34)));
    }

    private void guards(final Room body, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> guards = new ArrayList<>();
        for (int axle = 0; axle < 2; axle++) {
            final double in = 15;
            final double over = body.up(0.55) - rolling.radius(axle);
            for (final int side : new int[] {-1, 1}) {
                guards.add(forms.guard(new Vec3(side * (in + body.half()) / 2, rolling.radius(axle), rolling.along(
                        axle)), over, new double[] {body.half() - in, 2.5}, axle == 0 ? -62
                                : -66, axle == 0 ? 60 : 55));
            }
        }
        to.put(Shape.Sort.BODY, "mudguards", guards);
    }

    private void ends(final Room body, final Shapes to) {
        final Forms forms = new Forms();
        final double up = body.high() - 2;
        final List<Mesh> racks = new ArrayList<>();
        for (final double[] rack : new double[][] {{body.back(), body.back() + 44}, {body.front() - 40, body.front()
                - 2}}) {
            for (final double across : new double[] {-36, -18, 0, 18, 36}) {
                racks.add(forms.bar(new Vec3(across, up, rack[0]), new Vec3(across, up, rack[1]), 2.5));
            }
            for (final double along : new double[] {rack[0] + 1.5, rack[1] - 1.5}) {
                racks.add(forms.bar(new Vec3(-37, up, along), new Vec3(37, up, along), 3));
            }
        }
        to.put(Shape.Sort.UNDER, "racks", racks);
        final double front = body.front();
        final double low = body.low() - 12;
        to.put(Shape.Sort.UNDER, "front bar", forms.bar(new Vec3(-20, low, front - 2), new Vec3(20, low, front - 2),
                3.5), forms.bar(new Vec3(-20, low, front - 2), new Vec3(-20, up, front - 3), 3.5), forms.bar(new Vec3(
                        20, low, front - 2), new Vec3(20, up, front - 3), 3.5));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(18, body.up(0.3), front - 14), new Vec3(32, body.up(0.72),
                front - 3));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(16, body.up(0.3), body.back() + 8), new Vec3(27, body.up(0.6),
                body.back() + 15));
    }

    /** What its wheels hang by: two arms to each, and a spring. */
    private void hung(final Room under, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> arms = new ArrayList<>();
        final List<Mesh> springs = new ArrayList<>();
        for (int axle = 0; axle < 2; axle++) {
            final double at = rolling.along(axle);
            for (final int side : new int[] {-1, 1}) {
                final Vec3 hub = new Vec3(side * (rolling.in(axle) + 2), rolling.radius(axle), at);
                for (final double way : new double[] {-12, 12}) {
                    arms.add(forms.bar(new Vec3(side * under.half() * 0.6, under.up(0.2), at + way), hub.minus(new Vec3(
                            0, 7, 0)), 3.5));
                }
                arms.add(forms.bar(new Vec3(side * under.half() * 0.6, under.up(0.55), at), hub.plus(new Vec3(0, 6,
                        0)), 3.5));
                springs.add(forms.bar(new Vec3(side * under.half() * 0.8, under.high() + 6, at), hub.minus(new Vec3(
                        side * 8, 2, 0)), 5.5));
            }
        }
        to.put(Shape.Sort.METAL, "arms", arms);
        to.put(Shape.Sort.SPRING, "springs", springs);
    }

    private void steering(final Room body, final Room bars, final Shapes to) {
        final Forms forms = new Forms();
        final double high = bars.high() - 3;
        final double at = bars.along(0.5);
        final Vec3 bend = new Vec3(13, high, at + 2);
        final Vec3 end = new Vec3(bars.half(), high, at);
        final Vec3 foot = new Vec3(0, body.high() - 4, at + 13);
        to.put(Shape.Sort.METAL, "bars", forms.bar(foot, bend, 3.5), forms.bar(foot, to.left(bend), 3.5), forms.bar(
                to.left(bend), bend, 3), forms.bar(bend, end, 3), forms.bar(to.left(bend), to.left(end), 3));
        final Vec3 grip = new Vec3(bars.half() - 14, high, at + 0.6);
        to.put(Shape.Sort.UNDER, "grips", forms.bar(grip, end, 4.5), forms.bar(to.left(grip), to.left(end), 4.5));
    }
}
