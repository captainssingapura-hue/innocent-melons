package com.example.fxsuite.vulkan.bench.play;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.StringTokenizer;
import java.util.TreeSet;

/**
 * A walk being kept as its steps, written to a file as it goes, in plain text a line at a time:
 * <pre>
 * walk-inputs 1                          the format
 * place Trees in winter                  the place, by the walk's title
 * 1 held=W,SHIFT pressed= turn=0.0 tilt=0.0 circling=0 scrolled=0.0
 *                                        from step 1, until the next line: what is held, what went down, the turn
 *                                        and the tilt in degrees, the swing, the wheel; and, where they happened,
 *                                        the words flies and behind; and, moved, a controller's sticks, across and
 *                                        up, the left and the right, and its triggers
 * check 120 0.0 -0.0 412.5               where the avatar stood after step 120, in centimetres
 * set 1 0 2.0                            before step 1 the place's first dial stood at 2
 * ask 340 3 1                            and before step 340 its fourth was asked for the second of its steps
 * end 4210                               the last step
 * </pre>
 * A step's line is written only when it differs from the step before, or something is done in it once, so a key
 * held for a minute is one line. Numbers are written so that they are read back to the bit. Where the avatar stood
 * is written every second of the run, for a replay to be checked against.
 *
 * <p>A stretch of it can be kept in a file of its own while it goes on ({@link #saved}): that says after its place
 * what it is {@code about}, and {@code take 1200 4800}, after which step it begins and its last. It is told by the
 * run's thread, and asked for a stretch by any.
 */
public final class Keeping implements AutoCloseable {

    /** The first line of every kept walk, and the format's number. */
    static final String FORMAT = "walk-inputs 1";
    /** What begins the lines that say what a kept walk is of, before its first step. */
    static final String PLACE = "place ";
    static final String ABOUT = "about ";
    static final String TAKE = "take ";
    /** How many steps apart where the avatar stood is written: a second of the run. */
    static final long CHECKED = 120;

    private final Path file;
    private final String place;
    private final BufferedWriter out;
    private Step last = new Step();
    private long steps;

    /** A walk about the place called {@code place}, kept in {@code file}, which is begun afresh. */
    public Keeping(final Path file, final String place) {
        this.file = file;
        this.place = place.replace('\n', ' ');
        try {
            final Path folder = file.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
            this.out = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
            out.write(FORMAT + "\n");
            out.write(PLACE + this.place + "\n");
        } catch (final IOException failed) {
            throw new UncheckedIOException("a walk cannot be kept in " + file, failed);
        }
    }

    /** The step numbered {@code step} kept, as it was told; and, every second, where the avatar then stood. */
    public synchronized void kept(final long step, final Step told, final Where stood) {
        try {
            if (step == 1 || told.saidAfter(last)) {
                out.write(step + " " + line(told) + "\n");
            }
            if (step % CHECKED == 0) {
                out.write("check " + step + " " + stood.x() + " " + stood.y() + " " + stood.z() + "\n");
            }
        } catch (final IOException failed) {
            throw new UncheckedIOException("a walk could not be kept", failed);
        }
        last = told;
        steps = step;
    }

    /** Before the step numbered {@code step} a dial of the place's was {@code turned}. */
    public synchronized void turned(final long step, final Turned turned) {
        try {
            out.write((turned.asked() ? "ask " : "set ") + step + " " + turned.dial() + " " + turned.value() + "\n");
        } catch (final IOException failed) {
            throw new UncheckedIOException("a walk could not be kept", failed);
        }
    }

    /** How many steps have been kept. */
    public synchronized long steps() {
        return steps;
    }

    /**
     * The stretch from after the step {@code from} up to the step {@code to}, both kept by now, in the file {@code
     * into}, with all that is before it; {@code about} is what the walk is of. The walk goes on meanwhile.
     */
    public Take saved(final Path into, final String about, final long from, final long to) {
        final Take take = new Take(into, about.replace('\n', ' '), from, to);
        try {
            synchronized (this) {
                if (to > steps) {
                    throw new IllegalArgumentException("only " + steps + " steps have been kept, not " + to);
                }
                out.flush();
            }
            Files.createDirectories(into.toAbsolutePath().getParent());
            final Path part = into.resolveSibling(into.getFileName() + ".part");
            try (BufferedReader lines = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                    BufferedWriter copy = Files.newBufferedWriter(part, StandardCharsets.UTF_8)) {
                copy.write(FORMAT + "\n" + PLACE + place + "\n" + ABOUT + take.about() + "\n" + TAKE + from + " " + to
                        + "\n");
                lines.readLine();
                lines.readLine();
                copied(lines, copy, to);
                copy.write("end " + to + "\n");
            }
            Files.move(part, into, StandardCopyOption.REPLACE_EXISTING);
        } catch (final IOException failed) {
            throw new UncheckedIOException("a stretch of a walk could not be kept in " + into, failed);
        }
        return take;
    }

    /**
     * Every line up to those of the step {@code to}. What is written while it is read may end in the middle of a
     * line, whose number then may be any: it is past {@code to}, or less than the line's before it.
     */
    private void copied(final BufferedReader lines, final BufferedWriter copy, final long to) throws IOException {
        long before = 0;
        for (String line = lines.readLine(); line != null; line = lines.readLine()) {
            final StringTokenizer words = new StringTokenizer(line);
            final String first = words.hasMoreTokens() ? words.nextToken() : "end";
            if (first.equals("end")) {
                return;
            }
            final String number = Character.isDigit(first.charAt(0)) ? first : words.hasMoreTokens() ? words
                    .nextToken() : "0";
            final long step = Long.parseLong(number);
            if (step > to || step < before) {
                return;
            }
            before = step;
            copy.write(line + "\n");
        }
    }

    /** {@code told}, as a line says it. */
    private String line(final Step told) {
        return "held=" + String.join(",", new TreeSet<>(told.held())) + " pressed=" + String.join(",", told.pressed())
                + " turn=" + told.turn() + " tilt=" + told.tilt() + " circling=" + told.circling()
                + " scrolled=" + told.scrolled() + (told.flies() ? " flies" : "") + (told.behind() ? " behind" : "")
                + (told.sticks().equals(new Sticks()) ? "" : " sticks=" + line(told.sticks()));
    }

    private String line(final Sticks moved) {
        return moved.leftAcross() + "," + moved.leftUp() + "," + moved.rightAcross() + "," + moved.rightUp() + ","
                + moved.leftTrigger() + "," + moved.rightTrigger();
    }

    /** The keeping ended: the last step said, and the file closed. */
    @Override
    public synchronized void close() {
        try (out) {
            out.write("end " + steps + "\n");
        } catch (final IOException failed) {
            throw new UncheckedIOException("a kept walk could not be ended", failed);
        }
    }

}
