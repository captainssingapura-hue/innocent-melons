package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A city's bus with two floors: windows all round either, a stair's panel between them, two doors on its right. */
record DoubleDeckers() implements Look {

    /** How far apart the posts between its windows are, about. */
    private static final double POSTS = 142;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room saloon = new Room(sheet, "saloon");
        final Room waist = new Room(sheet, "waist");
        final Room upper = new Room(sheet, "upper saloon");
        final Room roof = new Room(sheet, "roof");
        final Rolling rolling = new Rolling(sheet);
        final double front = body.front() - 4;
        to.put(Shape.Sort.BODY, "body", new Shell(body.back() + 3, front, new Line(body.low()), new Line(body.high()),
                new Line(new double[] {front - 20, body.half()}, new double[] {front, body.half() - 9}), 1, rolling
                        .arches()).mesh());
        to.box(Shape.Sort.UNDER, "underneath", new Vec3(4 - rolling.in(1), body.low() - 2, body.back() + 20),
                new Vec3(rolling.in(1) - 4, rolling.arches().getFirst().top() + 2, front - 20));
        windows("lower", saloon, saloon.front(), to);
        windows("upper", upper, upper.front(), to);
        posts("lower", body, saloon, to);
        posts("upper", body, upper, to);
        bands(waist, roof, to);
        doors(body, saloon, rolling, to);
        ends(body, saloon, waist, to);
        rolling.drawn(to);
    }

    private void windows(final String which, final Room of, final double fore, final Shapes to) {
        to.put(Shape.Sort.GLASS, which + " windows", new Loft(new Rib(of.back(), of.low() - 1, of.high() + 1, of.half()
                - 1), new Rib(fore - 18, of.low() - 1, of.high() + 1, of.half() - 1), new Rib(fore, of.low() - 1, of
                        .high() + 1, of.half() - 11)).mesh());
    }

    private void posts(final String which, final Room body, final Room of, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> posts = new ArrayList<>();
        final int many = (int) Math.round((of.front() - of.back()) / POSTS);
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post < many; post++) {
                final double at = of.along((double) post / many);
                posts.add(forms.box(new Vec3(side * (of.half() - 4), of.low() - 1, at), new Vec3(side * body.half(), of
                        .high() + 1, at + (post == 0 ? 30 : 8))));
            }
            posts.add(forms.box(new Vec3(side * (of.half() - 12), of.low(), of.front() - 14), new Vec3(side * (of.half()
                    - 5), of.high(), of.front() - 4)));
        }
        to.put(Shape.Sort.BODY, which + " posts", posts);
    }

    /** What is between its two rows of windows, and over the upper one. */
    private void bands(final Room waist, final Room roof, final Shapes to) {
        for (final Room band : List.of(waist, roof)) {
            final boolean top = band == roof;
            final double all = band.half();
            final double high = top ? band.high() - 3 : band.high();
            to.put(Shape.Sort.BODY, top ? "roof" : "waist", new Loft(new Rib(band.back(), band.low(), high - (top ? 8
                    : 0), all, top ? all - 14 : all), new Rib(band.back() + 25, band.low(), high, all, top ? all - 12
                            : all), new Rib(band.front() - 22, band.low(), high, all, top ? all - 12 : all), new
                                    Rib(band .front(), band.low(), high - (top ? 12 : 0), all - 10, top ? all - 24 :
                                            all - 10)) .mesh());
        }
        to.box(Shape.Sort.WING, "cooling on its roof", new Vec3(-0.4 * roof.half(), roof.high() - 6, roof.along(0.1)),
                new Vec3(0.4 * roof.half(), roof.high(), roof.along(0.26)));
        to.box(Shape.Sort.LAMP, "its number", new Vec3(-0.62 * waist.half(), waist.up(0.3), waist.front() - 4), new
                Vec3( 0.62 * waist.half(), waist.up(0.78), waist.front() + 0.8));
        to.box(Shape.Sort.LAMP, "its number on its side", new Vec3(waist.half() - 2, waist.up(0.3), waist.along(0.78)),
                new Vec3(waist.half() + 0.8, waist.up(0.7), waist.along(0.88)));
    }

    /** Each door as two panes with a post between and round them. */
    private void doors(final Room body, final Room saloon, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = body.half();
        final double foot = body.low() + 5;
        final double top = saloon.high() - 8;
        final double fore = rolling.radius(0) * 1.14 + 10;
        final double middle = (rolling.along(0) + rolling.along(1)) / 2;
        final List<Mesh> panes = new ArrayList<>();
        final List<Mesh> posts = new ArrayList<>();
        for (final double from : new double[] {fore, middle - 65}) {
            for (int leaf = 0; leaf < 2; leaf++) {
                panes.add(forms.box(new Vec3(all - 3, foot + 6, from + 5 + 62 * leaf), new Vec3(all + 0.6, top, from
                        + 59 + 62 * leaf)));
            }
            for (int post = 0; post < 3; post++) {
                posts.add(forms.box(new Vec3(all - 3, foot, from - 1 + 62 * post), new Vec3(all + 1, top + 5, from + 5
                        + 62 * post)));
            }
            posts.add(forms.box(new Vec3(all - 3, top, from), new Vec3(all + 1, top + 5, from + 128)));
        }
        to.put(Shape.Sort.GLASS, "doors", panes);
        to.put(Shape.Sort.UNDER, "doors' frames", posts);
    }

    private void ends(final Room body, final Room saloon, final Room waist, final Shapes to) {
        final double all = body.half();
        final double front = body.front();
        final double back = body.back();
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-0.9 * all, body.low(), front - 16), new Vec3(0.9 * all,
                body.up(0.22), front));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.6 * all, body.up(0.34), front - 12), new Vec3(0.88 * all,
                body.up(0.52), front - 2));
        to.box(Shape.Sort.UNDER, "back bumper", new Vec3(-all, body.low(), back), new Vec3(all, body.up(0.2), back
                + 12));
        // where its engine is there is no window behind
        to.box(Shape.Sort.BODY, "back panel", new Vec3(4 - all, body.high() - 2, back + 2), new Vec3(all - 4,
                waist.low() + 2, back + 14));
        to.box(Shape.Sort.UNDER, "engine's grille", new Vec3(-0.6 * all, body.up(0.4), back + 1), new Vec3(0.6 * all,
                saloon.up(0.3), back + 1.8));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.78 * all, body.up(0.45), back + 0.5), new Vec3(0.95 * all,
                saloon.low() + 22, back + 14));
        to.pair(Shape.Sort.UNDER, "mirrors", new Vec3(all - 10, saloon.up(0.45), saloon.front() + 2), new Vec3(all + 4,
                saloon.up(0.9), saloon.front() + 10));
    }
}
