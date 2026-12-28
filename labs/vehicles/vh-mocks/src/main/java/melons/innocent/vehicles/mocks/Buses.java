package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A city's bus: windows all round it over a low body, two doors on its right, and its number over its windscreen. */
record Buses() implements Look {

    /** How far apart the posts between its windows are, about. */
    private static final double POSTS = 145;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "body");
        final Room saloon = new Room(sheet, "saloon");
        final Room roof = new Room(sheet, "roof");
        final Rolling rolling = new Rolling(sheet);
        final double front = body.front() - 4;
        to.put(Shape.Sort.BODY, "body", new Shell(body.back() + 3, front, new Line(body.low()), new Line(body.high()),
                new Line(new double[] {front - 20, body.half()}, new double[] {front, body.half() - 9}), 1, rolling
                        .arches()).mesh());
        to.box(Shape.Sort.UNDER, "underneath", new Vec3(4 - rolling.in(1), body.low() - 2, body.back() + 20),
                new Vec3(rolling.in(1) - 4, rolling.arches().getFirst().top() + 2, front - 20));
        final double rise = saloon.front() - 14;
        to.put(Shape.Sort.GLASS, "windows", new Loft(new Rib(saloon.back(), saloon.low() - 1, saloon.high() + 1,
                saloon.half() - 1), new Rib(front - 22, saloon.low() - 1, saloon.high() + 1, saloon.half() - 1),
                new Rib(rise, saloon.low() - 1, saloon.high() + 1, saloon.half() - 10), new Rib(saloon.front() + 4,
                        saloon.low() - 1, saloon.low() + 40, saloon.half() - 12)).mesh());
        posts(body, saloon, to);
        above(saloon, roof, to);
        doors(body, saloon, rolling, to);
        ends(body, saloon, to);
        rolling.drawn(to);
    }

    private void posts(final Room body, final Room saloon, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> posts = new ArrayList<>();
        final int many = (int) Math.round((saloon.front() - saloon.back()) / POSTS);
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post < many; post++) {
                final double at = saloon.along((double) post / many);
                posts.add(forms.box(new Vec3(side * (saloon.half() - 4), saloon.low() - 1, at), new Vec3(side * body
                        .half(), saloon.high() + 1, at + (post == 0 ? 26 : 9))));
            }
            posts.add(forms.bar(new Vec3(side * (saloon.half() - 10), saloon.low(), saloon.front() - 6), new Vec3(side
                    * (saloon.half() - 9), saloon.high(), saloon.front() - 14), 8));
        }
        to.put(Shape.Sort.BODY, "posts", posts);
    }

    private void above(final Room saloon, final Room roof, final Shapes to) {
        final double all = roof.half();
        final double front = saloon.front();
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(roof.back(), roof.low() - 4, roof.up(0.5), all, all - 8),
                new Rib(front - 22, roof.low() - 4, roof.up(0.5), all, all - 8), new Rib(front + 2, roof.low() - 4,
                        roof.up(0.35), all - 10, all - 18)).mesh());
        to.box(Shape.Sort.WING, "cooling on its roof", new Vec3(-0.55 * all, roof.up(0.45), roof.along(0.42)),
                new Vec3(0.55 * all, roof.high(), roof.along(0.66)));
        to.box(Shape.Sort.WING, "vent on its roof", new Vec3(-0.35 * all, roof.up(0.45), roof.along(0.16)), new Vec3(
                0.35 * all, roof.up(0.85), roof.along(0.24)));
        to.box(Shape.Sort.LAMP, "its number", new Vec3(-0.6 * all, saloon.high() - 20, front - 12), new Vec3(0.6
                * all, saloon.high() - 2, front - 4));
    }

    /** Each door as two panes with a post between and round them. */
    private void doors(final Room body, final Room saloon, final Rolling rolling, final Shapes to) {
        final Forms forms = new Forms();
        final double all = body.half();
        final double foot = body.low() + 5;
        final double top = saloon.high() - 12;
        final double fore = rolling.arches().getFirst().along() + rolling.arches().getFirst().radius() + 10;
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

    private void ends(final Room body, final Room saloon, final Shapes to) {
        final double all = body.half();
        final double front = body.front();
        final double back = body.back();
        to.box(Shape.Sort.UNDER, "front bumper", new Vec3(-0.9 * all, body.low(), front - 16), new Vec3(0.9 * all,
                body.up(0.22), front));
        to.pair(Shape.Sort.LAMP, "headlamps", new Vec3(0.6 * all, body.up(0.36), front - 12), new Vec3(0.88 * all,
                body.up(0.56), front - 2));
        to.box(Shape.Sort.UNDER, "back bumper", new Vec3(-all, body.low(), back), new Vec3(all, body.up(0.2), back
                + 12));
        to.box(Shape.Sort.UNDER, "engine's grille", new Vec3(-0.55 * all, body.up(0.4), back + 1), new Vec3(0.55
                * all, body.up(0.9), back + 8));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.74 * all, body.up(0.4), back + 1), new Vec3(0.94 * all,
                saloon.low() + 12, back + 14));
    }
}
