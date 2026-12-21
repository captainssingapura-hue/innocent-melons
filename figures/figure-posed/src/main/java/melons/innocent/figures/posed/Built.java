package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import melons.innocent.core.posture.Biped;

import java.util.List;

/**
 * What is measured of a Life figure once, from how its body is made and what it stands in: how long the bones of
 * its legs and arms are, how far apart its hips are, how high its ankle stands over the ground when its sole is
 * laid on it, and how far its foot is tipped toes down for that, in its boots. All of it read off the rig standing
 * at rest, its pelvis at the frame's middle, so nothing of the rig's figures is copied. Made once, never changed.
 */
public final class Built {

    /** Where the palm is in the hand's own frame: the middle of the hand, as the body shop has its weight. */
    private static final double PALM = -7;
    /** Where the eyes are in the head's own frame: before it and a little up from where it turns. */
    private static final double EYES_UP = 7;
    private static final double EYES_AHEAD = 8;
    /**
     * The room the walks' bot takes, and how far it goes for a turn of its gait strolling and running at its hips'
     * height: what the strides of a figure of other legs are scaled from.
     */
    private static final double WIDE = 64;
    private static final double STROLL = 150;
    private static final double RUN = 260;
    private static final double HIPS = 95;

    private final Proportions proportions;
    private final Footwear footwear;
    private final double thigh;
    private final double shin;
    private final double upper;
    private final V3 palm;
    private final double ankle;
    private final double pitch;
    private final double stance;
    private final double eyes;
    private final double foot;

    /** A body made as {@code proportions} says, standing in {@code footwear}: measured. */
    public Built(final Proportions proportions, final Footwear footwear) {
        this.proportions = proportions;
        this.footwear = footwear;
        final Rig rest = new Rig(proportions, Pose.REST, false);
        this.thigh = length(rest, Part.RIGHT_THIGH, Part.RIGHT_SHIN);
        this.shin = length(rest, Part.RIGHT_SHIN, Part.RIGHT_FOOT);
        this.upper = length(rest, Part.RIGHT_UPPER_ARM, Part.RIGHT_FOREARM);
        final Rig.Frame forearm = rest.frame(Part.RIGHT_FOREARM);
        this.palm = forearm.turn().back().apply(rest.place(Part.RIGHT_HAND, new V3(0, PALM, 0)).minus(forearm.at()));
        final double[] laid = laid(rest);
        this.ankle = laid[0];
        this.pitch = laid[1];
        this.stance = length(rest, Part.LEFT_THIGH, Part.RIGHT_THIGH);
        this.eyes = rest.place(Part.HEAD, new V3(0, EYES_UP, EYES_AHEAD)).y() - rest.frame(Part.RIGHT_FOOT).at().y()
                + ankle;
        final List<V3> touches = rest.contacts();
        this.foot = touches.get(3).z() - touches.get(0).z();
    }

    /** How far apart the joints of {@code from} and {@code to} are, at rest. */
    private double length(final Rig rest, final Part from, final Part to) {
        return rest.frame(to).at().minus(rest.frame(from).at()).length();
    }

    /**
     * How high the ankle stands over the ground, and how far the foot is tipped toes down, its sole laid on level
     * ground in what it stands in: heel and ball both on the ground, each as far under its skin as the footwear
     * has it there.
     */
    private double[] laid(final Rig rest) {
        final Rig.Frame at = rest.frame(Part.RIGHT_FOOT);
        final List<V3> touches = rest.contacts();
        final V3 heel = at.turn().back().apply(touches.get(0).minus(at.at()));
        final V3 ball = at.turn().back().apply(touches.get(1).plus(touches.get(2)).times(0.5).minus(at.at()));
        // tipped toes down by a turn about the ankle's own across: the heel's low as the ball's, each its depth
        final double a = heel.y() - ball.y();
        final double b = ball.z() - heel.z();
        final double tipped = Math.atan2(b, a) - Math.acos(Math.max(-1, Math.min(1,
                (footwear.heel() - footwear.tread()) / Math.hypot(a, b))));
        final double low = Math.cos(tipped) * ball.y() - Math.sin(tipped) * ball.z() - footwear.tread();
        return new double[] {-low, Math.toDegrees(tipped)};
    }

    /** How its body is made. */
    public Proportions proportions() {
        return proportions;
    }

    /** What it stands in. */
    public Footwear footwear() {
        return footwear;
    }

    /** How long its thigh is, hip to knee. */
    public double thigh() {
        return thigh;
    }

    /** How long its shin, knee to ankle. */
    public double shin() {
        return shin;
    }

    /** How long its upper arm, shoulder to elbow. */
    public double upper() {
        return upper;
    }

    /** Where its palm is from its elbow, in its forearm's own frame, as a right arm has it. */
    public V3 palm() {
        return palm;
    }

    /** How high its ankle stands over the ground, its sole laid on level ground. */
    public double ankle() {
        return ankle;
    }

    /** How far its foot is tipped toes down to lay its sole so, in degrees. */
    public double pitch() {
        return pitch;
    }

    /** How high its hips are standing straight: its ankle's height and its leg's length. */
    public double hips() {
        return ankle + thigh + shin;
    }

    /** How it is sized for the engine that walks it: its own height, legs and feet; strides as long as its legs. */
    public Biped sizes() {
        final double times = hips() / HIPS;
        return new Biped(proportions.stature() + footwear.heel(), WIDE, hips(), stance, foot, STROLL * times,
                RUN * times, eyes);
    }
}
