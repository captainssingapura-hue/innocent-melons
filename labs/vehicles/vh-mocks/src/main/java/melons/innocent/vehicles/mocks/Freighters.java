package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aeroplane that carries vehicles: a round hold low over the ground with a ramp under its raised tail, a flight deck
 * full of windows over a blunt nose, wings over it with four engines, a tall fin, and wheels in covers at its sides.
 */
record Freighters() implements Look {

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Room hold = new Room(sheet, "hold");
        final Room deck = new Room(sheet, "flight deck");
        body(hold, deck, new Room(sheet, "nose"), to);
        new Holds(sheet).drawn(to);
        windows(deck, to);
        seats(deck, to);
        new Surfaces(by.wings().get(0), "wing", 0.15).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.11).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.11).drawn(to);
        final String[] each = {"left outer", "left inner", "right inner", "right outer"};
        for (int k = 0; k < each.length; k++) {
            new Propelling(by.propellers().get(k).fan(), each[k] + " propeller", 34, 62).drawn(to);
        }
        engines(sheet, each, to);
        wheels(sheet, to);
    }

    private void round(final Shapes to, final String called, final Hoop... hoops) {
        final List<Hoop> all = List.of(hoops);
        to.put(Shape.Sort.BODY, called, List.of(new Loft(0, all.stream().map(Hoop::foot).toList()).mesh(), new Loft(0,
                all.stream().map(Hoop::side).toList()).mesh(), new Loft(0, all.stream().map(Hoop::top).toList())
                        .mesh()));
    }

    private void body(final Room hold, final Room deck, final Room nose, final Shapes to) {
        final double front = hold.front();
        round(to, "nose", new Hoop(front, hold.low(), 335, hold.half()), new Hoop(deck.front() - 60, 92, 322, 162), new
                Hoop(nose.front() - 38, 112, 292, 112), new Hoop(nose.front(), 150, 242, 48));
        to.put(Shape.Sort.BODY, "flight deck", new Loft(new Rib(front - 60, 330, hold.high() - 1, 150, 96), new
                Rib(front + 40, 330, deck.high(), 158, 98), new Rib(deck.front() - 128, 402, deck.high(), 146,
                        98)).mesh());
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, "fin's foot", new Loft(new Rib(-1_775, 436, 556, 10, 8), new Rib(-1_500, 436, 556, 27,
                25), new Rib(-1_160, 440, 462, 8, 4)).mesh());
        to.put(Shape.Sort.BODY, "wing's middle", forms.box(new Vec3(-172, 440, -300), new Vec3(172, 478, 170)));
        final List<Mesh> covers = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            covers.add(new Loft(side * 235, List.of(new Rib(-430, 150, 190, 12, 8), new Rib(-330, 100, 232, 40, 30), new
                    Rib(160, 100, 232, 40, 30), new Rib(250, 140, 196, 14, 10))).mesh());
        }
        to.put(Shape.Sort.BODY, "wheels' covers", covers);
    }

    /** All round the flight deck, and lower down before those who fly it. */
    private void windows(final Room deck, final Shapes to) {
        final double front = deck.front();
        to.put(Shape.Sort.SCREEN, "windows", new Loft(new Rib(front - 205, 344, 404, 160, 148), new Rib(front - 104,
                340, 412, 156, 140), new Rib(front - 18, 318, 332, 140, 126)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double at : new double[] {front - 204, front - 152, front - 104}) {
                frames.add(forms.bar(new Vec3(side * 160, 338, at), new Vec3(side * 144, 410, at), 6, 9));
            }
            frames.add(forms.bar(new Vec3(side * 140, 412, front - 104), new Vec3(side * 127, 330, front - 18), 7, 7));
            frames.add(forms.bar(new Vec3(side * 48, 413, front - 104), new Vec3(side * 44, 331, front - 18), 6, 6));
        }
        frames.add(forms.bar(new Vec3(-141, 412, front - 104), new Vec3(141, 412, front - 104), 7, 7));
        to.put(Shape.Sort.BODY, "windows' frames", frames);
        to.put(Shape.Sort.GLASS, "lower windows", forms.pane(3, new Vec3(-60, 262, front + 66), new Vec3(60, 262, front
                + 66), new Vec3(74, 300, front + 40), new Vec3(-74, 300, front + 40)));
    }

    private void seats(final Room deck, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double at = side * 62;
            seats.add(forms.box(new Vec3(at - 25, 296, deck.front() - 140), new Vec3(at + 25, 309, deck.front() - 88)));
            seats.add(forms.box(new Vec3(at - 25, 306, deck.front() - 152), new Vec3(at + 25, 382, deck.front() -
                    140)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * 62, 309, deck.front() - 122)).drawn(to);
        }
        to.put(Shape.Sort.CABIN, "deck's floor", forms.box(new Vec3(-150, 250, deck.back()), new Vec3(150, 256, deck
                .front() - 20)));
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, new Vec3(-128, 286, deck.front() - 58), new Vec3(128,
                286, deck.front() - 58), new Vec3(122, 330, deck.front() - 36), new Vec3(-122, 330, deck.front() -
                        36)));
    }

    /** Each hung ahead of the wing, breathing in under its propeller and out under the wing. */
    private void engines(final Sheet sheet, final String[] each, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> cowls = new ArrayList<>();
        final List<Mesh> dark = new ArrayList<>();
        for (final String one : each) {
            final Room room = new Room(sheet, one + " engine");
            final double out = room.middle();
            cowls.add(new Loft(out, List.of(new Rib(room.back() - 120, 432, 462, 16, 16), new Rib(room.back() + 60, 374,
                    468, 44, 40), new Rib(250, 372, 476, 56, 48), new Rib(room.front() - 40, 376, 482, 52, 46), new Rib(
                            room.front(), 396, 472, 38, 36))).mesh());
            dark.add(forms.box(new Vec3(out - 30, 379, room.front() - 40), new Vec3(out + 30, 400, room.front() - 1)));
            dark.add(forms.bar(new Vec3(out, 392, room.back() + 40), new Vec3(out, 396, room.back() - 30), 42));
        }
        to.put(Shape.Sort.BODY, "engines' cowls", cowls);
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
    }

    private void wheels(final Sheet sheet, final Shapes to) {
        for (final String one : new String[] {"left front", "right front", "left hind", "right hind"}) {
            new Wheeled(sheet, one + " wheel").drawn(to);
        }
        final Wheeled nose = new Wheeled(sheet, "nose wheel", true);
        nose.drawn(to);
        final Forms forms = new Forms();
        to.put(Shape.Sort.METAL, "legs", forms.bar(new Vec3(0, 140, 900), nose.hub().plus(new Vec3(0, 48, 0)), 18),
                forms .bar(new Vec3(-39, 98, 904), nose.hub().plus(new Vec3(-39, 0, 0)), 9), forms.bar(new Vec3(39, 98,
                        904), nose.hub().plus(new Vec3(39, 0, 0)), 9), forms.box(new Vec3(-43, 94, 895), new Vec3(43,
                                103, 913)));
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(1_400, 484, 88), new Vec3(1_430, 498, 98));
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-5, 1_138, -1_735), new Vec3(5, 1_148, -1_720)));
    }
}
