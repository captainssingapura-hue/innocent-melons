package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck with its engine ahead of its cab, as American ones have it: a long bonnet between two wings, a bumper as
 * wide as they are, a cab behind that, with a tall roof over a bed where it is long enough, and pipes standing up
 * behind; and a body, where it has one of its own.
 */
record Bonneted() implements Look {

    /** How long a cab is with nothing behind its seats, and how high its windows begin and its lower roof is. */
    private static final double DAY = 154;
    private static final double SILL = 202;
    private static final double ROOF = 280;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room cab = new Room(sheet, "cab");
        final Room frame = new Room(sheet, "frame");
        final Room bonnet = new Room(sheet, "bonnet");
        final Room tanks = new Room(sheet, "right tanks");
        final Rolling rolling = new Rolling(sheet);
        final Loads loads = new Loads();
        nose(bonnet, cab, rolling, to);
        cab(cab, to);
        windows(cab, to);
        roof(cab, to);
        under(cab, tanks, to);
        loads.frame(frame, to);
        loads.guards(rolling, 1, to);
        if (sheet.blocks().stream().anyMatch(block -> block.name().equals("body"))) {
            final Room body = new Room(sheet, "body");
            loads.box(body, to);
            loads.tail(body, frame.low() - 22, to);
        } else {
            to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(frame.half() - 14, frame.up(0.3), frame.back() - 1), new
                    Vec3( frame.half() - 2, frame.up(0.75), frame.back() + 3));
        }
        rolling.across(to, 0, 18);
        rolling.drawn(to);
    }

    private void nose(final Room bonnet, final Room cab, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double front = bonnet.front() - 11;
        final double foot = 94;
        to.put(Shape.Sort.BODY, "bonnet", new Loft(new Rib(cab.front() - 2, foot, bonnet.high(), 0.93 * cab.half(), 0.84
                * cab.half()), new Rib(cab.front() + 60, foot, bonnet.high() - 9, 0.8 * cab.half(), 0.72 * cab.half()),
                new Rib(front - 14, foot, bonnet.up(0.79), 0.68 * cab.half(), 0.6 * cab.half()), new Rib(front, foot,
                        bonnet.up(0.7), 0.64 * cab.half(), 0.56 * cab.half())).mesh());
        final Shell.Arch arch = rolling.arches().getFirst();
        final double out = bonnet.half();
        final double in = rolling.in(0) - 8;
        final List<Mesh> wings = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            wings.add(forms.guard(new Vec3(side * (in + out) / 2, arch.up(), 0), arch.radius() + 3, new double[] {out
                    - in, 8}, -62, 84));
            // from the wing down to the bumper, its lamp in it
            wings.add(new Loft(side * (in + out) / 2, List.of(new Rib(arch.radius() + 2, 74, 122, (out - in) / 2),
                    new Rib(front - 5, 74, 116, (out - in) / 2 - 3))).mesh());
        }
        to.put(Shape.Sort.BODY, "wings", wings);
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(in + 8, 86, front - 7), new Vec3(out - 7, 112, front - 1));
        to.box(Shape.Sort.METAL, "front bumper", new Vec3(-out, bonnet.low(), bonnet.front() - 24), new Vec3(out, 74,
                bonnet.front()));
        final List<Mesh> bars = new ArrayList<>();
        final double half = 0.52 * cab.half();
        for (int bar = 0; bar < 7; bar++) {
            final double across = half * (bar / 3.0 - 1);
            bars.add(forms.box(new Vec3(across - 2.5, 82, front - 2), new Vec3(across + 2.5, bonnet.up(0.66), front
                    + 4)));
        }
        to.put(Shape.Sort.METAL, "grille", bars);
        to.box(Shape.Sort.UNDER, "behind its grille", new Vec3(-half - 2, 78, front - 4), new Vec3(half + 2, bonnet.up(
                0.68), front + 1));
    }

    private void cab(final Room cab, final Shapes to) {
        final Forms forms = new Forms();
        final double all = cab.half() - 2;
        to.box(Shape.Sort.BODY, "cab", new Vec3(-all, cab.low(), day(cab)), new Vec3(all, SILL, cab.front()));
        if (sleeps(cab)) {
            to.box(Shape.Sort.BODY, "sleeper", new Vec3(-all, cab.low() + 4, cab.back()), new Vec3(all, ROOF - 2, day(
                    cab)));
            to.pair(Shape.Sort.GLASS, "sleeper's windows", new Vec3(all - 2, 214, cab.back() + 30), new Vec3(all + 0.6,
                    262, cab.back() + 92));
            to.pair(Shape.Sort.UNDER, "lockers", new Vec3(all - 2, cab.low() + 14, cab.back() + 18), new Vec3(all + 0.6,
                    cab.low() + 52, cab.back() + 100));
        }
        final List<Mesh> seams = new ArrayList<>();
        final List<Mesh> handles = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double seam : new double[] {cab.front() - 14, day(cab) + 14}) {
                seams.add(forms.box(new Vec3(side * (all - 2), cab.low() + 8, seam - 0.8), new Vec3(side * (all + 0.5),
                        SILL, seam + 0.8)));
            }
            handles.add(forms.box(new Vec3(side * (all - 1), SILL - 26, day(cab) + 20), new Vec3(side * (all + 2), SILL
                    - 21, day(cab) + 40)));
        }
        to.put(Shape.Sort.UNDER, "door seams", seams);
        to.put(Shape.Sort.METAL, "door handles", handles);
    }

    private boolean sleeps(final Room cab) {
        return cab.front() - cab.back() > DAY + 30;
    }

    /** Where its doors end, and its bed begins if it has one. */
    private double day(final Room cab) {
        return sleeps(cab) ? cab.front() - DAY : cab.back();
    }

    private void windows(final Room cab, final Shapes to) {
        final Forms forms = new Forms();
        final double foot = SILL;
        final double top = 272;
        final double all = cab.half() - 3;
        final double back = day(cab);
        final double fore = cab.front() - 2;
        to.put(Shape.Sort.GLASS, "windows", new Loft(new Rib(back + (sleeps(cab) ? -2 : 3), foot - 1, top, all, all -
                7), new Rib(fore - 34, foot - 1, top, all, all - 7), new Rib(fore, foot - 1, foot, all - 5)).mesh());
        final List<Mesh> posts = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            posts.add(forms.bar(new Vec3(side * (all - 5), foot, fore), new Vec3(side * (all - 9), top, fore - 34),
                    7));
            posts.add(forms.bar(new Vec3(side * (all - 1), foot, back + 7), new Vec3(side * (all - 8), top, back + 7),
                    5, 15));
        }
        posts.add(forms.bar(new Vec3(0, foot, fore + 0.5), new Vec3(0, top, fore - 33.5), 4));
        if (!sleeps(cab)) {
            posts.add(forms.box(new Vec3(5 - all, foot - 1, back), new Vec3(all - 5, foot + 18, back + 5)));
        }
        to.put(Shape.Sort.BODY, "posts", posts);
        final List<Mesh> mirrors = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            mirrors.add(forms.box(new Vec3(side * (cab.half() + 4), 204, fore - 26), new Vec3(side * (cab.half() + 21),
                    262, fore - 16)));
            mirrors.add(forms.bar(new Vec3(side * (cab.half() - 6), 212, fore - 21), new Vec3(side * (cab.half() + 6),
                    212, fore - 21), 3));
            mirrors.add(forms.bar(new Vec3(side * (cab.half() - 10), 256, fore - 26), new Vec3(side * (cab.half() + 6),
                    254, fore - 21), 3));
        }
        to.put(Shape.Sort.UNDER, "mirrors", mirrors);
    }

    private void roof(final Room cab, final Shapes to) {
        final double all = cab.half();
        final double fore = cab.front() - 30;
        if (sleeps(cab)) {
            to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(cab.back(), 271, cab.high(), all - 2, all - 9), new Rib(
                    fore - 122, 271, cab.high(), all - 3, all - 9), new Rib(fore - 40, 271, cab.high() - 58, all - 5,
                            all - 14), new Rib(fore, 270, 284, all - 8, all - 16)).mesh());
            to.box(Shape.Sort.GLASS, "roof's window", new Vec3(0.2 * all - all, cab.high() - 76, fore - 112), new Vec3(
                    0.8 * all, cab.high() - 44, fore - 62));
        } else {
            to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(cab.back(), 271, cab.high() - 4, all - 8, all - 14),
                    new Rib(fore - 30, 271, cab.high(), all - 8, all - 14), new Rib(fore + 2, 270, 277, all - 8, all
                            - 14)).mesh());
        }
        final Forms forms = new Forms();
        final List<Mesh> lamps = new ArrayList<>();
        for (int lamp = -2; lamp <= 2; lamp++) {
            lamps.add(forms.box(new Vec3(lamp * 24 - 4, 280, fore - 12), new Vec3(lamp * 24 + 4, 288, fore - 3)));
        }
        to.put(Shape.Sort.LAMP, "roof's lamps", lamps);
    }

    /** Its tanks, a step into its cab by either, and the pipes that stand up behind that. */
    private void under(final Room cab, final Room tanks, final Shapes to) {
        final Forms forms = new Forms();
        final double radius = tanks.tall() / 2 - 1;
        final List<Mesh> drums = new ArrayList<>();
        final List<Mesh> steps = new ArrayList<>();
        final List<Mesh> pipes = new ArrayList<>();
        final double hind = tanks.back() + 0.46 * (tanks.front() - tanks.back());
        for (final int side : new int[] {-1, 1}) {
            drums.add(forms.moved(new Turned(Turned.About.ALONG, radius, hind - tanks.back()).mesh(), new Vec3(side
                    * (tanks.middle() + tanks.half() - radius), tanks.up(0.5), (hind + tanks.back()) / 2)));
            for (int step = 0; step < 2; step++) {
                steps.add(forms.box(new Vec3(side * 60, tanks.low() + 4 + 32 * step, hind + 8), new Vec3(side * (tanks
                        .middle() + tanks.half() - 3 - 5 * step), tanks.low() + 9 + 32 * step, Math.min(tanks.front(),
                                cab.front() - 52) - 4)));
            }
            pipes.add(forms.moved(new Turned(Turned.About.UP, 7.5, 0.93 * cab.high() - 88).mesh(), new Vec3(side * (cab
                    .half() - 14), (0.93 * cab.high() + 88) / 2, cab.back() - 13)));
        }
        to.put(Shape.Sort.METAL, "tanks", drums);
        to.put(Shape.Sort.UNDER, "steps", steps);
        to.put(Shape.Sort.METAL, "pipes", pipes);
    }
}
