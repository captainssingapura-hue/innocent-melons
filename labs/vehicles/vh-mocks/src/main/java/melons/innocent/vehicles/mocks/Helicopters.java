package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Sheet;

/**
 * A large helicopter of the usual sort, long and low: a cockpit ahead of a cabin with a door to slide on either side,
 * two engines on its roof beside what the rotor's shaft comes out of, a boom to a fin that leans back, with a tailplane
 * at its foot; two wheels ahead on legs of their own and one under the tail; and its rotors ({@link Bladed}).
 */
record Helicopters() implements Look {

    /** How high it is widest, and how high its windows begin and end. */
    private static final double BELT = 132;
    private static final double SILL = 146;
    private static final double LINTEL = 200;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room cabin = new Room(sheet, "cabin");
        final Room cockpit = new Room(sheet, "cockpit");
        hull(cabin, cockpit, to);
        front(cabin, cockpit, to);
        sides(cabin, to);
        engines(new Room(sheet, "engines"), new Room(sheet, "mast"), to);
        final Carried.ByMainAndTail by = (Carried.ByMainAndTail) sheet.carried();
        tail(sheet, by.tail().fan(), to);
        for (final String side : new String[] {"left", "right"}) {
            leg(side, new Room(sheet, side + " wheel"), cabin, to);
        }
        tailWheel(new Room(sheet, "tail wheel"), to);
        new Bladed(by.main().fan(), "main rotor").drawn(to);
        new Bladed(by.tail().fan(), "tail rotor").drawn(to);
    }

    /** Its belly up to where it is widest, and from there up to its roof. */
    private void hull(final Room cabin, final Room cockpit, final Shapes to) {
        final double all = cabin.half();
        final double wide = cockpit.half();
        final double at = cabin.front();
        final double nose = cockpit.front();
        to.put(Shape.Sort.BODY, "belly", new Loft(new Rib(cabin.back(), 104, BELT + 20, 40, 52),
                new Rib(cabin.back() + 90, cabin.low() + 6, BELT, 78, all - 2), new Rib(cabin.back() + 150, cabin.low(),
                        BELT, 88, all), new Rib(at - 40, cabin.low(), BELT, 88, all), new Rib(at + 90, cockpit.low() +
                                2, BELT - 4, 76, wide - 6), new Rib(at + 180, cockpit.low() + 18, BELT - 12, 52, 68),
                new Rib(nose, 82, 106, 20, 28)).mesh());
        to.put(Shape.Sort.BODY, "cabin", new Loft(new Rib(cabin.back(), BELT + 20, cabin.high() - 14, 52, 36),
                new Rib(cabin.back() + 90, BELT, cabin.high(), all - 2, 88), new Rib(at - 40, BELT, cabin.high(), all,
                        90), new Rib(at + 12, BELT - 1, cockpit.high() + 2, all - 5, 84)).mesh());
    }

    /** The cockpit's windows and the frame they are in, its instruments, its seats, and the lamps in its nose. */
    private void front(final Room cabin, final Room cockpit, final Shapes to) {
        final Forms forms = new Forms();
        final double at = cabin.front() + 12;
        final double wide = cockpit.half();
        final double brow = at + 74;
        final double foot = at + 152;
        final double top = cockpit.high() - 6;
        to.put(Shape.Sort.SCREEN, "windscreen", new Loft(new Rib(at, BELT - 1, cockpit.high(), wide + 10, 82), new Rib(
                brow, BELT - 4, top, wide - 4, 72), new Rib(foot, BELT - 8, BELT + 2, 76, 64)).mesh());
        final List<Mesh> frame = new ArrayList<>(List.of(forms.bar(new Vec3(0, top, brow), new Vec3(0, BELT + 1, foot),
                7, 5), forms.box(new Vec3(-78, cockpit.high() - 7, at - 4), new Vec3(78, cockpit.high(), brow - 4))));
        for (final int side : new int[] {-1, 1}) {
            frame.add(forms.bar(new Vec3(side * 72, top, brow), new Vec3(side * 66, BELT + 1, foot), 6, 6));
            frame.add(forms.bar(new Vec3(side * 72, top, brow), new Vec3(side * (wide - 5), BELT - 4, brow - 8), 6, 7));
        }
        to.put(Shape.Sort.BODY, "windscreen's frame", frame);
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(8, new Vec3(-60, BELT - 6, foot - 28), new Vec3(60, BELT - 6,
                foot - 28), new Vec3(56, BELT + 17, foot - 18), new Vec3(-56, BELT + 17, foot - 18)));
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            seats.add(forms.box(new Vec3(side * 46 - 23, 90, at + 14), new Vec3(side * 46 + 23, 102, at + 62)));
            seats.add(forms.box(new Vec3(side * 46 - 23, 100, at + 6), new Vec3(side * 46 + 23, 168, at + 15)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * 46, 102, at + 32)).drawn(to);
        }
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(8, 74, cockpit.front() - 34), new Vec3(22, 86, cockpit.front()
                - 12));
        to.put(Shape.Sort.METAL, "feelers", forms.bar(new Vec3(56, BELT + 4, foot - 6), new Vec3(56, BELT + 14, foot
                + 14), 3), forms.bar(new Vec3(-56, BELT + 4, foot - 6), new Vec3(-56, BELT + 14, foot + 14), 3));
    }

    /** On either side a cockpit's door, one that slides on a rail with two windows in it, and a gunner's window. */
    private void sides(final Room cabin, final Shapes to) {
        final List<Mesh> panes = new ArrayList<>();
        final List<Mesh> rails = new ArrayList<>();
        final List<Mesh> doors = new ArrayList<>();
        final Forms forms = new Forms();
        for (final int side : new int[] {-1, 1}) {
            final double aft = cabin.back() + 118;
            panes.add(window(cabin, side, aft + 8, aft + 66, 2.4));
            panes.add(window(cabin, side, aft + 78, aft + 136, 2.4));
            panes.add(window(cabin, side, cabin.front() - 150, cabin.front() - 104, 2.4));
            panes.add(window(cabin, side, cabin.front() - 98, cabin.front() - 52, 2.4));
            final double out = side * (cabin.half() + 1);
            rails.add(forms.bar(new Vec3(out, BELT, aft - 6), new Vec3(out, BELT, aft + 200), 3, 4));
            final double low = side * out(cabin, SILL - 60) + side * 0.4;
            for (final double seam : new double[] {aft, aft + 144}) {
                doors.add(forms.bar(new Vec3(out(cabin, 216) * side, 216, seam), new Vec3(out, BELT, seam), 2, 2.4));
                doors.add(forms.bar(new Vec3(out, BELT, seam), new Vec3(low, SILL - 60, seam), 2, 2.4));
            }
            // to step up by, under the cockpit's door
            rails.add(forms.box(new Vec3(side * 82, 44, cabin.front() - 30), new Vec3(side * 104, 48, cabin.front()
                    + 10)));
        }
        to.put(Shape.Sort.GLASS, "cabin's windows", panes);
        to.put(Shape.Sort.METAL, "rails and steps", rails);
        to.put(Shape.Sort.UNDER, "doors' edges", doors);
    }

    /** How far out its side is, so high. */
    private double out(final Room cabin, final double up) {
        return up > BELT ? cabin.half() - (up - BELT) / (cabin.high() - BELT) * (cabin.half() - 90) : cabin.half()
                - (BELT - up) / (BELT - cabin.low()) * (cabin.half() - 88);
    }

    private Mesh window(final Room cabin, final int side, final double back, final double front, final double thick) {
        final double low = side * out(cabin, SILL);
        final double high = side * out(cabin, LINTEL);
        return new Forms().pane(thick, new Vec3(low, SILL, back), new Vec3(low, SILL, front), new Vec3(high, LINTEL,
                front), new Vec3(high, LINTEL, back));
    }

    /** One to either side of what the shaft comes out of, breathing in ahead and out behind. */
    private void engines(final Room engines, final Room mast, final Shapes to) {
        final Forms forms = new Forms();
        final double low = engines.low() - 6;
        final double high = engines.high();
        final double at = mast.along(0.5);
        to.put(Shape.Sort.BODY, "roof", new Loft(new Rib(engines.back() - 10, low, low + 20, 34, 26), new Rib(engines
                .back() + 90, low, high - 14, 46, 34), new Rib(at - 40, low, high, 52, 36), new Rib(at + 50, low, high
                        - 2, 52, 34), new Rib(engines.front(), low - 2, low + 22, 46, 30)).mesh());
        final List<Mesh> cowls = new ArrayList<>();
        final List<Mesh> dark = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double middle = side * 77;
            cowls.add(new Loft(middle, List.of(new Rib(engines.back() + 40, low + 16, high - 24, 20, 18), new
                    Rib(engines .back() + 100, low + 4, high - 12, 31, 27), new Rib(at - 10, low + 2, high - 10, 33,
                            28), new Rib(at + 60, low + 12, high - 14, 26, 23))).mesh());
            dark.add(forms.moved(new Turned(Turned.About.ALONG, 21, 12).mesh(), new Vec3(middle, low + 43, at + 62)));
            dark.add(new Loft(side * 84, List.of(new Rib(engines.back(), low + 28, high - 24, 17, 15), new Rib(engines
                    .back() + 44, low + 20, high - 26, 18, 16))).mesh());
        }
        to.put(Shape.Sort.CABIN, "engines' cowls", cowls);
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
        to.put(Shape.Sort.METAL, "mast", forms.moved(new Turned(Turned.About.UP, new double[] {0, 0}, new double[] {20,
            0}, new double[] {12, 16}, new double[] {11, mast.tall() + 2}, new double[] {0, mast.tall() + 2}).mesh(),
                new Vec3(0, mast.low() - 4, at)));
    }

    /** The boom, the fin with what turns its rotor, the tailplane, and the lamps there. */
    private void tail(final Sheet sheet, final Fan small, final Shapes to) {
        final Forms forms = new Forms();
        final Room boom = new Room(sheet, "tail boom");
        final Room fin = new Room(sheet, "fin");
        final Room plane = new Room(sheet, "tailplane");
        to.put(Shape.Sort.BODY, "tail boom", new Loft(new Rib(fin.back() + 60, 142, 178, 9, 8), new Rib(boom.back(),
                136, 196, 20, 17), new Rib(boom.along(0.5), 126, 208, 30, 26), new Rib(boom.front() + 8, boom.low() -
                        4, boom .high(), 40, 36)).mesh());
        to.put(Shape.Sort.BODY, "fin", forms.pane(20, new Vec3(0, 168, fin.front() + 6), new Vec3(0, 150, fin.back()
                + 56), new Vec3(0, fin.high(), fin.back()), new Vec3(0, fin.high(), fin.back() + 72)));
        to.put(Shape.Sort.WING, "tailplane", forms.pane(plane.tall() - 4, new Vec3(-plane.half(), plane.up(0.5), plane
                .back() + 16), new Vec3(-plane.half(), plane.up(0.5), plane.front() - 12), new Vec3(0, plane.up(0.5),
                        plane.front()), new Vec3(plane.half(), plane.up(0.5), plane.front() - 12), new Vec3(plane
                                .half(), plane.up(0.5), plane.back() + 16), new Vec3(0, plane.up(0.5), plane.back())));
        final Vec3 hub = new Vec3(small.at().across(), small.at().up(), small.at().along()).times(100);
        final Vec3 out = new Vec3(small.faces().across(), small.faces().up(), small.faces().along());
        to.put(Shape.Sort.METAL, "tail rotor's shaft", forms.bar(hub.minus(out.times(72)), hub.minus(out.times(22)),
                26), forms.bar(hub.minus(out.times(24)), hub, 11));
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-4, fin.high() - 26, fin.back() + 1), new Vec3(4, fin
                .high() - 16, fin.back() + 9)));
    }

    private void leg(final String side, final Room wheel, final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final double way = Math.signum(wheel.middle());
        final double radius = wheel.high() / 2;
        final Vec3 hub = new Vec3(wheel.middle(), radius, wheel.along(0.5));
        final Shape.Turns turns = new Shape.Turns(radius, false);
        to.turning(Shape.Sort.TYRE, side + " tyre", new Turned(Turned.About.ACROSS, radius, 2 * wheel.half() - 4)
                .mesh(), hub, turns);
        to.turning(Shape.Sort.WHEEL, side + " wheel", new Turned(Turned.About.ACROSS, 0.5 * radius, 2 * wheel.half())
                .mesh(), hub, turns);
        final Vec3 axle = hub.minus(new Vec3(way * wheel.half(), 0, 0));
        final Vec3 top = new Vec3(way * (cabin.half() - 2), BELT + 8, hub.z() + 34);
        to.put(Shape.Sort.METAL, side + " leg", forms.bar(axle, top, 11), forms.bar(axle, new Vec3(way * 84, 62, hub.z()
                - 74), 12, 9), forms.bar(axle, new Vec3(way * 70, 52, hub.z() + 6), 8));
    }

    private void tailWheel(final Room wheel, final Shapes to) {
        final Forms forms = new Forms();
        final double radius = wheel.high() / 2;
        final Vec3 hub = new Vec3(0, radius, wheel.along(0.5));
        to.turning(Shape.Sort.TYRE, "tail tyre", new Turned(Turned.About.ACROSS, radius, 2 * wheel.half() - 6).mesh(),
                hub, new Shape.Turns(radius, true));
        final Vec3 knee = new Vec3(0, wheel.high() + 8, hub.z() + 4);
        to.put(Shape.Sort.METAL, "tail leg", forms.bar(new Vec3(-9, radius, hub.z()), new Vec3(-9, knee.y(), knee.z()),
                2.4, 5), forms.bar(new Vec3(9, radius, hub.z()), new Vec3(9, knee.y(), knee.z()), 2.4, 5), forms.box(
                        knee.minus(new Vec3(10, 3, 5)), knee.plus(new Vec3(10, 3, 5))), forms.bar(knee, new Vec3(0, 136,
                                hub.z() + 46), 9), forms.bar(knee, new Vec3(0, 136, hub.z() - 16), 6));
    }
}
