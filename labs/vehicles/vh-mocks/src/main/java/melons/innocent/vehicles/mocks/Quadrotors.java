package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * What one person flies on four rotors: the bot in the open, its feet in a tub, a stick to either hand and its
 * instruments ahead of it; behind its seat the generator, the engine that turns it, the tank and what cools them; a
 * frame on posts over it all with an arm to every rotor ({@link Hooped}) and the battery on it; and two skids.
 *
 * @param engine what turns its generator
 */
record Quadrotors(InIt engine) implements Look {

    private static final double CM = 100;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room pod = new Room(sheet, "pod");
        final Room frame = new Room(sheet, "frame");
        tub(pod, to);
        nose(pod, to);
        rider(pod, new Room(sheet, "rider"), to);
        behind(pod, new Room(sheet, "engine"), to);
        frame(pod, frame, to);
        skids(pod, new Room(sheet, "left skid"), new Room(sheet, "right skid"), to);
        final List<Fan> fans = ((Carried.ByFans) sheet.carried()).fans();
        final List<Block> hoops = sheet.blocks().stream().filter(block -> block.sort() == Block.Sort.WING).toList();
        for (int k = 0; k < fans.size(); k++) {
            final Room hoop = new Room(sheet, hoops.get(k).name());
            new Hooped(fans.get(k), hoop, k + 1).drawn(new Vec3(Math.signum(hoop.middle()) * (frame.half() - 4), hoop
                    .low() + 3, Math.signum(hoop.along(0.5)) * 0.66 * frame.front()), to);
        }
        lamps(hoops.stream().map(hoop -> new Room(sheet, hoop.name())).toList(), to);
    }

    /** What its feet are in, open over its legs, and closed behind its seat, on a keel. */
    private void tub(final Room pod, final Shapes to) {
        final Forms forms = new Forms();
        final double all = pod.half();
        final double floor = pod.up(0.24);
        final double front = pod.along(0.76);
        final double seat = pod.along(0.42);
        to.put(Shape.Sort.BODY, "pod", new Loft(new Rib(pod.back(), pod.up(0.34), pod.up(0.84), 0.62 * all, 0.7 * all),
                new Rib(pod.along(0.12), pod.up(0.16), pod.up(0.94), 0.86 * all, 0.94 * all), new Rib(pod.along(0.26),
                        pod.up(0.12), pod.high(), 0.92 * all, all), new Rib(seat, pod.up(0.12), pod.high(), 0.92 * all,
                                all)).mesh(),
                wall(pod, floor, seat, front, 1), wall(pod, floor, seat, front, -1));
        to.put(Shape.Sort.CABIN, "keel", new Loft(new Rib(pod.along(0.06), pod.up(0.14), pod.up(0.3), 0.3 * all, 0.6
                * all), new Rib(pod.along(0.24), pod.low(), pod.up(0.2), 0.5 * all, 0.9 * all), new Rib(pod.along(0.72),
                        pod.low(), floor, 0.5 * all, 0.86 * all), new Rib(pod.along(0.94), pod.up(0.2), pod.up(0.34),
                                0.24 * all, 0.42 * all)).mesh());
        to.pair(Shape.Sort.CABIN, "stripes", new Vec3(0.86 * all, pod.up(0.62), pod.along(0.2)), new Vec3(all + 0.8, pod
                .up(0.7), seat));
        to.put(Shape.Sort.METAL, "footrests", forms.bar(new Vec3(-0.8 * all, floor + 5, front - 12), new Vec3(0.8 * all,
                floor + 5, front - 12), 3));
    }

    private Mesh wall(final Room pod, final double floor, final double back, final double front, final int side) {
        final double all = side * pod.half();
        return new Forms().pane(2.4, new Vec3(0.84 * all, floor - 2, back - 2), new Vec3(0.78 * all, floor - 2, front),
                new Vec3(0.88 * all, pod.up(0.9), front), new Vec3(0.96 * all, pod.up(0.72), back - 2));
    }

    /** What is ahead of its feet: the nose with its lamps, the screen, and what it reads. */
    private void nose(final Room pod, final Shapes to) {
        final Forms forms = new Forms();
        final double all = pod.half();
        final double at = pod.along(0.76);
        to.put(Shape.Sort.BODY, "nose", new Loft(new Rib(at - 2, pod.up(0.18), pod.up(0.92), 0.8 * all, 0.9 * all),
                new Rib(pod.along(0.86), pod.up(0.2), pod.up(0.9), 0.66 * all, 0.76 * all), new Rib(pod.along(0.94), pod
                        .up(0.28), pod.up(0.78), 0.44 * all, 0.52 * all), new Rib(pod.front(), pod.up(0.4), pod.up(
                                0.62), 0.16 * all, 0.2 * all)).mesh());
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(5, pod.up(0.44), pod.front() - 12), new Vec3(13, pod.up(0.58), pod
                .front() - 4.5));
        final double foot = pod.up(0.9);
        final double top = foot + 38;
        final Vec3 low = new Vec3(0.46 * all, foot, at + 9);
        final Vec3 high = new Vec3(0.36 * all, top, at - 12);
        final Vec3 lowOut = new Vec3(0.88 * all, foot, at - 6);
        final Vec3 highOut = new Vec3(0.68 * all, top - 5, at - 22);
        to.put(Shape.Sort.SCREEN, "screen", forms.pane(1.2, to.left(low), low, high, to.left(high)), forms.pane(1.2,
                low, lowOut, highOut, high), forms.pane(1.2, to.left(high), to.left(highOut), to.left(lowOut), to.left(
                        low)));
        final double dial = pod.high() + 9;
        to.put(Shape.Sort.CABIN, "instruments", forms.bar(new Vec3(0, pod.up(0.8), at - 4), new Vec3(0, dial, at - 10),
                7, 4), forms.pane(5, new Vec3(-17, dial - 7, at - 13), new Vec3(17, dial - 7, at - 13), new Vec3(17,
                        dial + 9, at - 7), new Vec3(-17, dial + 9, at - 7)));
        to.put(Shape.Sort.LAMP, "dials", dial(-9.5, dial, at), dial(0, dial, at), dial(9.5, dial, at));
    }

    /** One of what it reads, on the side toward it. */
    private Mesh dial(final double across, final double up, final double at) {
        return new Forms().pane(0.8, new Vec3(across - 3.8, up - 4, at - 14.6), new Vec3(across + 3.8, up - 4, at
                - 14.6), new Vec3(across + 3.8, up + 5.4, at - 11), new Vec3(across - 3.8, up + 5.4, at - 11));
    }

    private void rider(final Room pod, final Room rider, final Shapes to) {
        final Forms forms = new Forms();
        final double low = pod.up(0.76);
        final double half = 0.62 * pod.half();
        final double back = rider.back() - 2;
        final double high = rider.up(0.6);
        final List<Mesh> seat = new ArrayList<>(List.of(forms.box(new Vec3(-half, low, back + 6), new Vec3(half, low
                + 9, back + 46)), forms.pane(6, new Vec3(-half, low, back + 5), new Vec3(half, low, back + 5), new Vec3(
                        0.84 * half, high, back), new Vec3(-0.84 * half, high, back)), forms.box(new Vec3(-9, high + 5,
                                back - 4), new Vec3(9, high + 22, back + 2))));
        for (final int side : new int[] {-1, 1}) {
            seat.add(forms.bar(new Vec3(side * half, low + 14, back + 9), new Vec3(side * 0.86 * half, high - 2, back
                    + 4), 4, 9));
            seat.add(forms.bar(new Vec3(side * half, low + 9, back + 8), new Vec3(side * half, low + 9, back + 44), 4,
                    5));
        }
        to.put(Shape.Sort.SEAT, "seat", seat);
        to.put(Shape.Sort.METAL, "headrest's posts", forms.bar(new Vec3(-5, high - 4, back), new Vec3(-5, high + 8, back
                - 1), 1.6), forms.bar(new Vec3(5, high - 4, back), new Vec3(5, high + 8, back - 1), 1.6));
        final double at = rider.along(0.35);
        final double hips = low + 9;
        final Vec3 grip = new Vec3(24, hips + 26, rider.front() - 2);
        sticks(pod, grip, to);
        new Rider(new Vec3(0, hips, at), new Astride(-4, new Vec3(grip.x(), grip.y() - hips, grip.z() - at),
                new Vec3(19, pod.up(0.38) - hips, rider.front() + 18 - at), 12)).drawn(to);
    }

    /** One to either hand, on the side of the tub. */
    private void sticks(final Room pod, final Vec3 grip, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 foot = new Vec3(0.84 * pod.half(), pod.up(0.78), grip.z() + 4);
        final Vec3 top = grip.plus(new Vec3(0, 6, 1));
        final Vec3 low = grip.plus(new Vec3(0, -6, -0.6));
        to.put(Shape.Sort.METAL, "sticks", forms.bar(foot, low, 2.4), forms.bar(to.left(foot), to.left(low), 2.4));
        to.put(Shape.Sort.UNDER, "grips", forms.bar(low, top, 4.4), forms.bar(to.left(low), to.left(top), 4.4));
    }

    /** Behind the seat: the generator on the end of its engine, the engine, the tank over it, and what cools it. */
    private void behind(final Room pod, final Room bay, final Shapes to) {
        final Forms forms = new Forms();
        final Vec3 crank = new Vec3(engine.at().across(), engine.at().up(), engine.at().along()).times(CM);
        new MotorForm(engine, -1).drawn(to, new Vec3(30, pod.high() + 6, pod.back() + 4));
        to.put(Shape.Sort.METAL, "generator", forms.moved(new Turned(Turned.About.ALONG, new double[] {0, -8},
                new double[] {15, -8}, new double[] {16, -6}, new double[] {16, 5}, new double[] {12, 8}, new double[] {
                    0, 8}).mesh(), new Vec3(0, crank.y(), bay.front() - 9)));
        to.put(Shape.Sort.UNDER, "engine's bed", forms.box(new Vec3(-24, pod.high() - 2, bay.back() + 6), new Vec3(-18,
                pod.high() + 6, bay.front())), forms.box(new Vec3(18, pod.high() - 2, bay.back() + 6), new Vec3(24, pod
                        .high() + 6, bay.front())));
        final double tank = bay.high() + 2;
        to.put(Shape.Sort.BODY, "tank", new Loft(new Rib(bay.back() + 12, tank + 3, tank + 14, 17, 14), new Rib(bay
                .back() + 20, tank, tank + 19, 22, 17), new Rib(bay.front() - 14, tank, tank + 19, 22, 17), new Rib(bay
                        .front() - 6, tank + 3, tank + 14, 17, 14)).mesh());
        to.put(Shape.Sort.METAL, "tank's cap", forms.moved(new Turned(Turned.About.UP, 4, 2.4).mesh(), new Vec3(0, tank
                + 20, bay.along(0.5))));
        final List<Mesh> straps = new ArrayList<>();
        for (final double along : new double[] {0.36, 0.7}) {
            for (final int side : new int[] {-1, 1}) {
                straps.add(forms.bar(new Vec3(side * 19, tank + 10, bay.along(along)), new Vec3(side * 22.5, CM * 1.86,
                        bay .along(along)), 1.4, 5));
            }
        }
        to.put(Shape.Sort.METAL, "tank's straps", straps);
        final double sill = pod.high() + 8;
        for (final int side : new int[] {-1, 1}) {
            final List<Mesh> slats = new ArrayList<>();
            for (int slat = 0; slat < 7; slat++) {
                slats.add(forms.box(new Vec3(side * 9 - 7, sill + 4.6 * slat, bay.back() + 1), new Vec3(side * 9 + 7,
                        sill + 4.6 * slat + 2, bay.back() + 5)));
            }
            slats.add(forms.box(new Vec3(side * 9 - 8, sill - 2, bay.back() + 4.6), new Vec3(side * 9 + 8, sill + 33,
                    bay .back() + 8)));
            to.put(Shape.Sort.UNDER, side < 0 ? "left radiator" : "right radiator", slats);
        }
    }

    private void frame(final Room pod, final Room frame, final Shapes to) {
        final Forms forms = new Forms();
        final double all = frame.half();
        final double low = frame.low();
        final List<Mesh> bars = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            bars.add(forms.box(new Vec3(side < 0 ? -all : all - 5, low, frame.back()), new Vec3(side < 0 ? 5 - all :
                    all, low + 6, frame.front())));
            final Vec3 front = new Vec3(side * 0.86 * pod.half(), pod.up(0.86), pod.along(0.79));
            final Vec3 back = new Vec3(side * 0.8 * pod.half(), pod.up(0.9), pod.along(0.1));
            final Vec3 mid = new Vec3(side * 0.94 * pod.half(), pod.up(0.96), pod.along(0.34));
            final double top = side * (all - 2.5);
            bars.add(forms.bar(front, new Vec3(top, low + 2, 0.78 * front.z()), 4, 5));
            bars.add(forms.bar(back, new Vec3(top, low + 2, 0.86 * back.z()), 4, 5));
            bars.add(forms.bar(mid, new Vec3(top, low + 2, mid.z() + 4), 4, 5));
            bars.add(forms.bar(mid, new Vec3(top, low + 2, 0.82 * back.z()), 2.6));
        }
        for (final double along : new double[] {0, 0.19, 0.5, 0.81, 1}) {
            final double at = frame.back() + 3 + along * (frame.front() - frame.back() - 6);
            bars.add(forms.box(new Vec3(-all, low, at - 3), new Vec3(all, low + 6, at + 3)));
        }
        to.put(Shape.Sort.UNDER, "frame", bars);
        // the battery, and what the power is shared out by
        to.put(Shape.Sort.CABIN, "battery", new Loft(new Rib(-52, low + 6, frame.high() - 3, 0.7 * all, 0.6 * all),
                new Rib(-46, low + 6, frame.high(), 0.76 * all, 0.66 * all), new Rib(12, low + 6, frame.high(), 0.76
                        * all, 0.66 * all), new Rib(18, low + 6, frame.high() - 3, 0.7 * all, 0.6 * all)).mesh());
        to.box(Shape.Sort.METAL, "sharing box", new Vec3(-0.5 * all, low + 6, 26), new Vec3(0.5 * all, frame.high() - 2,
                52));
    }

    /** Two, turned up ahead, on two legs each. */
    private void skids(final Room pod, final Room left, final Room right, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> all = new ArrayList<>();
        for (final Room skid : List.of(left, right)) {
            final double thick = skid.tall();
            final double side = Math.signum(skid.middle());
            all.add(forms.box(new Vec3(skid.middle() - skid.half(), skid.low(), skid.back()), new Vec3(skid.middle()
                    + skid.half(), skid.high(), skid.along(0.9))));
            all.add(forms.bar(new Vec3(skid.middle(), skid.low() + thick / 2, skid.along(0.89)), new Vec3(skid.middle(),
                    skid.high() + 9, skid.front() - 1), 2 * skid.half(), 0.8 * thick));
            for (final double along : new double[] {0.2, 0.78}) {
                final Vec3 knee = new Vec3(side * (pod.half() + 22), pod.up(0.18), 0.9 * skid.along(along));
                all.add(forms.bar(new Vec3(side * 0.5 * pod.half(), pod.up(0.16), 0.84 * skid.along(along)), knee, 5,
                        3.6));
                all.add(forms.bar(knee, new Vec3(skid.middle(), skid.high() - 2, skid.along(along)), 5, 3.6));
            }
        }
        to.put(Shape.Sort.METAL, "skids", all);
    }

    /** White ahead and red behind, on the hoops, so it is seen which way it points. */
    private void lamps(final List<Room> hoops, final Shapes to) {
        final Forms forms = new Forms();
        for (int k = 0; k < hoops.size(); k++) {
            final Room hoop = hoops.get(k);
            final double end = Math.signum(hoop.along(0.5));
            final Vec3 at = hoop.at(0, hoop.up(0.5), end > 0 ? hoop.front() - 1 : hoop.back() + 1);
            to.put(end > 0 ? Shape.Sort.LAMP : Shape.Sort.TAIL, "hoop's lamp " + (k + 1), forms.box(at.minus(new Vec3(6,
                    1.6, 2)), at.plus(new Vec3(6, 1.6, 2))));
        }
    }
}
