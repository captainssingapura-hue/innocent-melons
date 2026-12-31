package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aeroplane flown any way up: a slim body with a long clear canopy over two seats, one behind the other, wings
 * through the middle of it with nothing to hold them, and two wheels on sprung legs.
 */
record Tumblers() implements Look {

    /** How high its sides go, where the canopy begins. */
    private static final double SILL = 142;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Room cockpit = new Room(sheet, "cockpit");
        body(cockpit, new Room(sheet, "nose"), new Room(sheet, "tail"), to);
        canopy(cockpit, to);
        seats(cockpit, to);
        new Surfaces(by.wings().get(0), "wing", 0.14).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.1).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.1).drawn(to);
        new Propelling(by.propellers().getFirst().fan(), "propeller", 19, 34).drawn(to);
        legs(sheet, cockpit, to);
    }

    private void body(final Room cockpit, final Room nose, final Room hind, final Shapes to) {
        final double front = cockpit.front();
        final double back = cockpit.back();
        final double cowl = nose.front() - 42;
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(front, cockpit.low() + 2, SILL + 6, 34, 34), new Rib(front
                + 70, nose.low() + 2, nose.high() - 4, 40, 33), new Rib(cowl - 16, nose.low() + 14, nose.high()
                        - 8, 30, 26), new Rib(cowl, nose.low() + 22, nose.high() - 14, 22, 20)).mesh());
        to.put(Shape.Sort.BODY, "cockpit", new Loft(new Rib(back, cockpit.low() + 8, SILL, 28, 32), new Rib(back + 130,
                cockpit.low(), SILL, 32, cockpit.half()), new Rib(front, cockpit.low() + 2, SILL, 34, 36)).mesh());
        to.put(Shape.Sort.BODY, "hind body", new Loft(new Rib(hind.back(), 112, 138, 4, 4), new Rib(hind.back() + 90,
                98, 141, 11, 9), new Rib(back, cockpit.low() + 8, SILL + 3, 28, 27)).mesh());
        to.put(Shape.Sort.BODY, "canopy's back", new Loft(new Rib(back - 40, SILL - 3, SILL, 24, 10), new Rib(back + 26,
                SILL, 176, 31, 15)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> dark = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            dark.add(forms.box(new Vec3(side * 18 - 7, 118, cowl - 8), new Vec3(side * 18 + 7, 134, cowl
                    + 0.6)));
            dark.add(forms.bar(new Vec3(side * 16, nose.low() + 6, front + 30), new Vec3(side * 17, nose.low() - 5,
                    front + 6), 8));
        }
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
    }

    /** One piece over both seats, on a frame. */
    private void canopy(final Room cockpit, final Shapes to) {
        final double back = cockpit.back() + 26;
        final double front = cockpit.front();
        final double top = cockpit.high();
        to.put(Shape.Sort.SCREEN, "canopy", new Loft(new Rib(back, SILL, 176, 31, 15), new Rib(back + 70, SILL, top, 36,
                18), new Rib(front - 88, SILL, top - 3, 36, 18), new Rib(front - 8, SILL, SILL + 6, 34, 28)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            frames.add(forms.bar(new Vec3(side * 36, SILL, back), new Vec3(side * 36.5, SILL, front - 8), 4, 5));
            frames.add(forms.bar(new Vec3(side * 36.5, SILL, front - 62), new Vec3(side * 21, top - 14, front - 70), 3,
                    4));
        }
        frames.add(forms.bar(new Vec3(-21, top - 14, front - 70), new Vec3(21, top - 14, front - 70), 3, 4));
        to.put(Shape.Sort.BODY, "canopy's frame", frames);
    }

    /** One behind the other, each with what is read before it. */
    private void seats(final Room cockpit, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        final List<Mesh> read = new ArrayList<>();
        for (final double at : new double[] {cockpit.front() - 104, cockpit.front() - 204}) {
            seats.add(forms.box(new Vec3(-21, 84, at - 20), new Vec3(21, 95, at + 26)));
            seats.add(forms.bar(new Vec3(0, 92, at - 18), new Vec3(0, 162, at - 40), 38, 9));
            read.add(forms.pane(5, new Vec3(-29, 112, at + 58), new Vec3(29, 112, at + 58), new Vec3(27, SILL + 4, at
                    + 62), new Vec3(-27, SILL + 4, at + 62)));
            read.add(forms.bar(new Vec3(0, 78, at + 38), new Vec3(0, 116, at + 32), 3));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        // one flown alone is flown from behind
        new Crew(new Vec3(0, 95, cockpit.front() - 206), "pilot's", -14, 165).drawn(to);
        to.put(Shape.Sort.CABIN, "instruments and sticks", read);
    }

    private void legs(final Sheet sheet, final Room cockpit, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> legs = new ArrayList<>();
        final List<Mesh> spats = new ArrayList<>();
        for (final String side : new String[] {"left", "right"}) {
            final Wheeled wheel = new Wheeled(sheet, side + " wheel");
            final Vec3 hub = wheel.hub();
            final double out = Math.signum(hub.x());
            wheel.drawn(to);
            legs.add(forms.bar(new Vec3(out * 22, cockpit.low() + 5, 62), hub.minus(new Vec3(out * 9, 0, 0)), 3.5, 9));
            spats.add(new Loft(hub.x(), List.of(new Rib(hub.z() - 34, 21, 27, 3, 3), new Rib(hub.z() - 6, 11, 43, 10,
                    7), new Rib(hub.z() + 16, 11, 41, 10, 7), new Rib(hub.z() + 27, 17, 30, 6, 5))).mesh());
        }
        final Wheeled tail = new Wheeled(sheet, "tail wheel", true);
        tail.drawn(to);
        legs.add(forms.bar(new Vec3(0, 106, -390), tail.hub().plus(new Vec3(0, 6, 2)), 3, 5));
        to.put(Shape.Sort.METAL, "legs", legs);
        to.put(Shape.Sort.BODY, "wheels' covers", spats);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(392, 99, 14), new Vec3(400, 105, 22));
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-2, 244, -484), new Vec3(2, 249, -478)));
    }
}
