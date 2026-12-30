package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A small quick helicopter on two rotors, one over the other: a broad nose with two seats side by side, a hull that
 * narrows behind them, an engine and a short plain wing on either side, and a tail with a fin at its end and a plate at
 * each end of its tailplane. It has no rotor at its tail. Its rotors are {@link Bladed}, the blades of one standing
 * between the other's.
 */
record Coaxials() implements Look {

    /** How high its nose is widest, and how far out that is. */
    private static final double BELT = 180;
    private static final double WIDE = 100;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.ByCoaxial by = (Carried.ByCoaxial) sheet.carried();
        hull(new Room(sheet, "hull"), new Room(sheet, "gearbox"), to);
        final Room cockpit = new Room(sheet, "cockpit");
        nose(cockpit, to);
        frames(cockpit, to);
        seats(cockpit, to);
        new Nacelles(new Room(sheet, "right engine"), 50, 40, 120).drawn(to);
        wings(new Room(sheet, "right wing"), to);
        tail(sheet, to);
        wheels(sheet, to);
        final Forms forms = new Forms();
        to.put(Shape.Sort.METAL, "rotors' shaft", forms.bar(new Vec3(0, 318, 0), new Vec3(0, by.upper().fan().at().up()
                * 100 - 6, 0), 20), forms.bar(new Vec3(0, 322, 0), new Vec3(0, by.lower().fan().at().up() * 100 - 4, 0),
                        38));
        new Bladed(by.upper().fan(), "upper rotor", Math.PI / 3).drawn(to);
        new Bladed(by.lower().fan(), "lower rotor", 0).drawn(to);
    }

    /** From its tail to its cockpit, and what its rotors stand on. */
    private void hull(final Room hull, final Room gears, final Shapes to) {
        final double low = hull.low();
        final double high = hull.high();
        to.put(Shape.Sort.BODY, "hull", new Loft(new Rib(hull.back(), 110, 240, 30, 28), new Rib(-190, low + 6, high
                - 8, 58, 46), new Rib(-40, low, high, 72, 58), new Rib(hull.front(), low + 2, high, 74, 60)).mesh());
        to.put(Shape.Sort.CABIN, "gearbox", new Loft(new Rib(gears.back(), 250, gears.low() + 4, 24, 18), new Rib(-70,
                250, gears.high() - 4, 43, 27), new Rib(30, 250, gears.high(), 44, 27), new Rib(gears.front(), 250,
                        gears.low() + 8, 32, 22)).mesh());
    }

    /** Its nose under its windows, the windows, and the roof over them. */
    private void nose(final Room cockpit, final Shapes to) {
        final double at = cockpit.back();
        final double front = cockpit.front();
        final double low = cockpit.low();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(at, low, BELT, 74, 76), new Rib(at + 70, low, BELT, 80, 98),
                new Rib(at + 200, low + 3, BELT, 84, WIDE), new Rib(at + 296, low + 14, BELT - 12, 72, 86), new
                        Rib(front - 24, low + 30, BELT - 32, 48, 58), new Rib(front, low + 44, BELT - 46, 26,
                                32)).mesh());
        to.put(Shape.Sort.BODY, "shoulders", new Loft(new Rib(at, BELT, 268, 76, 58), new Rib(at + 70, BELT, 268, 97,
                66)).mesh());
        to.put(Shape.Sort.SCREEN, "windows", new Loft(new Rib(at + 70, BELT, 266, 97, 65), new Rib(at + 180, BELT, 262,
                98, 65), new Rib(at + 292, BELT - 12, BELT - 4, 85, 74)).mesh());
        to.put(Shape.Sort.BODY, "cockpit's roof", new Loft(new Rib(at, 262, cockpit.high(), 60, 44), new Rib(at + 90,
                262, cockpit.high(), 67, 52), new Rib(at + 186, 257, 266, 67, 56)).mesh());
    }

    /** What its windows are held by, its doors' edges, and its lamps. */
    private void frames(final Room cockpit, final Shapes to) {
        final double at = cockpit.back();
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>(List.of(forms.bar(new Vec3(0, 262, at + 182), new Vec3(0, BELT - 4, at
                + 292), 7, 6)));
        final List<Mesh> edges = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            frames.add(forms.bar(new Vec3(side * 65, 262, at + 180), new Vec3(side * 78, BELT - 5, at + 292), 7, 7));
            frames.add(forms.bar(new Vec3(side * 65, 262, at + 180), new Vec3(side * 98, BELT - 1, at + 192), 6, 8));
            frames.add(forms.bar(new Vec3(side * 66, 265, at + 74), new Vec3(side * 98, BELT - 1, at + 74), 6, 8));
            edges.add(forms.bar(new Vec3(side * 98, BELT, at + 74), new Vec3(side * 82, 88, at + 80), 2.4, 3));
            edges.add(forms.bar(new Vec3(side * 99, BELT, at + 192), new Vec3(side * 85, 88, at + 180), 2.4, 3));
            edges.add(forms.bar(new Vec3(side * 82, 88, at + 80), new Vec3(side * 85, 88, at + 180), 2.4, 3));
        }
        to.put(Shape.Sort.BODY, "windows' frame", frames);
        to.put(Shape.Sort.UNDER, "doors' edges", edges);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(18, 100, cockpit.front() - 26), new Vec3(34, 112, cockpit.front()
                - 9));
    }

    /** Two side by side, and what is before them. */
    private void seats(final Room cockpit, final Shapes to) {
        final double at = cockpit.back();
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            seats.add(forms.box(new Vec3(side * 45 - 23, 118, at + 122), new Vec3(side * 45 + 23, 130, at + 172)));
            seats.add(forms.box(new Vec3(side * 45 - 23, 128, at + 112), new Vec3(side * 45 + 23, 212, at + 123)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * 45, 130, at + 141)).drawn(to);
        }
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, new Vec3(-74, 156, at + 226), new Vec3(74, 156, at
                + 226), new Vec3(68, 187, at + 238), new Vec3(-68, 187, at + 238)));
    }

    /** Short, thick at its root and thinner to its tip, with nothing hung under it. */
    private void wings(final Room right, final Shapes to) {
        final List<Mesh> wings = new ArrayList<>();
        final List<Mesh> tips = new ArrayList<>();
        final double middle = right.up(0.5);
        for (final int side : new int[] {-1, 1}) {
            wings.add(new Loft(side * right.middle(), List.of(new Rib(right.back(), middle - 2, middle + 2, right
                    .half()), new Rib(right.along(0.6), right.low(), right.high(), right.half()), new Rib(right.along(
                            0.9), right.low() + 4, right.high() - 4, right.half()), new Rib(right.front(), middle - 3,
                                    middle + 3, right.half()))).mesh());
            tips.add(new Forms().box(new Vec3(side * (right.middle() + right.half()) - 2, middle - 13, right.back() +
                    6), new Vec3(side * (right.middle() + right.half()) + 2, middle + 13, right.front() - 6)));
        }
        to.put(Shape.Sort.BODY, "wings", wings);
        to.put(Shape.Sort.UNDER, "wings' tips", tips);
    }

    /** Its boom, the fin at its end, its tailplane with a plate at either end, and the rudders' edges on them. */
    private void tail(final Sheet sheet, final Shapes to) {
        final Room boom = new Room(sheet, "tail boom");
        final Room fin = new Room(sheet, "fin");
        final Room plane = new Room(sheet, "tailplane");
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, "tail boom", new Loft(new Rib(boom.back(), 172, boom.high(), 13, 11), new Rib(boom
                .front(), boom.low(), boom.high(), 32, 30)).mesh());
        to.put(Shape.Sort.BODY, "fin", new Loft(new Rib(fin.back(), 236, fin.high(), 3, 2), new Rib(-815, 150,
                fin.high() - 4, 8, 5), new Rib(-770, fin.low(), 316, 11, 6), new Rib(fin.front(), 146, 248, 12,
                        8)).mesh());
        to.put(Shape.Sort.BODY, "tailplane", new Loft(new Rib(plane.back(), 243, 247, plane.half()), new Rib(plane
                .along(0.65), plane.low(), plane.high(), plane.half()), new Rib(plane.front(), 243, 248, plane.half()))
                .mesh());
        final List<Mesh> plates = new ArrayList<>();
        final List<Mesh> edges = new ArrayList<>(List.of(forms.bar(new Vec3(0, 158, -818), new Vec3(0, 342, -838), 3,
                17)));
        for (final int side : new int[] {-1, 1}) {
            final Room plate = new Room(sheet, side < 0 ? "left end plate" : "right end plate");
            plates.add(new Loft(plate.middle(), List.of(new Rib(plate.back(), 206, plate.high(), 2), new
                    Rib(plate.along( 0.45), plate.low(), plate.high() - 4, plate.half()), new Rib(plate.front(), 178,
                            262, 2))).mesh());
            edges.add(forms.bar(new Vec3(plate.middle(), 186, plate.along(0.3)), new Vec3(plate.middle(), 300, plate
                    .along(0.26)), 3, 9));
        }
        to.put(Shape.Sort.BODY, "end plates", plates);
        to.put(Shape.Sort.UNDER, "rudders' edges", edges);
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-3, 262, fin.back() - 3), new Vec3(3, 272, fin.back()
                + 5)));
    }

    private void wheels(final Sheet sheet, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> legs = new ArrayList<>();
        for (final String side : new String[] {"left", "right"}) {
            final Room wheel = new Room(sheet, side + " wheel");
            final double out = Math.signum(wheel.middle());
            wheel(side, wheel.middle(), wheel, 2 * wheel.half(), to);
            legs.add(forms.bar(new Vec3(out * 52, 104, wheel.along(0.75)), new Vec3(out * 118, 40, wheel.along(0.5)),
                    11));
            legs.add(forms.bar(new Vec3(out * 56, 150, wheel.along(0.4)), new Vec3(out * 116, 44, wheel.along(0.5)),
                    8));
        }
        final Room nose = new Room(sheet, "nose wheels");
        wheel("nose left", -13, nose, 14, to);
        wheel("nose right", 13, nose, 14, to);
        legs.add(forms.bar(new Vec3(0, 22, nose.along(0.5)), new Vec3(0, 92, nose.along(0.5) - 8), 9));
        legs.add(forms.bar(new Vec3(-7, 22, nose.along(0.5)), new Vec3(7, 22, nose.along(0.5)), 6));
        to.put(Shape.Sort.METAL, "legs", legs);
    }

    private void wheel(final String called, final double middle, final Room room, final double wide, final Shapes to) {
        final double radius = room.high() / 2;
        final Vec3 hub = new Vec3(middle, radius, room.along(0.5));
        final Shape.Turns turns = new Shape.Turns(radius, called.startsWith("nose"));
        to.turning(Shape.Sort.TYRE, called + " tyre", new Turned(Turned.About.ACROSS, radius, wide).mesh(), hub, turns);
        to.turning(Shape.Sort.WHEEL, called + " wheel", new Turned(Turned.About.ACROSS, 0.5 * radius, wide + 2).mesh(),
                hub, turns);
    }
}
