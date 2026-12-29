package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.Optional;

/**
 * A motorcycle, the bot astride it: its engine in its frame, a tank and a seat over it, a fork, a lamp and bars.
 *
 * @param other the engine in it, where that is not its own V twin
 */
record Motorcycles(Optional<InIt> other) implements Look {

    /** How far aside each leg of the fork is, over half its tyre's width. */
    private static final double LEG = 4;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room bars = new Room(sheet, "bars");
        final Room rider = new Room(sheet, "rider");
        final Rolling rolling = new Rolling(sheet);
        other.ifPresentOrElse(engine -> new MotorForm(engine, -1).drawn(to, new Vec3(18, body.up(0.3), rolling.along(
                -1) - 8)), () -> engine(body, rolling, to));
        tank(body, rider, to);
        over(body, rider, to);
        frame(body, rolling, to);
        front(body, bars, rolling, to);
        guards(body, rolling, to);
        final double seat = rider.along(0.45);
        final double peg = pegs(body, rolling, to);
        new Rider(new Vec3(0, body.high(), seat), new Astride(14, new Vec3(bars.half() - 9, bars.high() - 3 - body
                .high(), bars.along(0.5) - seat), new Vec3(20, body.up(0.24) - body.high() + 2, peg - seat), 13))
                        .drawn(to);
        rolling.drawn(to);
    }

    private double middle(final Rolling rolling) {
        return (rolling.along(0) + rolling.along(-1)) / 2 + 3;
    }

    private double pegs(final Room body, final Rolling rolling, final Shapes to) {
        final double at = middle(rolling) - 14;
        to.put(Shape.Sort.UNDER, "pegs", new Forms().bar(new Vec3(-25, body.up(0.24), at), new Vec3(25, body.up(0.24),
                at), 3.5));
        return at;
    }

    private void engine(final Room body, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double at = middle(rolling);
        final double top = body.up(0.42);
        to.put(Shape.Sort.UNDER, "engine", forms.box(new Vec3(-13, body.low() + 2, at - 22), new Vec3(13, top, at
                + 20)), forms.box(new Vec3(-10, body.up(0.12), at - 34), new Vec3(10, top - 2, at - 20)));
        final Vec3 crank = new Vec3(0, top - 6, at);
        final Vec3 fore = new Vec3(0, body.up(0.78), at + 20);
        final Vec3 hind = new Vec3(0, body.up(0.8), at - 15);
        final Mesh[] fins = new Mesh[10];
        for (int fin = 0; fin < fins.length; fin++) {
            final Vec3 to2 = fin % 2 == 0 ? fore : hind;
            final double share = 0.3 + 0.13 * (fin / 2);
            final Vec3 one = crank.plus(to2.minus(crank).times(share));
            fins[fin] = forms.bar(one, one.plus(to2.minus(crank).unit().times(2)), 21, 18);
        }
        to.put(Shape.Sort.METAL, "cylinders' fins", fins);
        to.put(Shape.Sort.UNDER, "cylinders", forms.bar(crank, fore, 16, 14), forms.bar(crank, hind, 16, 14));
        to.put(Shape.Sort.METAL, "engine's covers", forms.moved(new Turned(Turned.About.ACROSS, 11, 32).mesh(),
                new Vec3(0, body.up(0.24), at)), forms.moved(new Turned(Turned.About.ACROSS, 8, 30).mesh(), new Vec3(0,
                        body.up(0.26), at - 23)));
        final double low = body.up(0.14);
        final double end = rolling.along(-1) - 8;
        to.put(Shape.Sort.METAL, "exhaust", forms.bar(fore.plus(new Vec3(8, -6, 6)), new Vec3(16, low, at + 24), 4.5),
                forms.bar(new Vec3(16, low, at + 25), new Vec3(17, low, at - 38), 4.5), forms.bar(new Vec3(18, low, at
                        - 36), new Vec3(18, low + 14, end), 9));
    }

    /** Its tank, under its rider's arms. */
    void tank(final Room body, final Room rider, final Shapes to) {
        final double fore = body.front() - 5;
        final double hind = rider.front() - 22;
        final double high = body.high();
        to.put(Shape.Sort.BODY, "tank", new Loft(new Rib(hind, high - 14, high - 2, 9, 7), new Rib(hind + 12, high
                - 19, high + 4, 12, 9), new Rib(fore - 14, high - 20, high + 8, 14, 10), new Rib(fore, high - 14, high
                        + 3, 9, 6)).mesh());
    }

    /** Its seat and its tail. */
    private void over(final Room body, final Room rider, final Shapes to) {
        final double hind = rider.front() - 22;
        final double high = body.high();
        to.put(Shape.Sort.SEAT, "seat", new Loft(new Rib(body.back() + 28, high - 6, high + 3, 9, 7), new Rib(rider
                .back() - 8, high - 9, high + 1, 12, 10), new Rib(rider.along(0.4), high - 11, high - 1, 14, 12),
                new Rib(hind + 3, high - 10, high, 9, 7)).mesh());
        to.put(Shape.Sort.BODY, "tail", new Loft(new Rib(body.back() + 3, high - 9, high - 2, 5), new Rib(body.back()
                + 30, high - 16, high - 5, 9), new Rib(rider.back() + 5, high - 20, high - 9, 11)).mesh());
        to.box(Shape.Sort.TAIL, "tail lamp", new Vec3(-5, high - 10, body.back()), new Vec3(5, high - 4, body.back()
                + 5));
    }

    private void frame(final Room body, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double at = middle(rolling);
        final Vec3 head = head(body);
        final double pivot = at - 34;
        final double aside = rolling.wide(-1) / 2 + 4;
        final Vec3 hub = new Vec3(aside, rolling.radius(-1), rolling.along(-1));
        final Vec3 hinge = new Vec3(aside, body.up(0.34), pivot);
        final Vec3 under = new Vec3(9, body.high() - 14, rolling.along(-1) + 22);
        final Vec3 foot = new Vec3(9, body.low() + 4, at + 22);
        to.put(Shape.Sort.UNDER, "frame", forms.bar(head, foot, 4), forms.bar(to.left(new Vec3(-head.x(), head.y(),
                head.z())), to.left(foot), 4), forms.bar(head, new Vec3(0, body.high() - 17, pivot), 6), forms.bar(
                        new Vec3(9, body.high() - 17, pivot), hinge, 4), forms.bar(new Vec3(-9, body.high() - 17,
                                pivot), to.left(hinge), 4), forms.bar(new Vec3(9, body.high() - 17, pivot + 5), under,
                                        3.5), forms.bar(new Vec3(-9, body.high() - 17, pivot + 5), to.left(under),
                                                3.5));
        to.put(Shape.Sort.METAL, "swinging arm", forms.bar(hinge, hub, 4, 6), forms.bar(to.left(hinge), to.left(hub),
                4, 6), forms.bar(new Vec3(-aside, hinge.y(), pivot), new Vec3(aside, hinge.y(), pivot), 5));
        final Vec3 low = hub.plus(new Vec3(1, 4, 9));
        to.put(Shape.Sort.SPRING, "back springs", forms.bar(low, under, 5), forms.bar(to.left(low), to.left(under), 5));
    }

    /** Where its fork turns. */
    Vec3 head(final Room body) {
        return new Vec3(0, body.high() + 3, body.front() + 1);
    }

    /** Its fork, its bars and its lamp. */
    void front(final Room body, final Room bars, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double aside = rolling.wide(0) / 2 + LEG;
        final Vec3 hub = new Vec3(aside, rolling.radius(0), rolling.along(0));
        final Vec3 top = new Vec3(aside, bars.low() - 2, bars.front() + 4);
        final Vec3 half = hub.plus(top).times(0.5);
        to.put(Shape.Sort.METAL, "fork", forms.bar(hub, top, 4), forms.bar(to.left(hub), to.left(top), 4));
        to.put(Shape.Sort.UNDER, "fork's sliders", forms.bar(hub, half, 6), forms.bar(to.left(hub), to.left(half), 6),
                forms.bar(to.left(top), top, 5), forms.bar(head(body), top.minus(new Vec3(aside, 0, 0)), 7));
        final double high = bars.high() - 3;
        final double at = bars.along(0.5);
        final Vec3 bend = new Vec3(14, high, at + 3);
        final Vec3 end = new Vec3(bars.half(), high, at);
        to.put(Shape.Sort.METAL, "bars", forms.bar(top.minus(new Vec3(4, 0, 0)), bend, 3), forms.bar(to.left(top.minus(
                new Vec3(4, 0, 0))), to.left(bend), 3), forms.bar(to.left(bend), bend, 3), forms.bar(bend, end, 3),
                forms.bar(to.left(bend), to.left(end), 3));
        final Vec3 grip = new Vec3(bars.half() - 14, high, at + 0.6);
        to.put(Shape.Sort.UNDER, "grips", forms.bar(grip, end, 4.5), forms.bar(to.left(grip), to.left(end), 4.5));
        final Vec3 lamp = new Vec3(0, bars.low() - 8, bars.front() + 12);
        to.put(Shape.Sort.UNDER, "headlamp's shell", forms.moved(new Turned(Turned.About.ALONG, 9, 12).mesh(), lamp));
        to.put(Shape.Sort.LAMP, "headlamp", forms.moved(new Turned(Turned.About.ALONG, 8, 2).mesh(), lamp.plus(
                new Vec3(0, 0, 7))));
    }

    private void guards(final Room body, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, "front mudguard", forms.guard(new Vec3(0, rolling.radius(0), rolling.along(0)),
                rolling.radius(0) + 2.5, new double[] {rolling.wide(0) + 3, 1.5}, -75, 35));
        final double over = Math.min(rolling.radius(-1) + 6, body.high() - 14 - rolling.radius(-1));
        to.put(Shape.Sort.BODY, "back mudguard", forms.guard(new Vec3(0, rolling.radius(-1), rolling.along(-1)), over,
                new double[] {rolling.wide(-1) + 3, 1.5}, -75, 40));
    }
}
