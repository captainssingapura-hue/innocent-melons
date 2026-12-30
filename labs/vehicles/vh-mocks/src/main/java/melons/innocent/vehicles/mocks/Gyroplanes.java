package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * A light open gyroplane, the bot flying it: a low pod with nothing over it but a small screen, a seat behind the
 * first, a mast with two blades on it, an engine with its propeller behind that, and a tail of three fins on a tube.
 *
 * @param engine what pushes it
 */
record Gyroplanes(InIt engine) implements Look {

    private static final double CM = 100;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.OnWings by = (Carried.OnWings) sheet.carried();
        final Fan over = by.blown().orElseThrow().fan();
        final Fan pushes = by.propellers().getFirst().fan();
        final Room pod = new Room(sheet, "pod");
        final Room boom = new Room(sheet, "boom");
        pod(pod, to);
        seats(pod, new Room(sheet, "rider"), new Room(sheet, "second seat"), to);
        mast(new Room(sheet, "mast"), new Room(sheet, "engine"), vec(over.at()), to);
        new MotorForm(engine, -1).drawn(to, new Vec3(26, 100, -68));
        rotor(over, to);
        new Propelling(pushes, "propeller", 9, 9).drawn(to);
        to.put(Shape.Sort.UNDER, "propeller's shaft", new Forms().bar(vec(pushes.at()).plus(new Vec3(0, 0, 4)), vec(
                pushes.at()).plus(new Vec3(0, 0, 26)), 8));
        to.box(Shape.Sort.UNDER, "boom", new Vec3(-boom.half(), boom.low(), boom.back()), new Vec3(boom.half(), boom
                .high(), boom.front() + 4));
        new Surfaces(by.wings().get(0), "tailplane", 0.1).drawn(to);
        new Surfaces(by.wings().get(1), "fin", 0.1).drawn(to);
        new Surfaces(by.wings().get(2), "outer fin", 0.1).drawn(to);
        legs(sheet, pod, to);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across() * CM, spot.up() * CM, spot.along() * CM);
    }

    private void pod(final Room pod, final Shapes to) {
        final double all = pod.half();
        to.put(Shape.Sort.BODY, "pod", new Loft(new Rib(pod.back(), pod.up(0.05), pod.up(0.8), 0.72 * all, 0.72 * all),
                new Rib(pod.along(0.2), pod.low(), pod.up(0.86), 0.9 * all, all), new Rib(pod.along(0.6), pod.low(), pod
                        .up(0.8), 0.86 * all, all), new Rib(pod.along(0.82), pod.up(0.1), pod.high(), 0.6 * all, 0.72
                                * all), new Rib(pod.front(), pod.up(0.36), pod.up(0.6), 0.16 * all, 0.2 * all)).mesh());
        final double foot = pod.high() - 6;
        final double at = pod.along(0.76);
        to.put(Shape.Sort.SCREEN, "screen", new Forms().pane(1.5, new Vec3(-0.6 * all, foot, at), new Vec3(0.6 * all,
                foot, at), new Vec3(0.4 * all, foot + 40, at - 26), new Vec3(-0.4 * all, foot + 40, at - 26)));
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(4, pod.up(0.5), pod.front() - 12), new Vec3(11, pod.up(0.62), pod
                .front() - 6));
    }

    private void seats(final Room pod, final Room rider, final Room second, final Shapes to) {
        final Forms forms = new Forms();
        final double low = pod.up(0.7);
        final List<Mesh> seats = new ArrayList<>();
        for (final double back : new double[] {rider.back() - 4, second.back() + 2}) {
            final double high = back < second.along(0.5) ? second.high() : rider.up(0.55);
            seats.add(forms.box(new Vec3(-second.half(), low, back + 6), new Vec3(second.half(), low + 9, back + 48)));
            seats.add(forms.pane(7, new Vec3(-second.half(), low, back + 6), new Vec3(second.half(), low, back + 6),
                    new Vec3(0.8 * second.half(), high, back + 3.5), new Vec3(-0.8 * second.half(), high, back + 3.5)));
        }
        to.put(Shape.Sort.SEAT, "seats", seats);
        final double seat = rider.along(0.35);
        final double hips = low + 9;
        final Vec3 grip = new Vec3(24, hips + 34, rider.front() + 2);
        to.put(Shape.Sort.UNDER, "handlebar", forms.bar(new Vec3(-30, grip.y(), grip.z()), new Vec3(30, grip.y(), grip
                .z()), 3), forms.bar(new Vec3(0, low, grip.z() + 8), new Vec3(0, grip.y(), grip.z()), 4));
        final double peg = pod.up(0.3);
        new Rider(new Vec3(0, hips, seat), new Astride(-4, new Vec3(grip.x(), grip.y() - hips, grip.z() - seat),
                new Vec3(20, peg - hips, rider.front() + 14 - seat), 12)).drawn(to);
    }

    private void mast(final Room mast, final Room engine, final Vec3 hub, final Shapes to) {
        final Forms forms = new Forms();
        final double at = mast.along(0.5);
        to.put(Shape.Sort.UNDER, "mast", forms.box(new Vec3(-4, mast.low(), at - 5), new Vec3(4, mast.high(), at + 5)),
                forms.bar(new Vec3(26, engine.low(), engine.along(0.3)), new Vec3(3, mast.up(0.72), at - 3), 4), forms
                        .bar(new Vec3(-26, engine.low(), engine.along(0.3)), new Vec3(-3, mast.up(0.72), at - 3), 4),
                forms.box(new Vec3(-30, engine.low(), engine.back() + 18), new Vec3(-24, engine.low() + 6, at)), forms
                        .box(new Vec3(24, engine.low(), engine.back() + 18), new Vec3(30, engine.low() + 6, at)));
        to.put(Shape.Sort.METAL, "rotor's head", forms.bar(new Vec3(0, mast.high() - 4, at), hub, 9));
    }

    /** Two long blades on one bar, drawn about their hub, about which they turn and lean. */
    private void rotor(final Fan by, final Shapes to) {
        final Forms forms = new Forms();
        final double reach = by.reach() * CM;
        final double half = by.blade() * CM / 4;
        final List<Mesh> blades = new ArrayList<>();
        for (final int way : new int[] {-1, 1}) {
            blades.add(forms.pane(2.6, new Vec3(way * 45, 1, -half), new Vec3(way * 45, 1, half), new Vec3(way * reach,
                    9, half), new Vec3(way * reach, 9, -half)));
        }
        blades.add(forms.box(new Vec3(-48, -2, -5), new Vec3(48, 3, 5)));
        to.spinning(Shape.Sort.ROTOR, "rotor's blades", blades, vec(by.at()), Shape.Spins.FAN);
    }

    private void legs(final Sheet sheet, final Room pod, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 body = new Vec3(0.5 * pod.half(), pod.up(0.3), pod.back() + 14);
        final List<Mesh> legs = new ArrayList<>();
        for (final String side : new String[] {"left", "right"}) {
            final Wheeled wheel = new Wheeled(sheet, side + " wheel");
            wheel.drawn(to);
            final double out = Math.signum(wheel.hub().x());
            legs.add(forms.bar(out > 0 ? body : to.left(body), wheel.hub().plus(new Vec3(-out * 7, 2, 0)), 9, 3.5));
        }
        final Wheeled nose = new Wheeled(sheet, "nose wheel", true);
        nose.drawn(to);
        for (final int side : new int[] {-1, 1}) {
            legs.add(forms.bar(nose.hub().plus(new Vec3(side * 8, 0, 0)), new Vec3(side * 8, pod.up(0.3), nose.hub().z()
                    - 6), 3));
        }
        to.put(Shape.Sort.UNDER, "legs", legs);
    }
}
