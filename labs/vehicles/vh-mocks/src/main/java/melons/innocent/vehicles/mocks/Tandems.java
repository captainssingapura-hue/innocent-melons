package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Feathered;
import melons.innocent.core.vehicles.Sheet;

/**
 * A large helicopter on two rotors, a long plain hull with a ramp at its hind end and windows all along: a cockpit
 * ahead, under what the front rotor stands on; a tall pylon behind for the other, an engine on either side of that; and
 * down each side a long low tank its wheels are under. Its rotors are {@link Bladed}, each standing so that the blades
 * of one go between the other's.
 */
record Tandems() implements Look {

    /** How high its hull is widest, how far that is out, and how far out its roof and its floor are. */
    private static final double BELT = 170;
    private static final double WIDE = 130;
    private static final double ROOF = 100;
    private static final double FLOOR = 112;
    /** Where its ramp begins. */
    private static final double RAMP = -330;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room cabin = new Room(sheet, "cabin");
        final Room cockpit = new Room(sheet, "cockpit");
        final Carried.ByTandem by = (Carried.ByTandem) sheet.carried();
        hull(cabin, to);
        front(cabin, cockpit, to);
        sides(cabin, to);
        pylons(new Room(sheet, "front pylon"), new Room(sheet, "rear pylon"), by, to);
        engines(new Room(sheet, "right engine"), to);
        under(sheet, to);
        new Bladed(by.front().fan(), "front rotor").drawn(to);
        new Bladed(by.rear().fan(), "rear rotor", -Math.PI / 4).drawn(to);
    }

    /** Its belly, up to its ramp's end, and its sides and roof over that. */
    private void hull(final Room cabin, final Shapes to) {
        final double back = cabin.back();
        final double low = cabin.low();
        final double high = cabin.high();
        to.put(Shape.Sort.BODY, "belly", new Loft(new Rib(back, 208, 236, FLOOR - 4, WIDE - 8), new Rib(RAMP, low, BELT,
                FLOOR, WIDE), new Rib(cabin.front(), low, BELT, FLOOR, WIDE)).mesh());
        to.put(Shape.Sort.BODY, "cabin", new Loft(new Rib(back, 236, high - 6, WIDE - 8, ROOF - 6), new Rib(RAMP, BELT,
                high, WIDE, ROOF), new Rib(cabin.front(), BELT, high, WIDE, ROOF)).mesh());
        // the ramp's edges, on what slopes up behind
        final Forms forms = new Forms();
        final List<Mesh> edges = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            edges.add(forms.bar(new Vec3(side * 92, low, RAMP), new Vec3(side * 92, 208, back + 2), 5, 4));
        }
        edges.add(forms.box(new Vec3(-94, low - 1, RAMP - 3), new Vec3(94, low + 3, RAMP + 3)));
        to.put(Shape.Sort.UNDER, "ramp's edges", edges);
    }

    /** Its nose, its windows and what they are framed by, its instruments, its seats and its lamps. */
    private void front(final Room cabin, final Room cockpit, final Shapes to) {
        final double at = cabin.front();
        final double nose = cockpit.front();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(at, cabin.low(), BELT, FLOOR, WIDE), new Rib(at + 120, cockpit
                .low() + 4, BELT - 6, 100, 119), new Rib(at + 220, cockpit.low() + 26, BELT - 20, 74, 96), new Rib(nose
                        - 14, 100, 144, 48, 66), new Rib(nose, 110, 134, 34, 46)).mesh());
        to.put(Shape.Sort.BODY, "cockpit's roof", new Loft(new Rib(at, 262, cabin.high(), 109, ROOF), new Rib(at + 60,
                260, cockpit.high() + 6, 104, 90), new Rib(at + 132, 254, 264, 88, 80)).mesh());
        to.put(Shape.Sort.GLASS, "windscreen", new Loft(new Rib(at, BELT, 262, WIDE - 1, 108), new Rib(at + 120, BELT
                - 6, 256, 118, 90), new Rib(at + 222, BELT - 20, BELT - 6, 95, 82)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frame = new ArrayList<>(List.of(forms.bar(new Vec3(0, 256, at + 122), new Vec3(0, BELT - 8, at
                + 222), 8, 6)));
        for (final int side : new int[] {-1, 1}) {
            frame.add(forms.bar(new Vec3(side * 90, 256, at + 120), new Vec3(side * 82, BELT - 6, at + 222), 7, 7));
            frame.add(forms.bar(new Vec3(side * 90, 256, at + 120), new Vec3(side * 118, BELT - 6, at + 118), 6, 9));
            frame.add(forms.bar(new Vec3(side * 104, 260, at + 40), new Vec3(side * 126, BELT - 2, at + 40), 6, 9));
        }
        to.put(Shape.Sort.BODY, "windscreen's frame", frame);
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(10, new Vec3(-78, BELT - 24, at + 168), new Vec3(78, BELT
                - 24, at + 168), new Vec3(72, BELT + 10, at + 182), new Vec3(-72, BELT + 10, at + 182)));
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            seats.add(forms.box(new Vec3(side * 52 - 25, 106, at + 72), new Vec3(side * 52 + 25, 118, at + 122)));
            seats.add(forms.box(new Vec3(side * 52 - 25, 116, at + 62), new Vec3(side * 52 + 25, 186, at + 73)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(20, 96, nose - 22), new Vec3(38, 109, nose - 6));
    }

    /** How far out its side is, so high over where it is widest. */
    private double out(final Room cabin, final double up) {
        return WIDE - (up - BELT) / (cabin.high() - BELT) * (WIDE - ROOF);
    }

    /** Round windows all along either side, and a door ahead on its right. */
    private void sides(final Room cabin, final Shapes to) {
        final List<Mesh> panes = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (int window = side > 0 ? 1 : 0; window < 6; window++) {
                panes.add(round(cabin, side, 212, cabin.front() - 74 - 118 * window, 17));
            }
        }
        to.put(Shape.Sort.GLASS, "cabin's windows", panes);
        final Forms forms = new Forms();
        final List<Mesh> edges = new ArrayList<>();
        final double top = 268;
        for (final double at : new double[] {cabin.front() - 112, cabin.front() - 20}) {
            edges.add(forms.bar(new Vec3(out(cabin, top), top, at), new Vec3(WIDE, BELT, at), 2.4, 3));
            edges.add(forms.bar(new Vec3(WIDE, BELT, at), new Vec3(FLOOR + 5, cabin.low() + 28, at), 2.4, 3));
        }
        edges.add(forms.bar(new Vec3(out(cabin, top), top, cabin.front() - 112), new Vec3(out(cabin, top), top, cabin
                .front() - 20), 3));
        to.put(Shape.Sort.UNDER, "door's edges", edges);
    }

    /** A round pane in its side. */
    private Mesh round(final Room cabin, final int side, final double up, final double along, final double radius) {
        final Vec3[] corners = new Vec3[10];
        for (int k = 0; k < corners.length; k++) {
            final double round = 2 * Math.PI * k / corners.length;
            final double at = up + radius * Math.sin(round);
            corners[k] = new Vec3(side * out(cabin, at), at, along + radius * Math.cos(round));
        }
        return new Forms().pane(3, corners);
    }

    /** What each rotor stands on, and the shaft that comes out of it. */
    private void pylons(final Room front, final Room rear, final Carried.ByTandem by, final Shapes to) {
        to.put(Shape.Sort.BODY, "front pylon", new Loft(new Rib(front.back(), 288, 298, 58, 40), new Rib(front.back()
                + 70, 288, front.high() - 6, 60, 42), new Rib(front.back() + 196, 246, front.high(), 62, 42), new Rib(
                        front.back() + 238, 232, front.high() - 48, 56, 34), new Rib(front.front(), 212, 262, 44, 26))
                .mesh());
        to.put(Shape.Sort.BODY, "rear pylon", new Loft(new Rib(rear.back(), 420, 500, 9, 8), new Rib(rear.back() + 60,
                330, 526, 26, 18), new Rib(-620, 286, rear.high(), 50, 38), new Rib(-540, 286, rear.high() - 4, 58,
                        42), new Rib(-450, 286, 470, 56, 36), new Rib(rear.front(), 286, 302, 44, 26)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> masts = new ArrayList<>();
        for (final Feathered rotor : List.of(by.front(), by.rear())) {
            final Vec3 hub = new Vec3(0, rotor.fan().at().up(), rotor.fan().at().along()).times(100);
            final Vec3 shaft = new Vec3(0, rotor.fan().faces().up(), rotor.fan().faces().along());
            masts.add(forms.bar(hub.minus(shaft.times(48)), hub.minus(shaft.times(8)), 30));
        }
        to.put(Shape.Sort.METAL, "masts", masts);
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-4, 454, rear.back() - 3), new Vec3(4, 464, rear.back()
                + 6)));
    }

    /** One held out on either side of the rear pylon, breathing in ahead and out behind. */
    private void engines(final Room right, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> cowls = new ArrayList<>();
        final List<Mesh> dark = new ArrayList<>();
        final List<Mesh> arms = new ArrayList<>();
        final double radius = right.tall() / 2;
        final double long1 = right.front() - right.back();
        for (final int side : new int[] {-1, 1}) {
            final Vec3 back = new Vec3(side * right.middle(), right.up(0.5), right.back());
            cowls.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, 30}, new double[] {0.72 * radius, 30},
                    new double[] {radius, 0.4 * long1}, new double[] {radius, 0.8 * long1}, new double[] {0.8 * radius,
                        long1 - 14}, new double[] {0, long1 - 14}).mesh(), back));
            dark.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, 0}, new double[] {0.6 * radius, 0},
                    new double[] {0.66 * radius, 34}, new double[] {0, 34}).mesh(), back));
            dark.add(forms.moved(new Turned(Turned.About.ALONG, new double[] {0, long1 - 16}, new double[] {0.7
                    * radius, long1 - 16}, new double[] {0.42 * radius, long1}, new double[] {0, long1}).mesh(), back));
            arms.add(forms.bar(new Vec3(side * 40, right.up(0.5), right.along(0.62)), new Vec3(side * (right.middle()
                    - 20), right.up(0.5), right.along(0.62)), 26, 70));
        }
        to.put(Shape.Sort.CABIN, "engines' cowls", cowls);
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
        to.put(Shape.Sort.BODY, "engines' arms", arms);
    }

    /** The tanks down its sides, and the wheels under them. */
    private void under(final Sheet sheet, final Shapes to) {
        final List<Mesh> tanks = new ArrayList<>();
        final Forms forms = new Forms();
        for (final String side : new String[] {"left", "right"}) {
            final Room tank = new Room(sheet, side + " sponson");
            tanks.add(new Loft(tank.middle(), List.of(new Rib(tank.back(), 96, 128, 14, 12), new Rib(tank.back() + 50,
                    tank.low(), tank.high() - 4, 26, 24), new Rib(tank.back() + 110, tank.low(), tank.high(), tank
                            .half(), 25), new Rib(tank.front() - 110, tank.low(), tank.high(), tank.half(), 25),
                    new Rib(tank.front() - 40, tank.low() + 6, tank.high() - 8, 26, 22), new Rib(tank.front(), 92, 120,
                            14, 10))).mesh());
            final Room ahead = new Room(sheet, "front " + side + " wheels");
            wheel("front " + side + " inner", ahead.middle() - 19, ahead, to);
            wheel("front " + side + " outer", ahead.middle() + 19, ahead, to);
            final Room behind = new Room(sheet, "back " + side + " wheel");
            wheel("back " + side, behind.middle(), behind, to);
            to.put(Shape.Sort.METAL, side + " legs", forms.bar(ahead.at(0, 30, ahead.along(0.5)), ahead.at(0, 74, ahead
                    .along(0.5) - 10), 10), forms.bar(behind.at(-18, 30, behind.along(0.5)), behind.at(-18, 74, behind
                            .along(0.5) + 10), 9));
        }
        to.put(Shape.Sort.BODY, "tanks", tanks);
    }

    private void wheel(final String called, final double middle, final Room room, final Shapes to) {
        final double radius = room.high() / 2;
        final Vec3 hub = new Vec3(middle, radius, room.along(0.5));
        to.put(Shape.Sort.TYRE, called + " tyre", new Forms().moved(new Turned(Turned.About.ACROSS, radius, 20).mesh(),
                hub));
        to.put(Shape.Sort.WHEEL, called + " wheel", new Forms().moved(new Turned(Turned.About.ACROSS, 0.5 * radius, 22)
                .mesh(), hub));
    }
}
