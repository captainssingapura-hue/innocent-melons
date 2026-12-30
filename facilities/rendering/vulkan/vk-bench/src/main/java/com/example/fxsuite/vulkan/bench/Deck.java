package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Recordings;
import com.example.fxsuite.vulkan.bench.play.Take;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;

/**
 * What a run is stopped by, recorded and played again: asked from the keys, a controller or a console, on any thread,
 * and heeded by the walk between its pictures. The run is kept from its first step, whoever asks, so that a stretch of
 * it already gone can be saved too; a take is played again in the place that is open, or made a film of there, the run
 * standing still meanwhile, and paused when that is over.
 */
public final class Deck {

    private static final double RATE = 120;
    private static final int MINUTE = 60;

    private final Recordings recordings;
    /** What a take is written by, beside the run, which goes on. */
    private final Executor beside;
    private Optional<Keeping> keeping = Optional.empty();
    private String about = "";
    private boolean paused;
    private boolean bare = "false".equals(System.getProperty("bench.readouts", "true"));
    /** After which step what is being recorded begins; nothing, while nothing is. */
    private Optional<Long> since = Optional.empty();
    private Optional<Again> wanted = Optional.empty();
    private boolean again;
    private boolean ending;
    private String doing = "";
    private String last = "";
    private long changed;

    /** Its takes where whoever plays keeps them. */
    Deck() {
        this(new Recordings(), task -> Thread.ofPlatform().name("a take kept").start(task));
    }

    /** Its takes kept in {@code recordings}, each written by {@code beside}. */
    Deck(final Recordings recordings, final Executor beside) {
        this.recordings = recordings;
        this.beside = beside;
    }

    /** What is to be done with a take: played again, or made a {@code film} of. */
    public record Again(Take take, Optional<Filmed> film) {
    }

    /** The run about to begin, kept by {@code keeping}, is of {@code about}. */
    synchronized void begun(final Keeping keeping, final String about) {
        this.keeping = Optional.of(keeping);
        this.about = about;
    }

    /** The run stopped where it is, or let go on. */
    public synchronized void paused(final boolean paused) {
        this.paused = paused;
    }

    /** Stopped where it goes, and let go on where it is stopped. */
    public synchronized void turned() {
        paused = !paused;
    }

    /** Whether it is stopped. */
    public synchronized boolean paused() {
        return paused;
    }

    /** Whether nothing is to be laid over the picture: no readouts and no names. */
    public synchronized void bare(final boolean bare) {
        this.bare = bare;
    }

    public synchronized boolean bare() {
        return bare;
    }

    /** Recorded from now on. */
    public synchronized void record() {
        if (since.isEmpty() && !again) {
            since = keeping.map(Keeping::steps);
        }
    }

    /** Whether it is being recorded. */
    public synchronized boolean recording() {
        return since.isPresent();
    }

    /** What has been recorded kept, and recorded no more. */
    public synchronized void recorded() {
        final Optional<Long> from = since;
        since = Optional.empty();
        from.ifPresent(this::saved);
    }

    /** All of the run up to now kept, whether it was being recorded or not. */
    public synchronized void whole() {
        saved(0);
    }

    private void saved(final long from) {
        final long to = keeping.map(Keeping::steps).orElse(0L);
        if (to <= from) {
            return;
        }
        final Keeping kept = keeping.orElseThrow();
        final String of = about;
        beside.execute(() -> {
            try {
                last("Kept: " + kept.saved(recordings.fresh(LocalDateTime.now()), of, from, to).name());
            } catch (final RuntimeException failed) {
                last("It could not be kept: " + failed.getMessage());
            }
        });
    }

    /** The takes there are of what this run is of, the last kept first. */
    public List<Take> takes() {
        return recordings.of(about());
    }

    private synchronized String about() {
        return about;
    }

    /** {@code take} kept no longer. */
    public void deleted(final Take take) {
        recordings.deleted(take);
        last("Deleted: " + take.name());
    }

    /** How many times the takes have changed. */
    public synchronized long changed() {
        return changed;
    }

    /** {@code what} to be done, once the picture being drawn is; nothing, while another take is being gone through. */
    public synchronized void wanted(final Again what) {
        if (!again && since.isEmpty()) {
            wanted = Optional.of(what);
        }
    }

    /** What is to be done, if anything: asked once, it is being done. */
    synchronized Optional<Again> taken() {
        final Optional<Again> now = wanted;
        wanted = Optional.empty();
        if (now.isPresent()) {
            again = true;
            ending = false;
            paused = false;
            last = "";
        }
        return now;
    }

    /** Whether a take is being gone through. */
    public synchronized boolean again() {
        return again;
    }

    /** The take being gone through left where it is. */
    public synchronized void end() {
        ending = again;
    }

    /** Whether it is to be left. */
    synchronized boolean ending() {
        return ending;
    }

    /** What is being done with a take, in words. */
    synchronized void doing(final String said) {
        doing = said;
    }

    /** The take gone through, as {@code said} says: the run is there again, paused. */
    synchronized void over(final String said) {
        again = false;
        ending = false;
        paused = true;
        doing = "";
        last = said;
    }

    private synchronized void last(final String said) {
        last = said;
        changed++;
    }

    /** What it is doing, or what it did last, in a line. */
    public synchronized String said() {
        return !doing.isEmpty() ? doing : since.isPresent() ? "Recording: " + length() : last;
    }

    /** What is laid over the picture of the window: that it is stopped, recorded or played again. Nothing, of most. */
    synchronized String notice() {
        final String now = doing.isEmpty() ? since.isPresent() ? "RECORDING  " + length() : "" : doing;
        return paused ? (now.isEmpty() ? "" : now + "   ") + "PAUSED: ESC OR MENU GOES ON" : now;
    }

    private String length() {
        return length(keeping.map(Keeping::steps).orElse(0L) - since.orElse(0L));
    }

    /** So many steps, as minutes and seconds. */
    public String length(final long steps) {
        final long seconds = Math.round(steps / RATE);
        return seconds / MINUTE + (seconds % MINUTE < 10 ? ":0" : ":") + seconds % MINUTE;
    }
}
