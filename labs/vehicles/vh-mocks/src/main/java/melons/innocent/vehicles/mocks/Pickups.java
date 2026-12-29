package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A heavy pickup: a tall bonnet and a cab with four doors, an open bed behind it with sides and a gate, and, where its
 * back wheels are two and two, a wide wing over each pair.
 */
record Pickups() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room cabin = new Room(sheet, "cabin");
        final Room bed = new Room(sheet, "bed");
        final Room under = new Room(sheet, "underneath");
        final Rolling rolling = new Rolling(sheet);
        front(body, cabin, rolling, to);
        cabin(body, cabin, to);
        doors(body, cabin, to);
        bed(bed, rolling, to);
        new Loads().frame(under, to);
        rolling.across(to, 0, 11);
        rolling.drawn(to);
    }

    /** All of its body ahead of its bed, up to its windows. */
    private void front(final Room body, final Room cabin, final Rolling rolling, final Shapes to) {
        final double front = body.front() - 6;
        final double all = body.half();
        to.put(Shape.Sort.BODY, "body", new Shell(body.back(), front, new Line(body.low()), new Line(new double[] {
            cabin.front(), body.high()}, new double[] {front - 20, body.up(0.96)}, new double[] {front, body.up(0.88)}),
                new Line(new double[] {front - 40, all}, new double[] {front, 0.9 * all}), 0.96, List.of(rolling
                        .arches().getFirst())).mesh());
        to.box(Shape.Sort.UNDER, "underneath the bonnet", new Vec3(4 - rolling.in(0), body.low() + 2, cabin.front()
                - 60), new Vec3(rolling.in(0) - 4, rolling.arches().getFirst().top() + 2, front - 8));
        to.box(Shape.Sort.METAL, "front bumper", new Vec3(-0.94 * all, body.low(), body.front() - 18), new Vec3(0.94
                * all, body.up(0.26), body.front()));
        final Forms forms = new Forms();
        final List<Mesh> bars = new ArrayList<>();
        for (int bar = 0; bar < 4; bar++) {
            final double up = body.up(0.36 + 0.12 * bar);
            bars.add(forms.box(new Vec3(-0.62 * all, up, front - 4), new Vec3(0.62 * all, up + 0.07 * body.tall(), front
                    + 3)));
        }
        to.put(Shape.Sort.METAL, "grille", bars);
        to.box(Shape.Sort.UNDER, "behind its grille", new Vec3(-0.64 * all, body.up(0.34), front - 3), new Vec3(0.64
                * all, body.up(0.82), front + 1));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.67 * all, body.up(0.5), front - 6), new Vec3(0.89 * all, body
                .up(0.8), front + 2));
        final List<Mesh> flares = new ArrayList<>();
        final Shell.Arch arch = rolling.arches().getFirst();
        for (final int side : new int[] {-1, 1}) {
            flares.add(forms.guard(new Vec3(side * (all - 3), arch.up(), arch.along()), arch.radius(), new double[] {9,
                5}, -95, 95));
        }
        to.put(Shape.Sort.UNDER, "flares", flares);
    }

    private void cabin(final Room body, final Room cabin, final Shapes to) {
        final double foot = body.high() - 1;
        final double under = cabin.high() - 6;
        final double wide = cabin.half() - 1;
        final double narrow = 0.88 * cabin.half();
        final double hind = cabin.back() + 8;
        final double fore = cabin.front() - 0.95 * cabin.tall();
        to.put(Shape.Sort.GLASS, "windows", new Loft(new Rib(cabin.back() + 1, foot, foot + 0.5, wide), new Rib(hind,
                foot, under, wide, narrow - 2), new Rib(fore, foot, under, wide, narrow - 2), new Rib(cabin.front() - 2,
                        foot, foot + 0.5, wide)).mesh());
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(cabin.back() + 3, under - 1, cabin.high() - 2, narrow, narrow
                - 4), new Rib(hind + 10, under - 1, cabin.high(), narrow, narrow - 6), new Rib(fore - 14, under - 1,
                        cabin.high(), narrow, narrow - 6), new Rib(fore + 3, under - 1, under + 1, narrow, narrow - 3))
                                .mesh());
        final Forms forms = new Forms();
        final List<Mesh> pillars = new ArrayList<>();
        final double door = doorBetween(cabin);
        for (final int side : new int[] {-1, 1}) {
            pillars.add(forms.bar(new Vec3(side * wide, foot, cabin.front() - 2), new Vec3(side * (narrow - 2), under,
                    fore), 6));
            pillars.add(forms.bar(new Vec3(side * wide, foot, door), new Vec3(side * (narrow - 2), under, door), 3,
                    11));
            pillars.add(forms.bar(new Vec3(side * wide, foot, cabin.back() + 9), new Vec3(side * (narrow - 2), under,
                    hind + 5), 5, 15));
        }
        to.put(Shape.Sort.BODY, "pillars", pillars);
        to.pair(Shape.Sort.UNDER, "mirrors", new Vec3(cabin.half() - 2, foot + 6, fore + 6), new Vec3(body.half() + 5,
                foot + 34, fore + 15));
    }

    /** Where the post between its front doors and its back ones is. */
    private double doorBetween(final Room cabin) {
        return cabin.along(0.44);
    }

    private void doors(final Room body, final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final double all = body.half();
        final double door = doorBetween(cabin);
        final List<Mesh> seams = new ArrayList<>();
        final List<Mesh> handles = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double seam : new double[] {cabin.front() - 14, door, cabin.back() + 12}) {
                seams.add(forms.box(new Vec3(side * (all - 2), body.up(0.14), seam - 0.7), new Vec3(side * (all + 0.4),
                        body.up(0.97), seam + 0.7)));
            }
            for (final double handle : new double[] {door + 14, cabin.back() + 26}) {
                handles.add(forms.box(new Vec3(side * (all - 1), body.up(0.76), handle - 9), new Vec3(side * (all + 2),
                        body.up(0.76) + 4, handle + 9)));
            }
        }
        to.put(Shape.Sort.UNDER, "door seams", seams);
        to.put(Shape.Sort.METAL, "door handles", handles);
        to.pair(Shape.Sort.UNDER, "steps", new Vec3(all - 16, body.low() - 9, cabin.back() + 6), new Vec3(all - 1, body
                .low() - 3, cabin.front() - 10));
    }

    private void bed(final Room bed, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = bed.half();
        final double floor = rolling.arches().getLast().top() + 4;
        final Shell side = new Shell(bed.back() + 4, bed.front(), new Line(bed.low()), new Line(bed.high()), new Line(
                3.5), 1, List.of(rolling.arches().getLast()));
        to.put(Shape.Sort.BODY, "bed's sides", forms.moved(side.mesh(), new Vec3(3.5 - all, 0, 0)), forms.moved(side
                .mesh(), new Vec3(all - 3.5, 0, 0)));
        to.put(Shape.Sort.LOAD, "bed", forms.box(new Vec3(7 - all, floor - 5, bed.back() + 6), new Vec3(all - 7, floor,
                bed.front())));
        to.put(Shape.Sort.BODY, "bed's ends", forms.box(new Vec3(7 - all, bed.low(), bed.back() + 4), new Vec3(all - 7,
                bed.high(), bed.back() + 10)), forms.box(new Vec3(7 - all, bed.low(), bed.front() - 5), new Vec3(all
                        - 7, bed.high(), bed.front())));
        to.box(Shape.Sort.METAL, "back bumper", new Vec3(-0.92 * all, bed.low() - 6, bed.back()), new Vec3(0.92 * all,
                bed.low() + 14, bed.back() + 12));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(all - 15, bed.up(0.45), bed.back() + 1), new Vec3(all - 1, bed
                .up(0.92), bed.back() + 6));
        final double reach = rolling.out(-1) + rolling.wide(-1) / 2;
        if (reach > all) {
            wings(all, reach, rolling, to);
        }
    }

    /** Over each pair of its back wheels, as far out as those reach. */
    private void wings(final double all, final double reach, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final Shell.Arch arch = rolling.arches().getLast();
        final List<Mesh> wings = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            wings.add(forms.guard(new Vec3(side * (all + reach + 2) / 2, arch.up(), arch.along()), arch.radius(),
                    new double[] {reach + 2 - all, 7}, -88, 88));
        }
        to.put(Shape.Sort.BODY, "wings over its back wheels", wings);
    }
}
