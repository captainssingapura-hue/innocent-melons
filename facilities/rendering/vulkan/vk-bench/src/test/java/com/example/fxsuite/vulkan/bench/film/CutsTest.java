package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A film is cut into pieces, each seen its own way, and all of it is some piece's whatever is done. */
class CutsTest {

    private static final double END = 20;

    private final Vec3 head = new Vec3(0, 300, 0);
    private final Camera played = new Camera(new Vec3(0, 300, -900), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0,
            0, 1), 48, 10);
    private final Cut first = new Cut(0, Carrier.PLAYED, new Lens(50, 2.8), 0.6);
    private final Cuts whole = new Cuts(List.of(first));

    private List<Double> begin(final Cuts cuts) {
        return cuts.all().stream().map(Cut::from).toList();
    }

    @Test
    void cutInTwoBothHalvesAreAsItWas() {
        final Cuts two = whole.cut(8, END);
        assertEquals(List.of(first, first.from(8)), two.all());
        assertEquals(0, two.now(7.99));
        assertEquals(1, two.now(8));
        assertEquals(1, two.now(END + 1));
        assertEquals(List.of(0.0, 8.0, 12.0), begin(two.cut(12, END)));
    }

    @Test
    void noPieceIsLeftTooShortToSee() {
        assertSame(whole, whole.cut(0, END));
        assertSame(whole, whole.cut(END, END));
        final Cuts two = whole.cut(8, END);
        assertSame(two, two.cut(8, END));
        assertSame(two, two.cut(8 - Cuts.SHORTEST / 2, END));
    }

    @Test
    void oneTakenOutLeavesNoGap() {
        final Cuts three = whole.cut(8, END).cut(12, END).with(1, first.by(Carrier.ROUND));
        assertEquals(List.of(0.0, 12.0), begin(three.without(1)));
        final Cuts rest = three.without(0);
        assertEquals(List.of(0.0, 12.0), begin(rest));
        assertEquals(Carrier.ROUND, rest.all().getFirst().by());
        assertSame(whole, whole.without(0), "the last one stays");
    }

    @Test
    void aCutIsMovedNoFurtherThanThoseBesideIt() {
        final Cuts three = whole.cut(8, END).cut(12, END);
        assertEquals(List.of(0.0, 9.0, 12.0), begin(three.moved(1, 9, END)));
        assertEquals(12 - Cuts.SHORTEST, begin(three.moved(1, 15, END)).get(1), 1e-9);
        assertEquals(END - Cuts.SHORTEST, begin(three.moved(2, 50, END)).get(2), 1e-9);
        assertSame(three, three.moved(0, 3, END));
    }

    @Test
    void oneChangedBeginsWhenItDid() {
        assertEquals(8, whole.cut(8, END).with(1, first.by(Carrier.AHEAD)).all().get(1).from());
        assertThrows(IllegalArgumentException.class, () -> new Cuts(List.of(first.from(1))));
        assertThrows(IllegalArgumentException.class, () -> new Cuts(List.of(first, first)));
    }

    @Test
    void eachBeginsWithAPictureOfTheFilm() {
        final Cuts each = whole.cut(3.42, END).cut(9.99, END).each(24);
        for (final Cut one : each.all()) {
            assertEquals(Math.rint(one.from() * 24), one.from() * 24, 1e-9);
        }
        final Shots shots = each.with(1, first.by(Carrier.ROUND)).shots(4, 16.0 / 9, at -> 0);
        final int begins = (int) Math.round(3.42 * 24);
        assertEquals(1, shots.now(begins / 24.0), "that picture is its own");
        assertEquals(0, shots.now((begins - 1 + 0.99) / 24.0), "and none before is, to its last");
    }

    @Test
    void aTripodStandsOnWhatIsUnderItAndLooksAfterWhatTheFilmIsOf() {
        final Cuts one = whole.with(0, first.by(Carrier.TRIPOD).stands(new Vec3(30, 2, -40)));
        final Shots shots = one.shots(4, 16.0 / 9, at -> at.x() == 3000 && at.z() == -4000 ? 700 : 0);
        final Camera camera = shots.camera(5, head, 90, played);
        assertEquals(3000, camera.eye().x(), 1e-6);
        assertEquals(900, camera.eye().y(), 1e-6);
        assertEquals(-4000, camera.eye().z(), 1e-6);
        assertTrue(camera.ahead().dot(head.minus(camera.eye()).unit()) > 0.9999);
        assertEquals(new Lens(50, 0).field(16.0 / 9), camera.fieldOfView(), 1e-3);
        assertEquals(2.8, shots.stop(5, 0));
        assertTrue(!one.follow() && one.with(0, first.by(Carrier.BESIDE)).follow());
    }

    @Test
    void anEditIsReadAsItWasWritten() {
        final Edit edit = new Edit(1920, 804, 24, whole.cut(8.125, END).with(1, new Cut(0, Carrier.TRIPOD, new Lens(135,
                1.4), 0.15, new Vec3(-812.25, 3, 77.5))));
        assertEquals(edit, new Edit(edit.lines()));
        assertThrows(IllegalArgumentException.class, () -> new Edit(List.of("something else")));
        assertThrows(IllegalArgumentException.class, () -> new Edit(List.of("edit 1", "colour red")));
    }

    @Test
    void howAPieceIsFlownIsKeptWithIt() {
        final Edit edit = new Edit(1920, 804, 24, new Cuts(List.of(new Cut(0, Carrier.DRONE, new Lens(50, 2), 0.5)
                .flying(new Flying(120, 30, false, List.of(new Waymark(2.5, new Vec3(-10, 12.5, 40)), new Waymark(7,
                        new Vec3(1, 2, 3))))), new Cut(4, Carrier.HELICOPTER, new Lens(200, 4), 0.3))));
        assertEquals(edit, new Edit(edit.lines()));
    }

    @Test
    void aPlaceAtTheMomentOfAnotherTakesItsPlace() {
        final Flying one = new Flying().with(new Waymark(3, new Vec3(1, 2, 3))).with(new Waymark(3.1, new Vec3(4, 5,
                6)));
        assertEquals(List.of(new Waymark(3.1, new Vec3(4, 5, 6))), one.marks());
    }
}
