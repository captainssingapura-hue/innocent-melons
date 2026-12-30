package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.film.Edit;
import com.example.fxsuite.vulkan.bench.film.Relief;
import com.example.fxsuite.vulkan.bench.film.Trace;

import java.nio.file.Path;
import java.util.Optional;

/**
 * A film being cut: what whoever cuts it asks, on any thread, and what the walk that shows it says of it between its
 * pictures. What is asked is there until it is heeded; what is said is as it last was.
 */
public final class Cutting {

    private final double seconds;
    private Edit edit;
    private double wanted;
    private boolean asked = true;
    private boolean playing;
    private boolean guides = true;
    private Optional<Path> still = Optional.empty();
    private Optional<Known> known = Optional.empty();
    private double at;
    private String said = "";

    /**
     * What there is to know of the run once it has been gone through.
     *
     * @param trace  where what the film is of goes
     * @param large  how many metres of a picture's width it takes
     * @param relief how high the land there is
     * @param tops   how high what stands on it reaches, its trees with it
     */
    public record Known(Trace trace, double large, Relief relief, Relief tops) {
    }

    /** A film {@code seconds} long, cut as {@code edit} says to begin with. */
    public Cutting(final double seconds, final Edit edit) {
        this.seconds = seconds;
        this.edit = edit;
    }

    /** How long it is. */
    public double seconds() {
        return seconds;
    }

    /** Cut as {@code other} says from now on. */
    public synchronized void edit(final Edit other) {
        edit = other;
    }

    public synchronized Edit edit() {
        return edit;
    }

    /** The picture {@code when} seconds on asked for, or the nearest there is; the film no longer played. */
    public synchronized void go(final double when) {
        playing = false;
        wanted(when);
    }

    /** Played from where it is, from the beginning where that is its end; or stopped. */
    public synchronized void turned() {
        playing = !playing;
        if (playing && seconds - at < PLAYED_OUT) {
            wanted(0);
        }
    }

    private static final double PLAYED_OUT = 0.05;

    private void wanted(final double when) {
        wanted = Math.clamp(when, 0, seconds);
        asked = true;
    }

    /** Whether it is played. */
    public synchronized boolean playing() {
        return playing;
    }

    /** Whether the picture has lines to frame it by. */
    public synchronized void guides(final boolean shown) {
        guides = shown;
    }

    public synchronized boolean guides() {
        return guides;
    }

    /** The picture where it is asked for as the film will have it, kept in {@code file}. */
    public synchronized void still(final Path file) {
        still = Optional.of(file);
    }

    /** What is known of the run; nothing, until it has been gone through. */
    public synchronized Optional<Known> known() {
        return known;
    }

    /** How many seconds on the picture shown is. */
    public synchronized double at() {
        return at;
    }

    /** What is being done, in a line; nothing in it, where that is nothing. */
    public synchronized String said() {
        return said;
    }

    /** Which picture was asked for since this was last asked, how many seconds on. */
    synchronized Optional<Double> asked() {
        final Optional<Double> now = asked ? Optional.of(wanted) : Optional.empty();
        asked = false;
        return now;
    }

    /** What picture was asked to be kept since this was last asked, and in which file. */
    synchronized Optional<Path> still() {
        final Optional<Path> now = still;
        still = Optional.empty();
        return now;
    }

    synchronized void known(final Known now) {
        known = Optional.of(now);
    }

    /** The picture shown is {@code when} seconds on. */
    synchronized void shown(final double when) {
        at = when;
    }

    /** It came to its end as it was played. */
    synchronized void ended() {
        playing = false;
    }

    synchronized void said(final String what) {
        said = what;
    }
}
