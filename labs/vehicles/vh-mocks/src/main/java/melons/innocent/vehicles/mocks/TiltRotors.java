package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * What flies by two rotors that swivel: a long body with a cockpit ahead, a wing across it, a pod with an engine and a
 * rotor at either end of that, and two fins. It is drawn as it stands, its pods up; they turn as one with all that is
 * on
 * them, and its rotors about their shafts on them.
 */
record TiltRotors() implements Look {

    private static final double CM = 100;
    /** How high its nose is widest. */
    private static final double BELT = 190;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room body = new Room(sheet, "fuselage");
        final Room cockpit = new Room(sheet, "cockpit");
        final Carried.ByRotors by = (Carried.ByRotors) sheet.carried();
        final Room tail = new Room(sheet, "tail");
        body(body, tail, to);
        front(body, cockpit, to);
        new Seated(cockpit, 148, 50).drawn(to);
        wings(new Room(sheet, "wing"), by, to);
        pod("left", by.left().fan(), by.pivot(), new Room(sheet, "left nacelle"), to);
        pod("right", by.right().fan(), by.pivot(), new Room(sheet, "right nacelle"), to);
        wheels(sheet, body, to);
    }

    private void body(final Room body, final Room tail, final Shapes to) {
        final double all = body.half();
        final double low = body.low();
        final double high = body.high();
        to.put(Shape.Sort.BODY, "fuselage", new Loft(new Rib(tail.back(), tail.up(0.55), tail.high(), 0.3 * tail
                .half(), 0.4 * tail.half()), new Rib(body.back(), body.up(0.36), high, 0.6 * all, 0.6 * all), new Rib(
                        body.along(0.24), low, high, 0.86 * all, 0.7 * all), new Rib(body.along(0.26), low, high, all,
                                0.8 * all), new Rib(body.front(), low, high, all, 0.62 * all)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> panes = new ArrayList<>();
        final List<Mesh> pods = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double along : new double[] {0.36, 0.48, 0.7, 0.8}) {
                panes.add(forms.box(new Vec3(side * 0.8 * all, body.up(0.56), body.along(along) - 17), new Vec3(side
                        * 0.94 * all, body.up(0.74), body.along(along) + 17)));
            }
            pods.add(new Loft(side * all, List.of(new Rib(body.along(0.22), body.up(0.12), body.up(0.2), 12), new Rib(
                    body.along(0.3), low + 2, body.up(0.34), 34), new Rib(body.along(0.5), low + 2, body.up(0.34), 34),
                    new Rib(body.along(0.6), body.up(0.12), body.up(0.2), 12))).mesh());
        }
        to.put(Shape.Sort.GLASS, "side windows", panes);
        to.put(Shape.Sort.BODY, "wheels' pods", pods);
    }

    /** Its nose, its windows, what those are framed by, and the roof over them. */
    private void front(final Room body, final Room cockpit, final Shapes to) {
        final double at = cockpit.back();
        final double nose = cockpit.front();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(at, body.low(), BELT, 108, 124), new Rib(at + 90, 82, BELT - 4,
                100, 114), new Rib(at + 170, 98, BELT - 18, 78, 92), new Rib(nose - 14, 118, 158, 46, 58), new Rib(nose,
                        126, 148, 30, 38)).mesh());
        to.put(Shape.Sort.BODY, "cockpit's roof", new Loft(new Rib(at, 284, body.high(), 112, 77), new Rib(at + 50, 282,
                310, 104, 78), new Rib(at + 100, 272, 281, 88, 78)).mesh());
        to.put(Shape.Sort.SCREEN, "windscreen", new Loft(new Rib(at, BELT, 285, 123, 110), new Rib(at + 92, BELT - 4,
                275, 113, 87), new Rib(at + 172, BELT - 18, BELT - 6, 91, 78)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frame = new ArrayList<>(List.of(forms.bar(new Vec3(0, 275, at + 94), new Vec3(0, BELT - 8, at
                + 172), 8, 6)));
        for (final int side : new int[] {-1, 1}) {
            frame.add(forms.bar(new Vec3(side * 87, 275, at + 92), new Vec3(side * 79, BELT - 6, at + 172), 7, 7));
            frame.add(forms.bar(new Vec3(side * 87, 275, at + 92), new Vec3(side * 113, BELT - 4, at + 92), 6, 9));
        }
        to.put(Shape.Sort.BODY, "windscreen's frame", frame);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(18, 108, nose - 26), new Vec3(34, 120, nose - 9));
    }

    private void wings(final Room wing, final Carried.ByRotors by, final Shapes to) {
        new Surfaces(by.wings().get(0), "wing", 0.2).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.12).drawn(to);
        new Surfaces(by.wings().get(2), "left fin", 0.1).drawn(to);
        new Surfaces(by.wings().get(3), "right fin", 0.1).drawn(to);
        to.box(Shape.Sort.BODY, "wing's middle", new Vec3(-90, wing.low() - 34, wing.back() + 10), new Vec3(90, wing
                .low() + 8, wing.front() - 5));
    }

    /** A pod standing up, all of it seen from what it turns about, and its rotor, from its hub. */
    private void pod(final String which, final Fan fan, final Spot pivot, final Room of, final Shapes to) {
        final Vec3 about = new Vec3(of.middle(), pivot.up() * CM, pivot.along() * CM);
        final Vec3 hub = new Vec3(of.middle(), fan.at().up() * CM, fan.at().along() * CM);
        final double all = of.half();
        final Forms forms = new Forms();
        turned(Shape.Sort.BODY, which + " nacelle", new Loft(of.middle(), List.of(new Rib(of.back(), of.up(0.22), of.up(
                0.7), 0.5 * all), new Rib(of.along(0.25), of.up(0.08), of.high(), 0.9 * all, 0.6 * all), new Rib(of
                        .along(0.7), of.up(0.08), of.high(), all, 0.6 * all), new Rib(of.front(), of.up(0.25), of.up(
                                0.72), 0.6 * all, 0.5 * all))).mesh(), about, to);
        turned(Shape.Sort.UNDER, which + " nacelle's exhaust", forms.moved(new Turned(Turned.About.UP, 0.55 * all, 0.1
                * of.tall()).mesh(), new Vec3(of.middle(), of.low() + 0.05 * of.tall(), of.along(0.5))), about, to);
        turned(Shape.Sort.UNDER, which + " nacelle's intake", forms.box(of.at(-0.4 * all, of.up(0.5), of.front() - 14),
                of.at(0.4 * all, of.up(0.66), of.front() - 2)), about, to);
        turned(Shape.Sort.UNDER, which + " rotor's mast", forms.bar(new Vec3(hub.x(), of.high() - 10, hub.z()), hub,
                28), about, to);
        new Bladed(fan, which + " rotor", 0.3 * fan.way()).drawn(to);
        to.spinning(Shape.Sort.METAL, which + " rotor's spinner", List.of(new Turned(Turned.About.UP, new double[] {0,
            -14}, new double[] {34, -14}, new double[] {34, 8}, new double[] {22, 30}, new double[] {0, 44}).mesh()),
                hub, Shape.Spins.SHAFT);
    }

    private void turned(final Shape.Sort sort, final String name, final Mesh mesh, final Vec3 about, final Shapes to) {
        to.spinning(sort, name, List.of(new Forms().moved(mesh, about.times(-1))), about, Shape.Spins.SHAFT);
    }

    private void wheels(final Sheet sheet, final Room body, final Shapes to) {
        final Forms forms = new Forms();
        final Wheeled nose = new Wheeled(sheet, "nose wheel", true);
        nose.drawn(to);
        final List<Mesh> legs = new ArrayList<>(List.of(forms.bar(new Vec3(0, body.low() + 12, nose.hub().z() - 8), nose
                .hub().plus(new Vec3(0, 40, 0)), 9), forms.bar(nose.hub().plus(new Vec3(-24, 40, 0)), nose.hub().plus(
                        new Vec3(24, 40, 0)), 6)));
        for (final int side : new int[] {-1, 1}) {
            legs.add(forms.bar(nose.hub().plus(new Vec3(side * 23, 0, 0)), nose.hub().plus(new Vec3(side * 23, 42, 0)),
                    5));
            final Wheeled wheel = new Wheeled(sheet, side < 0 ? "left wheel" : "right wheel");
            wheel.drawn(to);
            legs.add(forms.bar(wheel.hub(), wheel.hub().plus(new Vec3(-side * 26, 0, 0)), 8));
            legs.add(forms.bar(wheel.hub().plus(new Vec3(-side * 26, -3, 0)), wheel.hub().plus(new Vec3(-side * 26, 46,
                    0)), 8));
        }
        to.put(Shape.Sort.UNDER, "wheels' legs", legs);
    }
}
