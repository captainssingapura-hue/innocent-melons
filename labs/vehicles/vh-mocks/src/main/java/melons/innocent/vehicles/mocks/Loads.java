package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/** What a truck and a trailer have alike: a box with posts, doors behind and lamps under, on a ladder of a frame. */
record Loads() {

    private static final double POSTS = 95;

    void box(final Room box, final Shapes to) {
        final Forms forms = new Forms();
        final double all = box.half();
        to.box(Shape.Sort.LOAD, "box", new Vec3(-all + 2.5, box.low() + 1, box.back() + 3), new Vec3(all - 2.5,
                box.high() - 1, box.front() - 2));
        final List<Mesh> posts = new ArrayList<>();
        final int many = (int) Math.round((box.front() - box.back()) / POSTS);
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post <= many; post++) {
                final double at = Math.clamp(box.along((double) post / many), box.back() + 4, box.front() - 4);
                posts.add(forms.box(new Vec3(side * (all - 5), box.low(), at - 4), new Vec3(side * all, box.high(),
                        at + 4)));
            }
            for (final double rail : new double[] {box.low(), box.high() - 9}) {
                posts.add(forms.box(new Vec3(side * (all - 5), rail, box.back()), new Vec3(side * all, rail + 9, box
                        .front())));
            }
        }
        to.put(Shape.Sort.WING, "box's posts and rails", posts);
        final List<Mesh> bars = new ArrayList<>();
        for (final double across : new double[] {-0.62, -0.2, 0.2, 0.62}) {
            bars.add(forms.box(new Vec3(across * all - 2, box.low() + 8, box.back()), new Vec3(across * all + 2, box
                    .high() - 12, box.back() + 5)));
        }
        to.put(Shape.Sort.UNDER, "doors' bars", bars);
    }

    void frame(final Room frame, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> ladder = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            ladder.add(forms.box(new Vec3(side * (frame.half() - 9), frame.low(), frame.back()), new Vec3(side * frame
                    .half(), frame.high() - 1, frame.front())));
        }
        for (int rung = 0; rung < 7; rung++) {
            final double at = Math.clamp(frame.along(rung / 6.0), frame.back() + 6, frame.front() - 6);
            ladder.add(forms.box(new Vec3(4 - frame.half(), frame.up(0.25), at - 5), new Vec3(frame.half() - 4, frame
                    .up(0.75), at + 5)));
        }
        to.put(Shape.Sort.UNDER, "frame", ladder);
    }

    /** What is under its tail: a bar for whoever runs into it, on two struts, and its lamps. */
    void tail(final Room box, final double under, final Shapes to) {
        final Forms forms = new Forms();
        final double all = box.half() - 6;
        final double at = box.back() + 14;
        to.put(Shape.Sort.UNDER, "tail bar", forms.box(new Vec3(-all, under, at - 5), new Vec3(all, under + 12, at
                + 5)), forms.box(new Vec3(-48, under, at - 4), new Vec3(-40, box.low(), at + 4)), forms.box(new Vec3(40,
                        under, at - 4), new Vec3(48, box.low(), at + 4)));
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(all - 34, under + 14, at - 8), new Vec3(all - 4, under + 26,
                at));
    }

    /** Guards over the wheels of every axle from {@code first} on. */
    void guards(final Rolling rolling, final int first, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> guards = new ArrayList<>();
        for (int axle = first; axle < rolling.arches().size(); axle++) {
            final double in = rolling.in(axle);
            final double out = rolling.out(axle) + rolling.wide(axle) / 2;
            for (final int side : new int[] {-1, 1}) {
                guards.add(forms.guard(new Vec3(side * (in + out) / 2, rolling.radius(axle), rolling.along(axle)),
                        rolling.radius(axle) + 4, new double[] {out - in, 2.5}, -62, 62));
            }
        }
        to.put(Shape.Sort.UNDER, "mudguards", guards);
    }

    /** Two rails along each side, low between the wheels, from {@code back} to {@code front}. */
    void sideRails(final double out, final double foot, final double back, final double front, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> rails = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double up : new double[] {foot, foot + 25}) {
                rails.add(forms.box(new Vec3(side * (out - 4), up, back), new Vec3(side * out, up + 10, front)));
            }
            for (final double post : new double[] {back + 20, front - 24}) {
                rails.add(forms.box(new Vec3(side * (out - 8), foot, post), new Vec3(side * (out - 4), foot + 55, post
                        + 5)));
            }
        }
        to.put(Shape.Sort.METAL, "side rails", rails);
    }
}
