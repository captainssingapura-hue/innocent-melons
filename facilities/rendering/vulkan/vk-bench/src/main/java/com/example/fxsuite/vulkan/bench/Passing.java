package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.sim.Clock;
import com.example.fxsuite.vulkan.bench.film.Trace;
import com.example.fxsuite.vulkan.bench.play.Take;

/** A run gone through from its first step, and how far it is from where a take of it begins. */
final class Passing {

    /** As near as a run stands to a moment: half a step. */
    static final double NEAR = Clock.STEP / 2;

    private final Roaming roaming;
    private final double seconds;
    private final double before;
    private double at;
    private double blend = 1;

    /** {@code roaming} at its first step, {@code take} to be shown of it. */
    Passing(final Roaming roaming, final Take take) {
        this.roaming = roaming;
        this.seconds = take.steps() * Clock.STEP;
        this.before = take.from() * Clock.STEP;
        this.at = -before;
    }

    Roaming roaming() {
        return roaming;
    }

    /** How many seconds on from where the take begins it is: less than nothing, before that. */
    double at() {
        return at;
    }

    /** How long before where the take begins its run does, in seconds. */
    double before() {
        return before;
    }

    double blend() {
        return blend;
    }

    /** How long the take is, in seconds. */
    double seconds() {
        return seconds;
    }

    /** Taken on a step at a time towards {@code to}, for {@code nanos} thousand-millionths of a second at most. */
    void towards(final double to, final long nanos) {
        final long until = System.nanoTime() + nanos;
        while (at + NEAR < to && System.nanoTime() < until) {
            if (roaming.over()) {
                // nothing is left of it: its last step is all there is to see
                at = to;
                return;
            }
            blend = roaming.stepped(Clock.STEP);
            at += Clock.STEP;
        }
    }

    /** Gone on by {@code more} seconds, a tenth at most: a run takes no more at once. */
    void on(final double more) {
        if (!roaming.over()) {
            blend = roaming.stepped(more);
        }
        at += more;
    }

    /** What the film is of, as it now is. */
    Trace.Moment moment() {
        return new Trace.Moment(roaming.middle(blend), roaming.yaw(blend), roaming.camera(blend));
    }
}
