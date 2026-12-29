package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.List;

/** A micro truck: a flat-nosed cab over its front wheels, and a bed with low sides on a frame behind. */
record MicroTrucks() implements Look {

    /** How far its windscreen lies back. */
    private static final double RAKED = 26;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room cabin = new Room(sheet, "cabin");
        final Room under = new Room(sheet, "underneath");
        final Room bed = new Room(sheet, "bed");
        final Rolling rolling = new Rolling(sheet);
        cab(body, rolling, to);
        windows(body, cabin, to);
        front(body, to);
        bed(bed, to);
        to.pair(Shape.Sort.UNDER, "frame", new Vec3(under.half() - 8, under.high() - 12, under.back()), new Vec3(under
                .half(), under.high(), under.front()));
        new Leaves(under.half() + 7, rolling.along(1), rolling.radius(1), under.high() - 4, 52).drawn(to);
        rolling.across(to, 1, 10);
        rolling.drawn(to);
    }

    private void cab(final Room body, final Rolling rolling, final Shapes to) {
        final double front = body.front() - 3;
        to.put(Shape.Sort.BODY, "cab", new Shell(body.back(), front, new Line(body.low()), new Line(new double[] {body
                .back(), body.high()}, new double[] {front - 16, body.high()}, new double[] {front, body.up(0.8)}),
                new Line(new double[] {body.back(), body.half()}, new double[] {front - 20, body.half()}, new double[] {
                    front, 0.9 * body.half()}), 0.96, List.of(rolling.arches().getFirst())).mesh());
        to.box(Shape.Sort.UNDER, "underneath the cab", new Vec3(3 - rolling.in(0), body.low() + 2, body.back() + 4),
                new Vec3(rolling.in(0) - 3, rolling.arches().getFirst().top() + 1, front - 10));
        final Forms forms = new Forms();
        final double all = body.half();
        to.put(Shape.Sort.UNDER, "door seams", forms.box(new Vec3(-all - 0.4, body.up(0.55), -44), new Vec3(2 - all,
                body .high() - 2, -42.6)), forms.box(new Vec3(all - 2, body.up(0.55), -44), new Vec3(all + 0.4,
                        body.high() - 2, -42.6)));
        to.pair(Shape.Sort.METAL, "door handles", new Vec3(all - 1, body.up(0.78), body.back() + 12), new Vec3(all +
                1.5, body.up(0.78) + 3, body.back() + 26));
    }

    private void windows(final Room body, final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final double foot = body.high() - 1;
        final double under = cabin.high() - 5;
        final double wide = cabin.half() - 2;
        final double narrow = 0.9 * cabin.half();
        final double hind = cabin.back() + 6;
        final double fore = cabin.front() - RAKED;
        to.put(Shape.Sort.GLASS, "windows", new Loft(new Rib(cabin.back() + 2, foot, foot + 0.5, wide), new Rib(hind,
                foot, under, wide, narrow - 2), new Rib(fore, foot, under, wide, narrow - 2), new Rib(cabin.front() - 2,
                        foot, foot + 0.5, wide)).mesh());
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(cabin.back(), under - 1, cabin.high() - 2, narrow, narrow - 4),
                new Rib(hind + 8, under - 1, cabin.high(), narrow, narrow - 5), new Rib(fore - 10, under - 1,
                        cabin.high(), narrow, narrow - 5), new Rib(fore + 4, under - 1, under + 1, narrow, narrow -
                                3)).mesh());
        final Vec3 front = new Vec3(wide, foot, cabin.front() - 2);
        final Vec3 frontTop = new Vec3(narrow - 2, under, fore);
        final Vec3 back = new Vec3(wide, foot, cabin.back() + 5);
        final Vec3 backTop = new Vec3(narrow - 2, under, hind + 1);
        to.put(Shape.Sort.BODY, "pillars", forms.bar(front, frontTop, 5), forms.bar(to.left(front), to.left(frontTop),
                5), forms.bar(back, backTop, 6, 14), forms.bar(to.left(back), to.left(backTop), 6, 14));
        to.pair(Shape.Sort.BODY, "mirrors", new Vec3(cabin.half() - 4, foot + 8, fore + 8), new Vec3(body.half() + 1,
                foot + 24, fore + 14));
    }

    private void front(final Room body, final Shapes to) {
        final double all = body.half();
        final double front = body.front();
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-0.93 * all, body.low(), front - 14), new Vec3(0.93 * all,
                body .up(0.24), front));
        to.box(Shape.Sort.UNDER, "grille", new Vec3(-0.4 * all, body.up(0.5), front - 9), new Vec3(0.4 * all, body.up(
                0.62), front - 2));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.5 * all, body.up(0.42), front - 12), new Vec3(0.84 * all, body
                .up(0.66), front - 1.5));
    }

    private void bed(final Room bed, final Shapes to) {
        final Forms forms = new Forms();
        final double all = bed.half();
        final double floor = bed.low() + 5;
        to.put(Shape.Sort.LOAD, "bed", forms.box(new Vec3(-all, bed.low(), bed.back()), new Vec3(all, floor,
                bed.front())), forms.box(new Vec3(-all, floor, bed.back()), new Vec3(3 - all, bed.high(),
                        bed.front())), forms.box( new Vec3(all - 3, floor, bed.back()), new Vec3(all, bed.high(),
                                bed.front())), forms.box(new Vec3( 3 - all, floor, bed.back()), new Vec3(all - 3,
                                        bed.high(), bed.back() + 3)), forms.box( new Vec3(3 - all, floor, bed.front() -
                                                3), new Vec3(all - 3, bed.high() + 22, bed .front())));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.66 * all, bed.low() - 12, bed.back()), new Vec3(0.9 * all, bed
                .low() - 3, bed.back() + 5));
    }
}
