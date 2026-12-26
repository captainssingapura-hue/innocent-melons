package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.bench.subject.Tone;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A robot on four legs as it is drawn: a low trunk with a short head, and four legs of two bones each, every one
 * reaching from its hip to wherever its foot is; and four arms, hinged at its hips and shoulders, that lie folded
 * along its flanks or stand out with a propeller at the end of each. A metre long and 65 cm tall at full size; its
 * trunk lies along the line through its two pairs of feet. Boxes, in the avatar's metals.
 *
 * @param size how big it is, of full size
 */
public record Hound(double size) {

    private static final double HIPS = 45;
    private static final double SPAN = 70;
    private static final double ASIDE = 14;
    private static final double BONE = 27;
    private static final double SOLE = 3;
    private static final int FEET = 4;
    /** An arm: where it is hinged, aside and how high, how long it is, and how long a blade at its end. */
    private static final double HINGE = 12;
    private static final double SHOULDER = 57;
    private static final double ARM = 32;
    private static final double BLADE = 25;
    private static final double MOTOR = 66;

    /**
     * How it stands.
     *
     * @param middle  the spot under its middle, as high as midway between its pairs of feet
     * @param right   the way to its right, one long
     * @param up      the way up through its back
     * @param forward the way it lies, front to rear tilted as its feet are
     * @param feet    where its feet are: front left, front right, rear left, rear right
     * @param arms    how far its arms are out, from nothing, folded, to one
     * @param spun    how far its propellers have turned, in degrees
     */
    public record Stood(Vec3 middle, Vec3 right, Vec3 up, Vec3 forward, List<Vec3> feet, double arms,
                        double spun) {

        private Vec3 at(final double across, final double high, final double along, final double size) {
            return middle.plus(right.times(across * size)).plus(up.times(high * size))
                    .plus(forward.times(along * size));
        }
    }

    /** Its parts in the world, its head left out where it is {@code headless}: for a view from its own eyes. */
    public List<Courier.Placed> held(final Stood stood, final boolean headless) {
        final List<Courier.Placed> parts = new ArrayList<>(List.of(
                box(stood, Tone.GOLD, new Vec3(20, 14, 78), new Vec3(0, 50, 0)),
                box(stood, Tone.TITANIUM, new Vec3(16, 5, 62), new Vec3(0, 59.5, 0)),
                box(stood, Tone.GUNMETAL, new Vec3(24, 11, 13), new Vec3(0, 48, SPAN / 2)),
                box(stood, Tone.GUNMETAL, new Vec3(24, 11, 13), new Vec3(0, 48, -SPAN / 2))));
        if (!headless) {
            parts.add(box(stood, Tone.GOLD, new Vec3(16, 13, 14), new Vec3(0, 55, SPAN / 2 + 11)));
            parts.add(box(stood, Tone.VISOR, new Vec3(12, 3, 1.5), new Vec3(0, 57, SPAN / 2 + 18.5)));
        }
        for (int foot = 0; foot < FEET; foot++) {
            leg(parts, stood, foot);
            arm(parts, stood, foot);
        }
        return parts;
    }

    /** Where its eyes are. */
    public Vec3 eyes(final Stood stood) {
        return stood.at(0, 57, SPAN / 2 + 19, size);
    }

