package melons.innocent.vehicles.mocks;

import java.util.ArrayList;
import java.util.List;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;

/**
 * An aeroplane for short strips: a plain square cabin with a long thin nose, a straight wing over it on a strut to
 * either side, a tall square tail, and stout legs under it, the third wheel behind.
 */
record Porters() implements Look {

    /** How high its windows begin, and how high its windscreen's foot is. */
    private static final double SILL = 172;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Room cabin = new Room(sheet, "cabin");
        body(cabin, new Room(sheet, "nose"), new Room(sheet, "tail"), to);
        windows(cabin, to);
        seats(cabin, to);
        new Surfaces(by.wings().get(0), "wing", 0.15).drawn(to);
        new Surfaces(by.wings().get(1), "tailplane", 0.1).drawn(to);
        new Surfaces(by.wings().get(2), "fin", 0.1).drawn(to);
        new Propelling(by.propellers().getFirst().fan(), "propeller", 21, 30).drawn(to);
        legs(sheet, cabin, to);
    }

    private void body(final Room cabin, final Room nose, final Room hind, final Shapes to) {
        final double front = cabin.front();
        final double back = cabin.back();
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(front - 20, nose.low() - 8, SILL + 22, 58, 50), new Rib(front
                + 60, nose.low(), nose.high(), 42, 34), new Rib(nose.front() - 42, nose.low() + 16, nose.high() - 24,
                        27, 22)).mesh());
        to.put(Shape.Sort.BODY, "cabin", new Loft(new Rib(back, cabin.low() + 4, SILL, 62, 64), new Rib(front - 60,
                cabin .low(), SILL, cabin.half(), cabin.half()), new Rib(front, cabin.low() + 10, SILL, 60,
                        58)).mesh());
        to.put(Shape.Sort.BODY, "cabin's roof", new Loft(new Rib(back, SILL, cabin.high() - 8, 64, 48), new Rib(back +
                60, 226, cabin.high(), 60, 50), new Rib(front - 88, 226, cabin.high(), 60, 50), new Rib(front - 74,
                        230, cabin .high() - 4, 58, 50)).mesh());
        to.put(Shape.Sort.BODY, "hind body", new Loft(new Rib(hind.back(), 160, 212, 6, 6), new Rib(hind.back() + 60,
                150, 216, 13, 11), new Rib(back, cabin.low() + 18, 235, 55, 46)).mesh());
        final Forms forms = new Forms();
        to.put(Shape.Sort.UNDER, "exhausts", forms.bar(new Vec3(-36, 136, nose.front() - 76), new Vec3(-50, 126, nose
                .front() - 104), 12), forms.bar(new Vec3(36, 136, nose.front() - 76), new Vec3(50, 126, nose.front()
                        - 104), 12));
        to.put(Shape.Sort.UNDER, "intake", forms.box(new Vec3(-13, nose.low() + 4, nose.front() - 52), new Vec3(13, nose
                .low() + 20, nose.front() - 40)));
    }

    /** All round the cabin over its sill, and what they are held by. */
    private void windows(final Room cabin, final Shapes to) {
        final double front = cabin.front();
        final double back = cabin.back();
        to.put(Shape.Sort.SCREEN, "windows", new Loft(new Rib(back + 60, SILL, 228, 63, 59), new Rib(front - 78, SILL,
                232, 63.5, 57), new Rib(front - 10, SILL, SILL + 8, 57, 53)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> frames = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (final double at : new double[] {back + 62, back + 150, back + 240, front - 84}) {
                frames.add(forms.bar(new Vec3(side * 64, SILL - 1, at), new Vec3(side * 59, 230, at), 4, 9));
            }
            frames.add(forms.bar(new Vec3(side * 57, 231, front - 78), new Vec3(side * 56, SILL + 4, front - 10), 5,
                    6));
        }
        frames.add(forms.bar(new Vec3(0, 233, front - 78), new Vec3(0, SILL + 9, front - 10), 4, 4));
        to.put(Shape.Sort.BODY, "windows' frames", frames);
    }

    /** Two in front, and what is before them. */
    private void seats(final Room cabin, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            final double at = side * 32;
            seats.add(forms.box(new Vec3(at - 21, 116, cabin.front() - 95), new Vec3(at + 21, 128, cabin.front() -
                    50)));
            seats.add(forms.box(new Vec3(at - 21, 126, cabin.front() - 106), new Vec3(at + 21, 200, cabin.front() -
                    95)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        new Crew(new Vec3(-32, 128, cabin.front() - 77)).drawn(to);
        to.put(Shape.Sort.CABIN, "instruments", forms.pane(8, new Vec3(-52, 146, cabin.front() - 24), new Vec3(52, 146,
                cabin.front() - 24), new Vec3(50, SILL + 2, cabin.front() - 18), new Vec3(-50, SILL + 2, cabin.front()
                        - 18)));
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
            struts.add(forms.bar(new Vec3(out * 62, 100, 24), new Vec3(out * 372, 243, 12), 5, 13));
            legs.add(forms.bar(new Vec3(out * 60, 160, 96), wheel.hub().minus(new Vec3(out * 14, 0, 0)), 9, 12));
            legs.add(forms.bar(new Vec3(out * 56, cabin.low() + 2, 96), wheel.hub().minus(new Vec3(out * 14, 4, 0)),
                    8));
            legs.add(forms.bar(new Vec3(out * 56, cabin.low() + 2, -10), wheel.hub().minus(new Vec3(out * 14, 4, 0)),
                    7));
        }
        final Wheeled tail = new Wheeled(sheet, "tail wheel", true);
        tail.drawn(to);
        legs.add(forms.bar(new Vec3(0, 160, -590), tail.hub().plus(new Vec3(0, 10, 4)), 7));
        to.put(Shape.Sort.BODY, "wings' struts", struts);
        to.put(Shape.Sort.METAL, "legs", legs);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(560, 243, 50), new Vec3(580, 252, 57));
        to.put(Shape.Sort.TAIL, "tail lamp", forms.box(new Vec3(-2.5, 350, -694), new Vec3(2.5, 354, -688)));
    }
}
