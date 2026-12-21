package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Rot;
import com.example.fxsuite.life.body.V3;

import java.util.Optional;

/**
 * A limb of two bones reaching a place, worked out in closed form: a thigh and a shin, or an upper arm and a
 * forearm. The two bones and the line from the root to the place make a triangle whose sides are known, so how
 * far the middle joint bends is known; and which way it bends is the way it is told to stick out, its pole. A
 * place further than the limb reaches is reached toward, the limb held as straight as it may be.
 *
 * <p>Its root turns as the rig turns a hip or a shoulder: sideways, then forward, then about the bone's own length,
 * each in its parent's frame; a left limb is its right's in a mirror. Where the second bone swings from the first
 * as the middle joint bends is the limb's own: a shin swings back from its thigh, a forearm forward from its upper
 * arm.
 *
 * @param first    how long the first bone is, root to middle joint, in centimetres
 * @param second   how long the second, middle joint to its end
 * @param straight how nearly straight the limb may be held, of its whole length
 * @param back     whether the second bone swings back from the first as the middle joint bends, as a shin does
 */
record Reach(double first, double second, double straight, boolean back) {

    /** Less than this is taken as no length at all. */
    private static final double NOTHING = 1e-9;

    /**
     * The limb whose root is at {@code root} reaching {@code place}, its middle joint sticking out toward
     * {@code pole}, its root's parent turned as {@code parent} is in the figure; a left limb where {@code left}.
     */
    Bent toward(final V3 root, final V3 place, final V3 pole, final Rot parent, final boolean left) {
        final V3 line = place.minus(root);
        final double far = line.length();
        final double reach = Math.max(Math.abs(first - second) + 1e-3,
                Math.min((first + second) * straight, far));
        final V3 way = far > NOTHING ? line.times(1 / far) : new V3(0, -1, 0);
        final V3 out = across(pole, way).orElse(across(new V3(0, 0, 1), way).orElse(new V3(1, 0, 0)));
        final double opened = Math.acos(clamp((first * first + reach * reach - second * second)
                / (2 * first * reach)));
        final V3 bone = way.times(Math.cos(opened)).plus(out.times(Math.sin(opened)));
        final V3 middle = bone.times(first);
        final V3 rest = way.times(reach).minus(middle).times(1 / second);
        final double bend = Math.toDegrees(Math.acos(clamp(bone.dot(rest))));
        // the way the second bone swings off the first is toward the line, away from where the middle sticks out
        final V3 swings = across(out.times(-1), bone).orElse(out.times(-1));
        final V3 ahead = back ? swings.times(-1) : swings;
        final double[] turned = turns(mirrored(parent.back().apply(bone), left),
                mirrored(parent.back().apply(ahead), left));
        return new Bent(turned[0], turned[1], turned[2], bend, Math.max(0, far - reach));
    }

    /**
     * The root's turns, sideways, forward and about its length, that take the bone's own way down, {@code (0,-1,0)},
     * to {@code bone} and its own way ahead, {@code (0,0,1)}, to {@code ahead}; both in the parent's frame as a
     * right limb has it. The rig turns it about its length first, then forward, then sideways.
     */
    double[] turns(final V3 bone, final V3 ahead) {
        // turned forward past level, the bone points up: its forward turn goes on past a right angle
        final double sign = bone.y() <= 0 ? 1 : -1;
        final double level = sign * Math.hypot(bone.x(), bone.y());
        final double forward = Math.toDegrees(Math.atan2(bone.z(), level));
        final double sideways = Math.abs(level) < NOTHING ? 0
                : Math.toDegrees(Math.atan2(sign * bone.x(), Math.abs(bone.y())));
        final Rot first = Rot.aboutZ(sideways).then(Rot.aboutX(-forward));
        final V3 x = first.apply(V3.X);
        final V3 z = first.apply(V3.Z);
        return new double[] {sideways, forward, Math.toDegrees(Math.atan2(ahead.dot(x), ahead.dot(z)))};
    }

    /** What of {@code way} lies square to {@code line}, one long; none, where nothing of it does. */
    private Optional<V3> across(final V3 way, final V3 line) {
        final V3 square = way.minus(line.times(way.dot(line)));
        return square.length() > 1e-6 ? Optional.of(square.times(1 / square.length()))
                : Optional.empty();
    }

    /** {@code way} as a left limb's own frame has it: its right's in a mirror, across the other way. */
    private V3 mirrored(final V3 way, final boolean left) {
        return left ? new V3(-way.x(), way.y(), way.z()) : way;
    }

    private double clamp(final double cosine) {
        return Math.max(-1, Math.min(1, cosine));
    }
}