    /** A leg: two bones from hip to foot, its knee behind the line between, as far as their length leaves it. */
    private void leg(final List<Courier.Placed> parts, final Stood stood, final int foot) {
        final Vec3 hip = stood.at(foot % 2 == 0 ? -ASIDE : ASIDE, HIPS, foot < 2 ? SPAN / 2 : -SPAN / 2, size);
        final Vec3 sole = stood.feet().get(foot).plus(new Vec3(0, SOLE * size, 0));
        final Vec3 down = sole.minus(hip);
        final double far = Math.max(1, Math.min(down.length(), 2 * BONE * size * 0.999));
        final Vec3 way = down.length() == 0 ? new Vec3(0, -1, 0) : down.unit();
        final Vec3 back = stood.forward().times(-1);
        final Vec3 aside = back.minus(way.times(back.dot(way))).unit();
        final double bent = Math.sqrt(BONE * BONE * size * size - far * far / 4);
        final Vec3 knee = hip.plus(way.times(far / 2)).plus(aside.times(bent));
        final Vec3 ankle = hip.plus(way.times(far));
        parts.add(bone(Tone.TITANIUM, hip, knee, 7, stood.right()));
        parts.add(bone(Tone.TITANIUM, knee, ankle, 5, stood.right()));
        parts.add(new Courier.Placed(Tone.BRONZE, new Mat4(knee).times(new Sized(6 * size).matrix())));
        parts.add(new Courier.Placed(Tone.JOINT, new Mat4(ankle).times(new Sized(7 * size, 2 * SOLE * size, 8 * size)
                .matrix())));
    }

    /**
     * An arm, hinged beside a hip: folded it lies along the flank toward the middle, spread it stands straight out;
     * and the two blades at its end, folded back along it, or turning, one opposite the other.
     */
    private void arm(final List<Courier.Placed> parts, final Stood stood, final int arm) {
        final double side = arm % 2 == 0 ? -1 : 1;
        final double end = arm < 2 ? 1 : -1;
        final double out = Math.toRadians(90 * stood.arms());
        final double aside = side * Math.sin(out);
        final double along = -end * Math.cos(out);
        final double x = side * (HINGE + 2 * (1 - stood.arms()));
        final double z = end * SPAN / 2;
        parts.add(bone(Tone.TITANIUM, stood.at(x, SHOULDER, z, size), stood.at(x + aside * ARM, SHOULDER,
                z + along * ARM, size), 4, stood.up()));
        final double tipped = SHOULDER + (MOTOR - SHOULDER) * stood.arms();
        final double middleX = x + aside * ARM;
        final double middleZ = z + along * ARM;
        parts.add(bone(Tone.BRONZE, stood.at(middleX, SHOULDER - 3, middleZ, size), stood.at(middleX, tipped + 2,
                middleZ, size), 6, stood.right()));
        // folded, both blades lie back along the arm; spread, they stand opposite each other and turn
        final double back = Math.atan2(-aside, -along);
        for (final int blade : new int[] {0, 1}) {
            final double turned = back + stood.arms() * (blade * Math.PI + side * end * Math.toRadians(stood.spun()));
            parts.add(bone(Tone.GUNMETAL, stood.at(middleX, tipped + 2, middleZ, size), stood.at(middleX
                    + Math.sin(turned) * BLADE, tipped + 2, middleZ + Math.cos(turned) * BLADE, size), 2.5,
                    stood.up()));
        }
    }

    private Courier.Placed bone(final Tone tone, final Vec3 from, final Vec3 to, final double thick,
                                final Vec3 right) {
        final Vec3 along = to.minus(from);
        final Vec3 up = along.unit();
        final Vec3 ahead = right.cross(up).unit();
        return new Courier.Placed(tone, frame(from.plus(along.times(0.5)), up.cross(ahead).unit(), up, ahead)
                .times(new Sized(thick * size, along.length(), thick * size).matrix()));
    }

    private Courier.Placed box(final Stood stood, final Tone tone, final Vec3 big, final Vec3 at) {
        return new Courier.Placed(tone, frame(stood.at(at.x(), at.y(), at.z(), size), stood.right(), stood.up(),
                stood.forward()).times(new Sized(big.x() * size, big.y() * size, big.z() * size).matrix()));
    }

    /** What takes a thing's own three ways to these in the world, its middle at {@code at}. */
    private Mat4 frame(final Vec3 at, final Vec3 right, final Vec3 up, final Vec3 ahead) {
        return new Mat4(new double[] {right.x(), up.x(), ahead.x(), at.x(), right.y(), up.y(), ahead.y(), at.y(),
                right.z(), up.z(), ahead.z(), at.z(), 0, 0, 0, 1});
    }
}
