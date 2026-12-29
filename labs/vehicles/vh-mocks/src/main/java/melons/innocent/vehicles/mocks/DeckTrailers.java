package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/** A trailer drawn by its bar: a V of beams to an eye, a flat deck on two axles, and a crate made fast on it. */
record DeckTrailers() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room bar = new Room(sheet, "drawbar");
        final Room deck = new Room(sheet, "deck");
        final Room crate = new Room(sheet, "crate");
        final Rolling rolling = new Rolling(sheet);
        final Forms forms = new Forms();
        to.put(Shape.Sort.UNDER, "drawbar", forms.bar(new Vec3(8 - bar.half(), bar.up(0.5), bar.back()), new Vec3(-4,
                bar .up(0.5), bar.front()), 10, bar.tall() - 4), forms.bar(new Vec3(bar.half() - 8, bar.up(0.5),
                        bar.back()), new Vec3(4, bar.up(0.5), bar.front()), 10, bar.tall() - 4));
        final List<Mesh> planks = new ArrayList<>();
        for (int plank = 0; plank < 8; plank++) {
            final double wide = 2 * deck.half() / 8;
            planks.add(forms.box(new Vec3(-deck.half() + wide * plank + 0.8, deck.high() - 5, deck.back()), new
                    Vec3(-deck .half() + wide * (plank + 1) - 0.8, deck.high(), deck.front())));
        }
        to.put(Shape.Sort.LOAD, "deck", planks);
        final List<Mesh> beams = new ArrayList<>();
        for (final double across : new double[] {-1, -0.4, 0.4, 1}) {
            final double middle = across * (deck.half() - 5);
            beams.add(forms.box(new Vec3(middle - 5, Math.abs(across) < 1 ? deck.low() - 8 : deck.low(), deck.back()),
                    new Vec3(middle + 5, deck.high() - 5, deck.front())));
        }
        to.put(Shape.Sort.UNDER, "beams", beams);
        crate(crate, deck, to);
        to.pair(Shape.Sort.TAIL, "tail lamps", new Vec3(0.7 * deck.half(), deck.low() + 2, deck.back() - 2), new
                Vec3(0.92 * deck.half(), deck.high() - 6, deck.back() + 3));
        rolling.across(to, 0, 10);
        rolling.drawn(to);
    }

    /** Posts and rails round a box, and two straps over it. */
    private void crate(final Room crate, final Room deck, final Shapes to) {
        final Forms forms = new Forms();
        final double all = crate.half();
        to.box(Shape.Sort.LOAD, "crate", new Vec3(3 - all, crate.low() + 2, crate.back() + 3), new Vec3(all - 3, crate
                .high() - 1, crate.front() - 3));
        final List<Mesh> posts = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post <= 3; post++) {
                final double at = Math.clamp(crate.along(post / 3.0), crate.back() + 5, crate.front() - 5);
                posts.add(forms.box(new Vec3(side * (all - 4), crate.low(), at - 5), new Vec3(side * all, crate.high(),
                        at + 5)));
            }
        }
        to.put(Shape.Sort.WING, "crate's posts", posts);
        final List<Mesh> straps = new ArrayList<>();
        for (final double share : new double[] {0.17, 0.83}) {
            final double at = crate.along(share);
            straps.add(forms.box(new Vec3(-all, crate.high() - 1, at - 4), new Vec3(all, crate.high() + 0.8, at + 4)));
            for (final int side : new int[] {-1, 1}) {
                straps.add(forms.bar(new Vec3(side * (all + 0.5), crate.high(), at), new Vec3(side * (deck.half() - 3),
                        deck .high(), at), 1.5, 8));
            }
        }
        to.put(Shape.Sort.HITCH, "straps", straps);
    }
}
