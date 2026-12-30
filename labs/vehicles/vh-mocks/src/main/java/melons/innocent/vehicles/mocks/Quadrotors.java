package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.bench.subject.Astride;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Fan;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * What one person flies on four rotors: the bot in the open on a narrow pod, the engine and its generator behind, a
 * frame on posts over both with an arm to every rotor, each of those in a hoop, and two skids under it all.
 *
 * @param engine what turns its generator
 */
record Quadrotors(InIt engine) implements Look {

    private static final double CM = 100;
    private static final int BLADES = 3;
    /** Of how many straight pieces a hoop is. */
    private static final int PIECES = 20;

    @Override
    public void drawn(final Sheet sheet, final Shapes to) {
        final Room pod = new Room(sheet, "pod");
        final Room frame = new Room(sheet, "frame");
        pod(pod, to);
        rider(pod, new Room(sheet, "rider"), to);
        new MotorForm(engine, -1).drawn(to, new Vec3(30, pod.high() + 6, pod.back() + 8));
        frame(pod, frame, to);
        skids(pod, new Room(sheet, "left skid"), new Room(sheet, "right skid"), to);
        final List<Fan> fans = ((Carried.ByFans) sheet.carried()).fans();
        final List<Block> hoops = sheet.blocks().stream().filter(block -> block.sort() == Block.Sort.WING).toList();
        final List<Mesh> arms = new ArrayList<>();
        final List<Mesh> motors = new ArrayList<>();
        for (int k = 0; k < fans.size(); k++) {
            final Vec3 hub = vec(fans.get(k).at());
            final Room hoop = new Room(sheet, hoops.get(k).name());
            hoop(hoops.get(k).name(), hoop, to);
            blades("rotor " + (k + 1), fans.get(k), to);
            final Forms forms = new Forms();
            final double low = hoop.low() + 3;
            arms.add(forms.bar(new Vec3(0, low, Math.signum(hub.z()) * 40), new Vec3(hub.x(), low, hub.z()), 7, 5));
            // and one across the hoop, which holds it
            final Vec3 aside = new Vec3(hub.z(), 0, -hub.x()).unit().times(hoop.half() - 2);
            arms.add(forms.bar(new Vec3(hub.x(), low, hub.z()).minus(aside), new Vec3(hub.x(), low,
                    hub.z()).plus(aside), 3, 3));
            motors.add(forms.moved(new Turned(Turned.About.UP, 9, 11).mesh(), new Vec3(hub.x(), hub.y() - 6, hub.z())));
        }
        to.put(Shape.Sort.UNDER, "arms", arms);
        to.put(Shape.Sort.METAL, "motors", motors);
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along()).times(CM);
    }

    private void pod(final Room pod, final Shapes to) {
        final double all = pod.half();
        to.put(Shape.Sort.BODY, "pod", new Loft(new Rib(pod.back(), pod.up(0.3), pod.up(0.9), 0.8 * all, 0.8 * all),
                new Rib(pod.along(0.2), pod.low(), pod.high(), all, all), new Rib(pod.along(0.6), pod.low(), pod.up(
                        0.84), 0.9 * all, all), new Rib(pod.along(0.86), pod.up(0.08), pod.up(0.9), 0.6 * all, 0.7
                                * all), new Rib(pod.front(), pod.up(0.36), pod.up(0.6), 0.2 * all, 0.24 * all))
                                        .mesh());
        final double foot = pod.up(0.84);
        final double at = pod.along(0.8);
        to.put(Shape.Sort.GLASS, "screen", new Forms().pane(1.5, new Vec3(-0.6 * all, foot, at), new Vec3(0.6 * all,
                foot, at), new Vec3(0.44 * all, foot + 40, at - 24), new Vec3(-0.44 * all, foot + 40, at - 24)));
        to.pair(Shape.Sort.LAMP, "lamps", new Vec3(4, pod.up(0.5), pod.front() - 14), new Vec3(11, pod.up(0.62), pod
                .front() - 7));
    }

    private void rider(final Room pod, final Room rider, final Shapes to) {
        final Forms forms = new Forms();
        final double low = pod.up(0.76);
        final double half = 0.62 * pod.half();
        final double back = rider.back() - 2;
        to.put(Shape.Sort.SEAT, "seat", forms.box(new Vec3(-half, low, back + 6), new Vec3(half, low + 9, back + 46)),
                forms.pane(7, new Vec3(-half, low, back + 6), new Vec3(half, low, back + 6), new Vec3(0.8 * half, rider
                        .up(0.55), back + 3), new Vec3(-0.8 * half, rider.up(0.55), back + 3)));
        final double seat = rider.along(0.35);
        final double hips = low + 9;
        final Vec3 grip = new Vec3(24, hips + 32, rider.front() + 2);
        to.put(Shape.Sort.UNDER, "handlebar", forms.bar(new Vec3(-30, grip.y(), grip.z()), new Vec3(30, grip.y(), grip
                .z()), 3), forms.bar(new Vec3(0, low, grip.z() + 8), new Vec3(0, grip.y(), grip.z()), 4));
        new Rider(new Vec3(0, hips, seat), new Astride(-4, new Vec3(grip.x(), grip.y() - hips, grip.z() - seat),
                new Vec3(20, pod.up(0.3) - hips, rider.front() + 14 - seat), 12)).drawn(to);
    }

    private void frame(final Room pod, final Room frame, final Shapes to) {
        final Forms forms = new Forms();
        final double all = frame.half();
        final double low = frame.low();
        final List<Mesh> bars = new ArrayList<>();
        for (final int side : new int[] {-1, 1}) {
            bars.add(forms.box(new Vec3(side < 0 ? -all : all - 5, low, frame.back()), new Vec3(side < 0 ? 5 - all :
                    all, low + 6, frame.front())));
            for (final double along : new double[] {0.12, 0.86}) {
                bars.add(forms.bar(new Vec3(side * 0.7 * pod.half(), pod.up(0.7), pod.along(along)), new Vec3(side
                        * (all - 2.5), low + 2, pod.along(along) * 0.72), 4));
            }
        }
        for (final double along : new double[] {0, 0.5, 1}) {
            final double at = frame.back() + 3 + along * (frame.front() - frame.back() - 6);
            bars.add(forms.box(new Vec3(-all, low, at - 3), new Vec3(all, low + 6, at + 3)));
        }
        to.put(Shape.Sort.UNDER, "frame", bars);
        // what the generator's power is shared out from
        to.box(Shape.Sort.CABIN, "battery", new Vec3(-0.6 * all, low + 6, -34), new Vec3(0.6 * all, frame.high(), 34));
    }

    private void skids(final Room pod, final Room left, final Room right, final Shapes to) {
        final Forms forms = new Forms();
        final List<Mesh> all = new ArrayList<>();
        for (final Room skid : List.of(left, right)) {
            all.add(forms.box(new Vec3(skid.middle() - skid.half(), skid.low(), skid.back()), new Vec3(skid.middle()
                    + skid.half(), skid.high(), skid.front())));
            for (final double along : new double[] {0.2, 0.8}) {
                all.add(forms.bar(new Vec3(Math.signum(skid.middle()) * 0.8 * pod.half(), pod.up(0.24), 0.8 *
                        skid.along(along)), new Vec3(skid.middle(), skid.high() - 2, skid.along(along)), 5, 3.5));
            }
        }
        to.put(Shape.Sort.METAL, "skids", all);
    }

    /** A ring as far round as its box is, of straight pieces. */
    private void hoop(final String name, final Room of, final Shapes to) {
        final Forms forms = new Forms();
        final double middle = of.along(0.5);
        final double far = of.half() - 1.5;
        final List<Mesh> pieces = new ArrayList<>();
        for (int k = 0; k < PIECES; k++) {
            final double one = 2 * Math.PI * (k - 0.5) / PIECES;
            final double next = 2 * Math.PI * (k + 0.5) / PIECES;
            pieces.add(forms.pane(3, of.at(far * Math.sin(one), of.low(), middle + far * Math.cos(one)), of.at(far *
                    Math.sin(next), of.low(), middle + far * Math.cos(next)), of.at(far * Math.sin(next), of.high(),
                            middle + far * Math.cos(next)), of.at(far * Math.sin(one), of.high(), middle + far *
                                    Math.cos(one))));
        }
        to.put(Shape.Sort.WING, name, pieces);
    }

    /** Its blades, drawn about their hub, about which they turn, each turned up at the edge that goes first. */
    private void blades(final String name, final Fan fan, final Shapes to) {
        final Forms forms = new Forms();
        final double reach = fan.reach() * CM;
        final double half = fan.blade() * CM / BLADES / 2;
        final List<Mesh> blades = new ArrayList<>();
        for (int blade = 0; blade < BLADES; blade++) {
            final double round = 2 * Math.PI * blade / BLADES;
            final Vec3 out = new Vec3(Math.sin(round), 0, Math.cos(round));
            final Vec3 first = new Vec3(out.z(), 0, -out.x()).times(fan.way()).plus(new Vec3(0, 0.22, 0));
            blades.add(forms.pane(1.4, out.times(8).minus(first.times(0.8 * half)), out.times(8).plus(first.times(0.8
                    * half)), out.times(reach).plus(first.times(0.7 * half)), out.times(reach).minus(first.times(0.7
                            * half))));
        }
        blades.add(new Turned(Turned.About.UP, 8, 5).mesh());
        to.spinning(Shape.Sort.ROTOR, name, blades, vec(fan.at()), Shape.Spins.FAN);
    }
}
