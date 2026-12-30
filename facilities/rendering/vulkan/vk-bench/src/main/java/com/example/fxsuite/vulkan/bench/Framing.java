package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.bench.film.Ahead;
import com.example.fxsuite.vulkan.bench.film.Edit;
import com.example.fxsuite.vulkan.bench.film.Lie;
import com.example.fxsuite.vulkan.bench.film.Sampling;
import com.example.fxsuite.vulkan.bench.film.Shots;
import com.example.fxsuite.vulkan.bench.film.Sight;
import com.example.fxsuite.vulkan.bench.film.Trace;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Hung;
import com.example.fxsuite.vulkan.device.Window;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import javax.imageio.ImageIO;

/**
 * A film being cut as its window shows it: its picture, of the film's own shape and as large as there is room for,
 * seen as its cuts say, drawn as the game is while it moves; and, once it has stood still for a moment, as the film's
 * camera takes it, its lens open.
 */
final class Framing implements AutoCloseable {

    /** How long nothing changes before the picture is made as the film's, in thousand-millionths of a second. */
    private static final long STANDING = 600_000_000;
    /** How many times over such a picture is made. */
    private static final int TIMES = 24;
    private static final long REST = 15;
    /** How far over a camera what is under it is looked for, in centimetres. */
    private static final double ABOVE = 100;
    private final Vec3 round = new Vec3(0.02, 0.02, 0.025);

    private final Opened open;
    private final Cutting cutting;
    private final Passing run;
    private final Picturing pictures;
    private Optional<Canvas> canvas = Optional.empty();
    private Optional<Seen> seen = Optional.empty();
    private Optional<Stood> stood = Optional.empty();
    private long since;
    private boolean fine;

    /** How the cuts of an edit are seen. */
    private record Seen(Edit edit, Shots shots, Ahead ahead) {
    }

    /** All that makes a picture what it is, where nothing goes on. */
    private record Stood(Edit edit, double at, boolean guides, int width, int height, Object light) {
    }

    /** What {@code run} is shown as, cut as {@code cutting} says, in what is {@code open}, by {@code pictures}. */
    Framing(final Opened open, final Cutting cutting, final Passing run, final Picturing pictures) {
        this.open = open;
        this.cutting = cutting;
        this.run = run;
        this.pictures = pictures;
    }

    /** The run as it is hurried on, seen from where it is to be seen {@code to} seconds on, where that is known. */
    void hurried(final double to) {
        final Camera camera = cutting.known().map(known -> camera(known, to, known.trace().moment(to))).orElseGet(
                () -> run.roaming().camera(run.blend()));
        drawn(camera, 0);
        stood = Optional.empty();
    }

    /** The run as it is now, {@code seconds} after the picture before. */
    void now(final double seconds) {
        drawn(camera(), seconds);
        stood = Optional.empty();
    }

    /** The same picture still, or what has been asked otherwise of it since. */
    void still() {
        final Window window = open.window();
        final Stood as = new Stood(cutting.edit(), run.at(), cutting.guides(), window.width(), window.height(),
                new AskedInWords(open.asked()).options());
        if (!stood.equals(Optional.of(as))) {
            stood = Optional.of(as);
            since = System.nanoTime();
            fine = false;
        }
        if (fine) {
            // hung again and again, for a window uncovered or drawn larger to have it
            window.hung(round, List.of(hung()));
            rested();
        } else if (System.nanoTime() - since < STANDING) {
            drawn(camera(), 0);
        } else {
            final Canvas on = canvas();
            taken(on, TIMES);
            window.hung(round, List.of(hung()));
            fine = true;
        }
    }

    /** The picture kept in {@code file}, as large as the film's and made {@code times} times over. */
    void kept(final Path file, final int times) {
        final Edit edit = cutting.edit();
        try (Canvas on = open.card().canvas(edit.width(), edit.height())) {
            taken(on, times);
            Files.createDirectories(file.toAbsolutePath().getParent());
            ImageIO.write(new Picture(on.width(), on.pixels()).image(), "png", file.toFile());
        } catch (final IOException unkept) {
            throw new UncheckedIOException("the picture could not be kept in " + file, unkept);
        }
        stood = Optional.empty();
    }

    private void taken(final Canvas on, final int times) {
        final Camera camera = camera();
        final Vec3 middle = run.moment().middle();
        final Filming filming = new Filming(cutting.edit().rate(), on.width(), on.height(), seen().shots(), new Sight(),
                true, 1, new Sampling(times, 0, 0));
        new Settling(open.staged().place()).settled(camera);
        final Pictured now = new Asking(run.roaming(), run.blend());
        // drawn once before, for how bright it is to be read
        pictures.frame(on, run.roaming(), now, camera, 0, new Unheld(), false);
        for (int time = 0; time < times; time++) {
            pictures.taken(on, run.roaming(), now, filming.taking(camera, middle, run.at(), time), 0);
        }
    }

    private void drawn(final Camera camera, final double seconds) {
        pictures.frame(canvas(), run.roaming(), new Asking(run.roaming(), run.blend()), camera, seconds, new Unheld(),
                false);
        open.window().hung(round, List.of(hung()));
    }

    /** Where it is seen from now. */
    private Camera camera() {
        return cutting.known().map(known -> camera(known, run.at(), run.moment())).orElseGet(() -> run.roaming().camera(
                run.blend()));
    }

    private Camera camera(final Cutting.Known known, final double at, final Trace.Moment there) {
        final Seen as = seen();
        run.roaming().outside(!as.shots().played(at));
        return as.shots().seen(at, there, as.ahead().around(at), this::under);
    }

    private Seen seen() {
        final Edit edit = cutting.edit();
        final Cutting.Known known = cutting.known().orElseThrow();
        if (seen.isEmpty() || !seen.get().edit().equals(edit)) {
            final Shots shots = edit.cuts().shots(known.large(), edit.shape(), run.roaming()::under).endingAt(run
                    .seconds());
            seen = Optional.of(new Seen(edit, shots, new Ahead(shots, known.trace(), new Lie(this::under,
                    at -> run.roaming().tops(at.plus(new Vec3(0, ABOVE, 0)))))));
        }
        return seen.get();
    }

    private double under(final Vec3 at) {
        return run.roaming().under(at.plus(new Vec3(0, ABOVE, 0)));
    }

    /** What it is drawn on: as large as there is room for in the window. */
    private Canvas canvas() {
        final Window window = open.window();
        final double shape = cutting.edit().shape();
        final int width = Math.max(1, (int) Math.min(window.width(), window.height() * shape));
        final int height = Math.max(1, (int) Math.min(window.height(), window.width() / shape));
        if (canvas.isEmpty() || canvas.get().width() != width || canvas.get().height() != height) {
            close();
            canvas = Optional.of(open.card().canvas(width, height));
        }
        return canvas.get();
    }

    private Hung hung() {
        final Canvas on = canvas.orElseThrow();
        return new Hung(on, (open.window().width() - on.width()) / 2, (open.window().height() - on.height()) / 2);
    }

    private void rested() {
        try {
            Thread.sleep(REST);
        } catch (final InterruptedException woken) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() {
        canvas.ifPresent(Canvas::close);
        canvas = Optional.empty();
    }
}
