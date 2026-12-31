package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aeroplane for short strips with an engine on each wing: a long square cabin with a row of windows and a pointed
 * nose,
 * a straight wing over it on a strut to either side, a tall tail with its tailplane part of the way up, and three
 * wheels
 * that stay down.
 */
record TwinOtters() implements Look {

    /** How high its windows begin and end. */
    private static final double SILL = 192;
    private static final double HEAD = 238;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Room cabin = new Room(sheet, "cabin");
        body(cabin, new Room(sheet, "nose"), new Room(sheet, "hind body"), new Room(sheet, "tail"), to);
        windows(cabin, to);
        seats(cabin, to);
        new Surfaces(by.wings().get(0), "wing", 0.15).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.11).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.1).drawn(to);
        new Propelling(by.propellers().get(0).fan(), "left propeller", 24, 34).drawn(to);
        new Propelling(by.propellers().get(1).fan(), "right propeller", 24, 34).drawn(to);
        engines(new Room(sheet, "right nacelle"), to);
        legs(sheet, cabin, to);
    }

    private void body(final Room cabin, final Room nose, final Room hind, final Room tail, final Shapes to) {
        final double front = cabin.front();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(front, cabin.low() + 2, SILL + 6, 78, 74), new Rib(front + 130,
                nose.low() + 4, SILL - 6, 60, 46), new Rib(front + 240, nose.low() + 18, SILL - 34, 36, 26), new
                        Rib(nose .front(), nose.low() + 34, SILL - 62, 12, 9)).mesh());
        to.put(Shape.Sort.BODY, "cabin", new Loft(new Rib(cabin.back(), cabin.low() + 8, SILL, 80, 84), new
                Rib(cabin.back() + 120, cabin.low(), SILL, 80, cabin.half()), new Rib(front - 60, cabin.low(), SILL,
                        80, cabin.half()),
                new Rib(front, cabin.low() + 2, SILL, 78, 80)).mesh());
        to.put(Shape.Sort.BODY, "cabin's roof", new Loft(new Rib(cabin.back(), HEAD, cabin.high() - 4, 80, 56), new Rib(
                front - 130, HEAD, cabin.high(), 80, 58), new Rib(front - 92, HEAD + 2, cabin.high() - 10, 76,
                        56)).mesh());
        to.put(Shape.Sort.BODY, "hind body", new Loft(new Rib(tail.back(), 222, 262, 8, 7), new Rib(tail.front(),
                hind.low() + 34, 275, 44, 34), new Rib(hind.front(), cabin.low() + 8, cabin.high() - 4, 82,
                        58)).mesh());
    }

    /** All round where it is flown from, and a row to either side behind that. */
    private void windows(final Room cabin, final Shapes to) {
        final double front = cabin.front();
        final double back = cabin.back();
        to.put(Shape.Sort.SCREEN, "windows", new Loft(new Rib(back + 2, SILL, HEAD, 82, 78), new Rib(front - 96, SILL,
                HEAD + 2, 82, 76), new Rib(front - 6, SILL, SILL + 10, 76, 70)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (int post = 0; post < 8; post++) {
                final double at = back + 12 + post * (front - 112 - back - 12) / 7;
                frames.add(forms.bar(new Vec3(side * 83.5, SILL - 2, at), new Vec3(side * 79, HEAD + 1, at), 5, 30));
            }
            frames.add(forms.bar(new Vec3(side * 76, HEAD, front - 94), new Vec3(side * 75, SILL + 4, front - 6), 6,
                    7));
            frames.add(forms.bar(new Vec3(side * 80, SILL - 2, front - 58), new Vec3(side * 77, 222, front - 62), 4,
                    6));
        }
        frames.add(forms.bar(new Vec3(0, HEAD + 1, front - 95), new Vec3(0, SILL + 9, front - 6), 5, 5));
        to.put(Shape.Sort.BODY, "windows' frames", frames);
    }

    /** Two in front, what is before them, and rows behind. */
    private void seats(final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (int row = 0; row < 6; row++) {
                final double at = cabin.front() - 82 - (row == 0 ? 0 : 60 + 78 * row);
                final double high = row == 0 ? 156 : 142;
                seats.add(forms.box(new Vec3(side * 42 - 22, high - 12, at - 24), new Vec3(side * 42 + 22, high, at +
                        24)));
                seats.add(forms.box(new Vec3(side * 42 - 22, high - 2, at - 34), new Vec3(side * 42 + 22, high + 72, at
                        - 23)));
            }
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        for (final int side : new int[] {-1, 1}) {
            new Crew(new Vec3(side * 42, 156, cabin.front() - 87)).drawn(to);
        }
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(8, new Vec3(-66, 164, cabin.front() - 26), new Vec3(66, 164,
                cabin.front() - 26), new Vec3(64, SILL + 3, cabin.front() - 18), new Vec3(-64, SILL + 3, cabin.front()
                        - 18)));
    }

    /** Each a long box on the wing's front, rounded ahead, breathing in under its propeller. */
    private void engines(final Room right, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> cowls = new ArrayList<>();
        final List<Mesh> dark = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double out = side * right.middle();
            cowls.add(new Loft(out, List.of(new Rib(right.back(), 292, 312, 12, 10), new Rib(right.along(0.35),
                    right.low() + 6, right.high() + 16, 36, 30), new Rib(right.along(0.8), right.low() + 4, right.high()
                            + 12, 36, 30),
                    new Rib(right.front(), right.low() + 18, right.high() + 2, 24, 22))).mesh());
            dark.add(forms.box(new Vec3(out - 15, right.low() + 7, right.front() - 34), new Vec3(out + 15, right.low()
                    + 24, right.front() - 2)));
            dark.add(forms.bar(new Vec3(out + 30, 262, right.along(0.72)), new Vec3(out + 42, 254, right.along(0.62)),
                    13));
            dark.add(forms.bar(new Vec3(out - 30, 262, right.along(0.72)), new Vec3(out - 42, 254, right.along(0.62)),
                    13));
        }
        to.put(Shape.Sort.BODY, "engines' cowls", cowls);
        to.put(Shape.Sort.UNDER, "intakes and exhausts", dark);
    }

    /** What its wings are held by, and its wheels. */
    private void legs(final Sheet sheet, final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> struts = new ArrayList<>();
        final List<Mesh> legs = new ArrayList<>();
        for (final String side : new String[] {"left", "right"}) {
            final Wheeled wheel = new Wheeled(sheet, side + " wheel");
            final double out = Math.signum(wheel.hub().x());
            wheel.drawn(to);
            struts.add(forms.bar(new Vec3(out * 78, 112, 4), new Vec3(out * 478, 312, 12), 7, 24));
            legs.add(forms.bar(new Vec3(out * 74, cabin.low() + 8, -62), wheel.hub().minus(new Vec3(out * 15, 0, 0)),
                    12, 26));
        }
        final Wheeled nose = new Wheeled(sheet, "nose wheel", true);
        nose.drawn(to);
        legs.add(forms.bar(new Vec3(0, 116, 392), nose.hub().plus(new Vec3(0, 36, 0)), 12));
        legs.add(forms.bar(new Vec3(-13, 74, 390), nose.hub().plus(new Vec3(-13, 0, 0)), 4, 9));
        legs.add(forms.bar(new Vec3(13, 74, 390), nose.hub().plus(new Vec3(13, 0, 0)), 4, 9));
        legs.add(forms.box(new Vec3(-15, 71, 384), new Vec3(15, 77, 398)));
        to.put(Shape.Sort.BODY, "wings' struts", struts);
        to.put(Shape.Sort.METAL, "legs", legs);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(700, 318, 52), new Vec3(722, 328, 60));
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-2.5, 588, -962), new Vec3(2.5, 593, -954)));
    }
}
