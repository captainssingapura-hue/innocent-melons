package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A boat for calm water: a hull that comes to a stem, a deck in it, and a long cabin of windows under a roof. */
record Boats() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room hull = new Room(sheet, "hull");
        final Room bow = new Room(sheet, "bow");
        final Room keel = new Room(sheet, "keel");
        final Room cabin = new Room(sheet, "cabin");
        hull(hull, bow, to);
        cabin(cabin, to);
        rails(hull, bow, cabin, to);
        final Forms forms = new Forms();
        final double stern = keel.back();
        to.box(Shape.Sort.UNDER, "keel", new Vec3(-keel.half() / 2, keel.low(), stern + 40), new Vec3(keel.half() / 2,
                keel.high() + 3, keel.front()));
        to.put(Shape.Sort.UNDER, "rudder", forms.pane(4, new Vec3(0, keel.low() + 2, stern - 14), new Vec3(0, keel
                .low() + 2, stern + 18), new Vec3(0, hull.up(0.35), stern + 18), new Vec3(0, hull.up(0.35), stern
                        - 10)));
        to.put(Shape.Sort.METAL, "propeller", forms.bar(new Vec3(-22, hull.up(0.12), stern + 28), new Vec3(22, hull
                .up(0.12), stern + 28), 3, 9), forms.bar(new Vec3(0, hull.up(0.12) - 22, stern + 28), new Vec3(0, hull
                        .up(0.12) + 22, stern + 28), 9, 3), forms.moved(new Turned(Turned.About.ALONG, 5, 14).mesh(),
                                new Vec3(0, hull.up(0.12), stern + 30)));
    }

    private void hull(final Room hull, final Room bow, final Shapes to) {
        final double all = hull.half();
        final double front = bow.along(0.6);
        final Rib[] ribs = {new Rib(hull.back(), hull.up(0.3), hull.high(), 0.72 * all, 0.9 * all),
            new Rib(hull.along(0.16), hull.low(), hull.high(), 0.74 * all, all),
            new Rib(hull.along(0.72), hull.low(), hull.high(), 0.74 * all, all),
            new Rib(hull.front(), hull.up(0.08), (hull.high() + bow.high()) / 2, 0.46 * all, 0.84 * all),
            new Rib(front, hull.up(0.3), bow.high() - 4, 0.16 * all, 0.46 * all),
            new Rib(bow.front(), hull.up(0.62), bow.high(), 0.02 * all, 0.05 * all)};
        to.put(Shape.Sort.BODY, "hull", new Loft(ribs).mesh());
        final List<Rib> strake = new ArrayList<>();
        final List<Rib> deck = new ArrayList<>();
        for (final Rib rib : ribs) {
            final double out = rib.highHalf();
            strake.add(new Rib(rib.along(), rib.high() - 15, rib.high() - 7, out + 0.5, out + 1.5));
            deck.add(new Rib(rib.along() + (rib == ribs[0] ? 8 : rib == ribs[5] ? -22 : 0), rib.high() - 2, rib.high()
                    + 1, Math.max(0.5, out - 9)));
        }
        to.put(Shape.Sort.UNDER, "rubbing strake", new Loft(0, strake).mesh());
        to.put(Shape.Sort.DECK, "deck", new Loft(0, deck).mesh());
    }

    private void cabin(final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final double all = cabin.half() - 6;
        final double back = cabin.back() + 25;
        final double front = cabin.front() - 12;
        final double sill = cabin.up(0.38);
        final double under = cabin.high() - 13;
        to.box(Shape.Sort.DECK, "cabin's wall", new Vec3(-all, cabin.low(), back), new Vec3(all, sill, front));
        to.put(Shape.Sort.GLASS, "cabin's windows", new Loft(new Rib(back + 2, sill, under, all - 2), new Rib(front
                - 22, sill, under, all - 2), new Rib(front - 2, sill, sill + 1, all - 2)).mesh());
        final List<Mesh> posts = new ArrayList<>();
        final int many = (int) Math.round((front - back) / 110);
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post < many; post++) {
                final double at = back + 4 + (front - 26 - back) * post / (many - 1);
                posts.add(forms.box(new Vec3(side * (all - 5), sill, at - 4), new Vec3(side * all, under, at + 4)));
            }
            posts.add(forms.bar(new Vec3(side * (all - 3), sill, front - 3), new Vec3(side * (all - 3), under, front
                    - 23), 6));
        }
        posts.add(forms.bar(new Vec3(0, sill, front - 2), new Vec3(0, under, front - 22), 5));
        to.put(Shape.Sort.DECK, "cabin's posts", posts);
        to.put(Shape.Sort.BODY, "cabin's roof", new Loft(new Rib(cabin.back(), under, cabin.high() - 5, cabin.half()
                - 3), new Rib(cabin.back() + 25, under, cabin.high(), cabin.half(), cabin.half() - 8), new Rib(cabin
                        .front() - 25, under, cabin.high(), cabin.half(), cabin.half() - 8), new Rib(cabin.front(),
                                under, cabin.high() - 6, cabin.half() - 8)).mesh());
        to.box(Shape.Sort.LAMP, "cabin's lamp", new Vec3(-6, under + 1, cabin.front() - 6), new Vec3(6, under + 7,
                cabin.front() + 1));
        to.box(Shape.Sort.UNDER, "cabin's door", new Vec3(-32, cabin.low() + 4, back - 1.5), new Vec3(32, under - 8,
                back + 6));
    }

    /** A rail round its bow, on posts, and what it is made fast by. */
    private void rails(final Room hull, final Room bow, final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final double all = hull.half();
        final double deck = (hull.high() + bow.high()) / 2;
        final Vec3[] feet = {new Vec3(0.93 * all, hull.high(), cabin.front() + 25), new Vec3(0.8 * all, deck, hull
                .front()), new Vec3(0.44 * all, bow.high() - 4, bow.along(0.58)), new Vec3(0, bow.high() - 2, bow.along(
                        0.93))};
        final Vec3 up = new Vec3(0, 62, 0);
        final List<Mesh> rails = new ArrayList<>();
        for (int post = 0; post < feet.length; post++) {
            for (final int side : new int[] {-1, 1}) {
                final Vec3 foot = side > 0 ? feet[post] : to.left(feet[post]);
                rails.add(forms.bar(foot, foot.plus(up), 3));
                if (post > 0) {
                    final Vec3 last = side > 0 ? feet[post - 1] : to.left(feet[post - 1]);
                    rails.add(forms.bar(last.plus(up), foot.plus(up), 3));
                    rails.add(forms.bar(last.plus(up.times(0.5)), foot.plus(up.times(0.5)), 2));
                }
            }
        }
        to.put(Shape.Sort.METAL, "rails", rails);
        final List<Mesh> bollards = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final Vec3 at : new Vec3[] {new Vec3(0.3 * all, deck + 8, bow.along(0.25)), new Vec3(0.7 * all, hull
                    .high() + 8, hull.back() + 24)}) {
                bollards.add(forms.moved(new Turned(Turned.About.UP, 5, 18).mesh(), side > 0 ? at : to.left(at)));
            }
        }
        to.put(Shape.Sort.UNDER, "bollards", bollards);
    }
}
