package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.avatar.hear.Hearing;
import com.example.fxsuite.avatar.sim.Obstacles;
import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Clicked;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Overlay;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.gauges.Gauges;
import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Motion;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/**
 * What moves the figures a walk draws: stepped in fixed steps, each as its source tells it, and read between its
 * last two steps to be drawn. The walk's loop and its film maker speak to this and to nothing behind it, so the same
 * windows, light, shadows, kept runs and films serve whatever moves: the engine's own avatar on its feet and its
 * jets ({@link Company}), or anything else that is stepped so. In the renderer's frame, height counted up,
 * centimetres and degrees.
 *
 * <p>In a window its steps are taken on a thread of their own, the simulation's, a tick at a time 120 times a
 * second, while the card's thread draws ({@link Ticker}). Everything else asked of it is asked on the card's thread
 * while it is held still, no step being taken meanwhile ({@link Hold}); unless it hands over what a picture reads as a
 * value ({@link #pictured}), it is held so from a picture's first reading of it until the last of that picture is
 * written down for the card. Its steps never touch the card or the window ({@link #readied}).
 */
public interface Roaming {

    /** What is in the way of everyone moving, from now on. */
    void inTheWay(Obstacles blocks);

    /** Taken on by the steps {@code seconds} earn; how far on the next step is, for drawing between the last two. */
    double stepped(double seconds);

    /** Whether it has nothing more to be told. */
    boolean over();

    /** Whether it ends of itself, as a script or a kept run does. */
    boolean ends();

    /** How long it is, in seconds of its own time; of someone playing, no end. */
    double seconds();

    /** Where the lead's eye is, {@code blend} of the way between its last two steps. */
    Vec3 head(double blend);

    /** Which way round the lead is turned, so far, in degrees. */
    double yaw(double blend);

    /** How far above its usual tilt the lead's view looks, in degrees: how far up the lead looks, and aims. */
    default double tilt(final double blend) {
        return 0;
    }

    /** The lead's own view steadied, or left to move as its head does: nothing, to one with no such view. */
    default void steadied(final boolean steady) {
    }

    /** The camera as the one moving it would have it: following the lead. */
    Camera camera(double blend);

    /** The spot on the ground under the lead, for the sun's picture to be drawn round. */
    Vec3 foot(double blend);

    /** Every figure's parts, as they are drawn. */
    List<Courier.Placed> figures(double blend);

    /**
     * Every figure's parts as whoever's view the picture is sees them: all of them, unless the view is from within
     * one of the figures, which then does not see its own head. Shadows are cast by the figures whole.
     */
    default List<Courier.Placed> seen(final double blend) {
        return figures(blend);
    }

    /**
     * Seen from somewhere of a film's own from now on, or again as whoever goes has it: from outside, whoever sees from
     * within is drawn whole, head, windows and all. The camera it says is as it ever was. Nothing, to one that is drawn
     * the same from anywhere.
     */
    default void outside(final boolean outside) {
    }

    /** The middle of all of what moves, for a picture of it to have it in its own. */
    default Vec3 middle(final double blend) {
        return head(blend).plus(foot(blend)).times(0.5);
    }

    /** How many metres of a picture's width what moves takes, seen whole: a figure's, who stands higher than wide. */
    default double large() {
        return 4;
    }

    /** How high whatever is under {@code eye} reaches, for a film's camera to be kept over it: not known, of most. */
    default double under(final Vec3 eye) {
        return Double.NEGATIVE_INFINITY;
    }

    /** How high what stands there reaches, its trees with it, for one to be flown over it: as much, unless known. */
    default double tops(final Vec3 eye) {
        return under(eye);
    }

    /** The lead was carried along by what it is on since its last step: nothing, to one that is never carried. */
    default void carried(final Carried by) {
    }

    /** How the lead is moving, as the core engine detects it from the run's steps: not known, of most. */
    default Optional<Motion> motion() {
        return Optional.empty();
    }

    /** What has happened since this was last asked, heard as the lead would hear it: nothing, of most. */
    default void heard(final Hearing hearing, final double blend) {
    }

    /** What it draws of its own, beyond the figures, put on {@code card} once it is open: nothing, of most. */
    default void carded(final Card card, final Laid laid) {
    }

    /** What it draws of its own, solid, by {@code pass} as {@code camera} sees it, casting its shadow too. */
    default void drawn(final Pass pass, final Camera camera, final double blend) {
    }

    /** What it draws over the picture, by {@code pass}: an instrument's display, say. Nothing, of most. */
    default void overlaid(final Pass pass, final Overlay.Over over, final double blend) {
    }

    /**
     * What a click at {@code click} on a picture {@code width} by {@code height} pixels means: the names of what it
     * presses, told to the next step as keys are, so a kept run plays it again. Nothing, of most.
     */
    default List<String> clicked(final Clicked click, final int width, final int height) {
        return List.of();
    }

    /**
     * What the mouse does over it while it stands still, asked for before each picture and at each click; nothing, as
     * it goes. What is worked so is told to its next step. Nothing is, of most.
     */
    default void stopped(final Optional<Pointing> by) {
    }

    /**
     * Whether something was asked for elsewhere, as in a console, that a step is to be told: standing still, the run is
     * let take that one step, so that it is seen. Nothing is, of most.
     */
    default boolean waits() {
        return false;
    }

    /** Whether the mouse is left free to click, not taken to turn with. */
    default boolean pointing() {
        return false;
    }

    /**
     * What a picture reads of it, {@code blend} of the way between its last two steps, as a value that its steps
     * after do not change: taken while it is held still, in a moment, and then read while it steps on, so that what is
     * slow to draw holds up none of its steps. Nothing, of most: a picture of such a run reads the run itself, and
     * holds it still until all that is read of it is read ({@link Asking}). Whatever it asks of the world (what is
     * below, what stands between) it asks here, while it is held, and not as it is read.
     */
    default Optional<Pictured> pictured(final double blend) {
        return Optional.empty();
    }

    /**
     * Whatever it puts on the card as it goes, put there now: called on the card's thread before each picture, never
     * while one is drawn and never by its steps, which may be taken on another thread. Nothing, of most.
     */
    default void readied() {
    }

    /** The walk's gauges, told before its first step, for whatever it does of its own to be gauged: of most, none. */
    default void gauged(final Gauges gauges) {
    }

    /** What it put on the card, taken off it. */
    default void uncarded() {
    }

    /**
     * Its own sound written into {@code track} as it is made, from its first step, at the run's own time: told only
     * where a film is made, before the run's first step, so the film has the run's sound. Whether it sounds at all:
     * of most, not, and nothing is written.
     */
    default boolean recording(final Path track) {
        return false;
    }

    /**
     * Its own sound not made from now on, or made again: of a run taken on faster than it went. Nothing, to one that
     * makes none as it steps.
     */
    default void hushed(final boolean hushed) {
    }

    /** The run over: whatever it holds open of its own, the speakers or its sound's file, let go. Nothing, of most. */
    default void ended() {
    }
}
