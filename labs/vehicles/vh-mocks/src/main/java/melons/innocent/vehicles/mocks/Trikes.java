package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A trike, the bot astride it: a motorcycle's front, its engine under its rider, and behind that two wheels on a beam
 * with a tail between them; or, where its sheet has one, an open box over them.
 *
 * @param engine what drives it
 */
record Trikes(InIt engine) implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room bars = new Room(sheet, "bars");
        final Room rider = new Room(sheet, "rider");
        final Rolling rolling = new Rolling(sheet);
        final Motorcycles front = new Motorcycles(Optional.empty());
        front.front(body, bars, rolling, to);
        front.tank(body, rider, to);
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, "front mudguard", forms.guard(new Vec3(0, rolling.radius(0), rolling.along(0)),
                rolling.radius(0) + 2.5, new double[] {rolling.wide(0) + 3, 1.5}, -75, 35));
        final boolean hauls = sheet.blocks().stream().anyMatch(block -> block.name().equals("box"));
        new MotorForm(engine, -1).drawn(to, new Vec3(hauls ? 24 : 30, body.up(0.12), rolling.along(1) + (hauls ? 60
                : -20)));
        frame(front.head(body), body, rolling, to);
        seat(body, rider, to);
        riding(body, bars, rider, to);
        if (hauls) {
            box(new Room(sheet, "box"), new Room(sheet, "underneath"), rolling, to);
        } else {
            tail(new Room(sheet, "tail"), rolling, to);
        }
        rolling.across(to, 1, 11);
        rolling.drawn(to);
    }

    private void frame(final Vec3 head, final Room body, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 foot = new Vec3(13, body.low() + 3, body.along(0.7));
        final Vec3 hind = new Vec3(15, body.low() + 3, body.back() + 8);
        final Vec3 end = new Vec3(20, rolling.radius(1) + 12, rolling.along(1));
        to.put(Shape.Sort.UNDER, "frame", forms.bar(head, foot, 4), forms.bar(head, to.left(foot), 4), forms.bar(foot,
                hind, 4), forms.bar(to.left(foot), to.left(hind), 4), forms.bar(hind, end, 4), forms.bar(to.left(hind),
                        to.left(end), 4), forms.bar(head, new Vec3(0, body.high() - 14, body.back() + 6), 5));
    }

    private void seat(final Room body, final Room rider, final Shapes to) {
        final double high = body.high();
        to.put(Shape.Sort.SEAT, "seat", new Loft(new Rib(body.back(), high - 8, high + 16, 13, 11), new Rib(rider.back()
                - 4, high - 9, high + 2, 15, 13), new Rib(rider.along(0.4), high - 11, high - 1, 15, 13), new Rib(
                        rider.front() - 18, high - 10, high, 9, 7)).mesh());
    }

    /** Its rider, their feet out ahead of them. */
    private void riding(final Room body, final Room bars, final Room rider, final Shapes to) {
        final double at = body.along(0.8);
        final double peg = body.up(0.18);
        to.put(Shape.Sort.UNDER, "pegs", new Forms().bar(new Vec3(-32, peg, at), new Vec3(32, peg, at), 3.5));
        final double seat = rider.along(0.4);
        new Rider(new Vec3(0, body.high(), seat), new Astride(4, new Vec3(bars.half() - 9, bars.high() - 3 - body
                .high(), bars.along(0.5) - seat), new Vec3(26, peg + 2 - body.high(), at - seat), 13)).drawn(to);
    }

    private void tail(final Room tail, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = tail.half();
        to.put(Shape.Sort.BODY, "tail", new Loft(new Rib(tail.back(), tail.up(0.3), tail.up(0.8), 0.7 * all, 0.6
                * all), new Rib(tail.along(0.25), tail.low(), tail.high(), 0.8 * all, 0.7 * all), new Rib(tail.along(
                        0.8), tail.low(), tail.high() - 3, 0.75 * all, 0.6 * all), new Rib(tail.front(), tail.up(0.15),
                                tail.up(0.75), 0.4 * all, 0.35 * all)).mesh());
        final List<Mesh> guards = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            guards.add(forms.guard(new Vec3(side * rolling.out(1), rolling.radius(1), rolling.along(1)),
                    rolling.radius(1) + 6, new double[] {rolling.wide(1) + 5, 2}, -80, 70));
        }
        to.put(Shape.Sort.BODY, "back mudguards", guards);
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.35 * all, tail.up(0.55), tail.back() - 1), new Vec3(0.55 *
                all, tail.up(0.72), tail.back() + 4));
    }

    private void box(final Room box, final Room under, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = box.half();
        final double floor = box.low() + 4;
        final double thick = 3;
        to.put(Shape.Sort.LOAD, "box", forms.box(new Vec3(-all, box.low(), box.back()), new Vec3(all, floor, box
                .front())), forms.box(new Vec3(-all, floor, box.back()), new Vec3(thick - all, box.high(),
                        box.front())),
                forms.box(new Vec3(all - thick, floor, box.back()), new Vec3(all, box.high(), box.front())), forms.box(
                        new Vec3(thick - all, floor, box.back()), new Vec3(all - thick, box.high(), box.back() +
                                thick)),
                forms.box(new Vec3(thick - all, floor, box.front() - thick), new Vec3(all - thick, box.high(), box
                        .front())));
        to.pair(Shape.Sort.UNDER, "underneath", new Vec3(under.half() - 6, under.high() - 9, under.back()), new
                Vec3(under .half(), under.high(), under.front()));
        new Leaves(under.half() + 6, rolling.along(1), rolling.radius(1), under.high(), 46).drawn(to);
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.7 * all, box.low() - 9, box.back()), new Vec3(0.9 * all, box
                .low() - 1, box.back() + 4));
    }
}
