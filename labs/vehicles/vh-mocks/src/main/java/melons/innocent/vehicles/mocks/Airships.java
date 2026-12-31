package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Gasbag;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * An airship: a long round bag with three fins at its tail, people under it behind windows all round, an engine out at
 * either side and one at the very end. It is drawn with its propellers ahead; those that swivel turn with the gears
 * that hold them.
 */
record Airships() implements Look {

    private static final double CM = 100;
    private static final int LENGTHS = 28;
    /** How high the windows of what people sit in begin and end, and how high its seats are. */
    private static final double SILL = 185;
    private static final double HEAD = 285;
    private static final double SEAT = 142;
    /** How far in from its propeller's hub what turns that is seen to turn about, which is on the same line across. */
    private static final double IN = 20;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Carried.ByGas by = (Carried.ByGas) sheet.carried();
        bag(by.bag(), to);
        final Room saloon = new Room(sheet, "saloon");
        final Room cockpit = new Room(sheet, "cockpit");
        gondola(saloon, cockpit, by.bag(), to);
        new Seated(cockpit, SEAT, 50).drawn(to);
        seats(saloon, to);
        new Surfaces(by.fins().get(0), "upper fin", 0.1).drawn(to);
        new Surfaces(by.fins().get(1), "lower fins", 0.1).drawn(to);
        beside("left", new Room(sheet, "left engine"), by.left().fan(), by.bag(), to);
        beside("right", new Room(sheet, "right engine"), by.right().fan(), by.bag(), to);
        tail(new Room(sheet, "tail engine"), by, to);
        wheels(sheet, saloon, by.bag(), to);
    }

    /** Its lengths shorter toward its ends, where it curves in the most. */
    private void bag(final Gasbag bag, final Shapes to) {
        final double[][] outline = new double[LENGTHS + 1][];
        for (int k = 0; k <= LENGTHS; k++) {
            final double along = -Math.cos(Math.PI * k / LENGTHS) * bag.length() / 2;
            outline[k] = new double[] {k == 0 || k == LENGTHS ? 0 : bag.reach(along) * CM, along * CM};
        }
        to.put(Shape.Sort.BODY, "bag", new Forms().moved(new Turned(Turned.About.ALONG, outline).mesh(), vec(bag
                .middle())));
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along()).times(CM);
    }

    /** How high the underside of its bag is, so far along. */
    private double under(final Gasbag bag, final double along) {
        return (bag.middle().up() - bag.reach(along / CM - bag.middle().along())) * CM;
    }

    /** Its floor and sides, its windows and what stands between those, and its roof, up into the bag. */
    private void gondola(final Room saloon, final Room cockpit, final Gasbag bag, final Shapes to) {
        final double low = saloon.low();
        final double all = saloon.half();
        final double back = saloon.back();
        final double nose = cockpit.front();
        to.put(Shape.Sort.BODY, "gondola", new Loft(new Rib(back, low + 40, SILL, 70, 88), new Rib(back + 90, low, SILL,
                92, all), new Rib(cockpit.back() + 90, low, SILL, 92, all), new Rib(nose - 70, low + 12, SILL - 8, 74,
                        96), new Rib(nose, low + 46, SILL - 22, 40, 52)).mesh());
        to.put(Shape.Sort.GLASS, "side windows", new Loft(new Rib(back + 6, SILL, HEAD, 86, 80), new Rib(back + 90,
                SILL, HEAD, all - 2, 104), new Rib(cockpit.back(), SILL, HEAD, all - 2, 104)).mesh());
        to.put(Shape.Sort.SCREEN, "windscreen", new Loft(new Rib(cockpit.back(), SILL, HEAD, all - 2, 104), new Rib(
                cockpit.back() + 90, SILL, HEAD, all - 2, 102), new Rib(nose - 70, SILL - 8, HEAD - 6, 94, 80), new Rib(
                        nose - 4, SILL - 22, SILL - 14, 50, 46)).mesh());
        to.put(Shape.Sort.BODY, "gondola's roof", new Loft(new Rib(back, HEAD, under(bag, back) + 30, 84, 90), new Rib(
                back + 90, HEAD, under(bag, back + 90) + 30, 108, 110), new Rib(cockpit.back() + 90, HEAD, under(bag,
                        cockpit.back() + 90) + 30, 106, 110), new Rib(nose - 66, HEAD - 6, under(bag, nose - 66) + 30,
                                84, 88)).mesh());
        final Forms forms = new Forms();
        final List<Mesh> posts = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (double along = back + 90; along < cockpit.back() + 100; along += 130) {
                posts.add(forms.bar(new Vec3(side * (all - 2), SILL - 2, along), new Vec3(side * 105, HEAD + 2, along),
                        5, 9));
            }
            posts.add(forms.bar(new Vec3(side * 95, SILL - 10, nose - 70), new Vec3(side * 81, HEAD - 5, nose - 70), 6,
                    7));
        }
        posts.add(forms.bar(new Vec3(0, SILL - 16, nose - 5), new Vec3(0, HEAD - 6, nose - 68), 5, 6));
        to.put(Shape.Sort.UNDER, "windows' posts", posts);
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(16, low + 56, nose - 12), new Vec3(32, low + 70, nose + 2));
    }

    /** Two rows for those who are taken along. */
    private void seats(final Room saloon, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> seats = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            for (double along = saloon.back() + 110; along < saloon.front() - 60; along += 95) {
                seats.add(forms.box(new Vec3(side * 62 - 24, SEAT - 14, along), new Vec3(side * 62 + 24, SEAT, along
                        + 48)));
                seats.add(forms.box(new Vec3(side * 62 - 24, SEAT - 2, along - 9), new Vec3(side * 62 + 24, SEAT + 66,
                        along + 1)));
            }
        }
        to.put(Shape.Sort.SEAT, "saloon's seats", seats);
    }

    /** An engine on its struts, the arm that holds the gears before it, and those with their propeller. */
    private void beside(final String called, final Room engine, final Fan fan, final Gasbag bag, final Shapes to) {
        final Vec3 hub = vec(fan.at());
        final Forms forms = new Forms();
        final double in = engine.middle() > 0 ? -1 : 1;
        to.put(Shape.Sort.BODY, called + " engine", new Loft(engine.middle(), List.of(new Rib(engine.back(), engine.up(
                0.3), engine.up(0.75), 14, 12), new Rib(engine.along(0.3), engine.low(), engine.high(), engine.half(),
                        0.8 * engine.half()), new Rib(engine.along(0.8), engine.low(), engine.high(), engine.half(), 0.8
                                * engine.half()), new Rib(engine.front(), engine.up(0.1), engine.up(0.75), 26,
                                        20))).mesh());
        final List<Mesh> struts = new ArrayList<>();
        for (final double[] end : new double[][] {{engine.along(0.15), 60}, {engine.along(0.8), 60}, {engine.along(0.5),
            -190}}) {
            final double high = bag.middle().up() * CM - 40 + end[1];
            final double round = bag.reach(end[0] / CM) * CM;
            final double off = high - bag.middle().up() * CM;
            struts.add(forms.bar(new Vec3(engine.middle() + in * 20, engine.up(0.5), end[0]), new Vec3(-in * (Math.sqrt(
                    round * round - off * off) - 12), high, end[0]), 9, 14));
        }
        struts.add(forms.bar(new Vec3(engine.middle(), engine.up(0.3), engine.front() - 20), new Vec3(engine.middle(),
                hub.y() - 26, hub.z() - 14), 14, 12));
        to.put(Shape.Sort.UNDER, called + " engine's struts", struts);
        geared(called, hub, new Vec3(in * IN, 0, 0), -1, to);
        new Propelling(fan, called + " propeller", 19, 34).drawn(to);
    }

    /** The gears a propeller turns with as it swivels, behind it or before it, seen from {@code aside} of its hub. */
    private void geared(final String called, final Vec3 hub, final Vec3 aside, final int way, final Shapes to) {
        final Vec3 at = hub.plus(aside);
        to.spinning(Shape.Sort.METAL, called + " propeller's gears", List.of(new Forms().moved(new Turned(
                Turned.About.ALONG, 19, 54).mesh(), new Vec3(0, 0, way * 38).minus(aside))), at, Shape.Spins.SHAFT);
    }

    /** The engine at the end of its bag, the propeller behind that, and the one that pushes its tail aside. */
    private void tail(final Room engine, final Carried.ByGas by, final Shapes to) {
        final Vec3 hub = vec(by.rear().fan().at());
        final Vec3 beside = vec(by.aside().fan().at());
        final Forms forms = new Forms();
        to.put(Shape.Sort.BODY, "tail engine", new Loft(new Rib(engine.back(), engine.up(0.15), engine.high(), 20, 18),
                new Rib(engine.along(0.4), engine.low(), engine.high(), engine.half()), new Rib(engine.front() + 60,
                        engine.low() - 6, engine.high() + 6, engine.half() + 6)).mesh());
        to.put(Shape.Sort.UNDER, "tail engine's arm", List.of(forms.bar(new Vec3(0, engine.high() - 8, engine.back()
                + 12), new Vec3(0, hub.y() + 34, hub.z() + 16), 12, 14), forms.bar(new Vec3(engine.half() - 8, beside
                        .y(), beside.z()), beside.minus(new Vec3(4, 0, 0)), 16)));
        geared("tail", hub, new Vec3(IN, 0, 0), 1, to);
        new Propelling(by.rear().fan(), "tail propeller", 17, 20).drawn(to);
        new Bladed(by.aside().fan(), "tail's rotor aside").drawn(to);
    }

    private void wheels(final Sheet sheet, final Room saloon, final Gasbag bag, final Shapes to) {
        final Forms forms = new Forms();
        final Wheeled left = new Wheeled(sheet, "left wheel");
        final Wheeled right = new Wheeled(sheet, "right wheel");
        final Wheeled tail = new Wheeled(sheet, "tail wheel", true);
        List.of(left, right, tail).forEach(wheel -> wheel.drawn(to));
        final double middle = left.hub().z();
        final Vec3 fork = tail.hub().plus(new Vec3(0, 50, 0));
        final List<Mesh> legs = new ArrayList<>(List.of(forms.bar(left.hub(), right.hub(), 8), forms.bar(new Vec3(0,
                left .hub().y(), middle), new Vec3(0, saloon.low() + 10, middle + 10), 14)));
        for (final int side : new int[] {-1, 1}) {
            legs.add(forms.bar(tail.hub().plus(new Vec3(side * 15, 0, 0)), fork.plus(new Vec3(side * 15, 2, 0)), 5));
            legs.add(forms.bar(fork, new Vec3(side * 110, under(bag, tail.hub().z() - 60) + 40, tail.hub().z() - 60),
                    9));
        }
        legs.add(forms.bar(fork.minus(new Vec3(17, 0, 0)), fork.plus(new Vec3(17, 0, 0)), 7));
        legs.add(forms.bar(fork, new Vec3(0, under(bag, tail.hub().z() + 130) + 40, tail.hub().z() + 130), 9));
        to.put(Shape.Sort.UNDER, "wheels' legs", legs);
    }
}
