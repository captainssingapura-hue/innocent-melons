package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A car: a body with a bonnet and arches over its wheels, windows between pillars under a roof, bumpers, a grille and
 * lamps.
 *
 * @param boxy   whether it is upright at either end, as one for bad roads is and a van
 * @param flared whether it has flares round its arches
 */
record Cars(boolean boxy, boolean flared) implements Look {

    /** How much a car's sides lean in, to its roof: how wide it is there, for how wide under its windows. */
    private double roof() {
        return boxy ? 0.9 : 0.8;
    }

    /** How far the windscreen lies back, and the window behind. */
    private double raked(final Room cabin) {
        return (boxy ? 0.5 : 1.25) * cabin.tall();
    }

    private double behind(final Room cabin) {
        return (boxy ? 0.15 : 0.95) * cabin.tall();
    }

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room cabin = new Room(sheet, "cabin");
        final Rolling rolling = new Rolling(sheet);
        body(body, cabin, rolling, to);
        ends(body, to);
        windows(body, cabin, to);
        sides(body, cabin, rolling, to);
        rolling.drawn(to);
    }

    private void body(final Room body, final Room cabin, final Rolling rolling, final Shapes to) {
        final double back = body.back() + 3;
        final double front = body.front() - 3;
        final double all = body.half();
        final double nose = body.up(boxy ? 0.82 : 0.66);
        to.put(Shape.Sort.BODY, "body", new Shell(back, front, new Line(new double[] {back, body.up(0.2)},
                new double[] {back + 30, body.low()}, new double[] {front - 30, body.low()}, new double[] {front,
                    body.up(0.14)}), new Line(new double[] {back, body.up(0.9)}, new double[] {Math.min(back + 14,
                            cabin.back() + 1), body.high()}, new double[] {cabin.front(), body.high()}, new double[] {
                                front - 14, (nose + body.high()) / 2 + 2}, new double[] {front, nose}), new Line(
                                        new double[] {back, 0.93 * all}, new double[] {back + 25, all}, new double[] {
                                            front - 45, all}, new double[] {front, 0.86 * all}), 0.95, rolling
                                                    .arches()).mesh());
        // what is seen through its arches, and under it
        final double top = rolling.arches().stream().mapToDouble(Shell.Arch::top).max().orElse(body.low()) + 1;
        to.box(Shape.Sort.UNDER, "underneath", new Vec3(-rolling.in(0) + 3, body.low() - 2, back + 12), new Vec3(
                rolling.in(0) - 3, top, front - 12));
    }

    private void ends(final Room body, final Shapes to) {
        final double all = body.half();
        final double front = body.front();
        final double back = body.back();
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-0.86 * all, body.up(0.06), front - 14), new Vec3(0.86
                * all, body.up(0.28), front));
        to.box(Shape.Sort.UNDER, "back bumper", new Vec3(-0.9 * all, body.up(0.16), back), new Vec3(0.9 * all,
                body.up(0.38), back + 14));
        to.box(Shape.Sort.UNDER, "grille", new Vec3(-0.44 * all, body.up(0.34), front - 9), new Vec3(0.44 * all,
                body.up(boxy ? 0.7 : 0.54), front - 2));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.52 * all, body.up(boxy ? 0.46 : 0.42), front - 12),
                new Vec3(0.83 * all, body.up(boxy ? 0.7 : 0.57), front - 1.5));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.64 * all, body.up(0.52), back + 1), new Vec3(0.91 * all,
                body.up(0.78), back + 12));
    }

    /** The windows as one form, and over its edges the pillars, and the roof. */
    private void windows(final Room body, final Room cabin, final Shapes to) {
        final double foot = body.high() - 1;
        final double under = cabin.high() - 5;
        final double wide = cabin.half() - 2;
        final double narrow = cabin.half() * roof();
        final double hind = cabin.back() + behind(cabin);
        final double fore = cabin.front() - raked(cabin);
        to.put(Shape.Sort.GLASS, "windows", new Loft(new Rib(cabin.back() + 2, foot, foot + 0.5, wide),
                new Rib(hind, foot, under, wide, narrow - 2), new Rib(fore, foot, under, wide, narrow - 2),
                new Rib(cabin.front() - 2, foot, foot + 0.5, wide)).mesh());
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(hind - 5, under - 1, under + 1, narrow, narrow - 3),
                new Rib(hind + 5, under - 1, cabin.high(), narrow, narrow - 5), new Rib(fore - 12, under - 1,
                        cabin.high(), narrow, narrow - 5), new Rib(fore + 3, under - 1, under + 1, narrow, narrow
                                - 3)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> pillars = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            pillars.add(forms.bar(new Vec3(side * wide, foot, cabin.front() - 2), new Vec3(side * (narrow - 2), under,
                    fore), 6));
            pillars.add(forms.bar(new Vec3(side * wide, foot, cabin.back() + 4), new Vec3(side * (narrow - 2), under,
                    hind + 2), 6, boxy ? 10 : 14));
            for (final double post : posts(cabin)) {
                pillars.add(forms.bar(new Vec3(side * wide, foot, post), new Vec3(side * (narrow - 2), under, post), 3,
                        8));
            }
        }
        to.put(Shape.Sort.BODY, "pillars", pillars);
    }

    /** Where the pillars between its side windows are. */
    private double[] posts(final Room cabin) {
        final double fore = cabin.front() - raked(cabin) / 2;
        if (!boxy) {
            return new double[] {fore - 85};
        }
        final int all = (int) ((fore - cabin.back() - 45) / 85);
        final double[] posts = new double[all];
        for (int post = 0; post < all; post++) {
            posts[post] = fore - 85 * (post + 1);
        }
        return posts;
    }

    private void sides(final Room body, final Room cabin, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = body.half();
        final double fore = cabin.front() - raked(cabin) / 2;
        final List<Mesh> seams = new ArrayList<>();
        final List<Mesh> handles = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double seam : new double[] {fore, fore - 85, fore - 165}) {
                seams.add(forms.box(new Vec3(side * (all - 2), Math.max(body.up(0.16), over(seam, rolling)),
                        seam - 0.7), new Vec3(side * (all + 0.4), body.up(0.96),
                                seam + 0.7)));
            }
            for (final double handle : new double[] {fore - 74, fore - 152}) {
                handles.add(forms.box(new Vec3(side * (all - 1), body.up(0.76), handle - 8), new Vec3(side * (all
                        + 1.5), body.up(0.76) + 3, handle + 8)));
            }
        }
        to.put(Shape.Sort.UNDER, "door seams", seams);
        to.put(Shape.Sort.METAL, "door handles", handles);
        to.pair(Shape.Sort.BODY, "mirrors", new Vec3(cabin.half() - 6, body.high() + 3, fore - 5), new Vec3(all,
                body.high() + 15, fore + 5));
        final double hind = rolling.along(1) + rolling.radius(1) * 1.2;
        to.pair(Shape.Sort.UNDER, "sills", new Vec3(0.9 * all, body.low() - 1, hind), new Vec3(all, body.up(0.12),
                rolling.along(0) - rolling.radius(0) * 1.2));
        if (flared) {
            flares(all, rolling, to);
        }
    }

    /** How high a door's seam at {@code along} must begin to be clear of the wheels. */
    private double over(final double along, final Rolling rolling) {
        return rolling.arches().stream().filter(arch -> Math.abs(along - arch.along()) < arch.radius()).mapToDouble(
                Shell.Arch::top).max().orElse(0);
    }

    private void flares(final double all, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> flares = new ArrayList<>();
        for (int axle = 0; axle < rolling.arches().size(); axle++) {
            final Shell.Arch arch = rolling.arches().get(axle);
            for (final int side : new int[] {-1, 1}) {
                flares.add(forms.guard(new Vec3(side * (all - 3), arch.up(), arch.along()), arch.radius(),
                        new double[] {9, 5}, -95, 95));
            }
        }
        to.put(Shape.Sort.UNDER, "flares", flares);
    }
}
