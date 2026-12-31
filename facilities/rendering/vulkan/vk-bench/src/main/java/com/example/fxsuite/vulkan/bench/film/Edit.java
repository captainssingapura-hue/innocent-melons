package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/**
 * A film as it is cut: how large its picture is, how many it has a second, and its pieces. Kept as lines of text.
 *
 * @param width  how many pixels wide it is
 * @param height and high
 * @param rate   how many pictures it has a second
 * @param cuts   its pieces
 */
public record Edit(int width, int height, double rate, Cuts cuts) implements Aim {

    private static final String FORMAT = "edit 1";
    private static final String SIZE = "size";
    private static final String RATE = "rate";
    private static final String CUT = "cut";
    private static final String FLYING = "flying";
    private static final String MARK = "mark";

    /** The one {@code lines} say. */
    public Edit(final List<String> lines) {
        this(new Read(lines));
    }

    private Edit(final Read read) {
        this(read.width, read.height, read.rate, new Cuts(read.cuts));
    }

    /** It written, a line for each piece. */
    public List<String> lines() {
        final List<String> lines = new ArrayList<>(List.of(FORMAT, SIZE + " " + width + " " + height, RATE + " "
                + rate));
        for (final Cut one : cuts.all()) {
            lines.add(CUT + " " + one.from() + " " + one.by().name() + " " + one.lens().millimetres() + " " + one.lens()
                    .stop() + " " + one.fills() + " " + one.stands().x() + " " + one.stands().y() + " " + one.stands()
                            .z());
            if (!one.flying().equals(new Flying())) {
                lines.add(FLYING + " " + one.flying().round() + " " + one.flying().up() + " " + one.flying().real());
                one.flying().marks().forEach(mark -> lines.add(MARK + " " + mark.at() + " " + mark.place().x() + " "
                        + mark.place().y() + " " + mark.place().z()));
            }
        }
        return lines;
    }

    /** How many times as wide as high its picture is. */
    public double shape() {
        return (double) width / height;
    }

    public Edit cuts(final Cuts other) {
        return new Edit(width, height, rate, other);
    }

    @Override
    public Cuts cuts(final double seconds) {
        return cuts;
    }

    @Override
    public String toString() {
        return "The cut film";
    }

    /** What has been read of one. */
    private static final class Read {

        private final List<Cut> cuts = new ArrayList<>();
        private int width;
        private int height;
        private double rate;

        private Read(final List<String> lines) {
            if (lines.isEmpty() || !lines.getFirst().equals(FORMAT)) {
                throw new IllegalArgumentException("a film's cuts begin " + FORMAT);
            }
            for (final String line : lines.subList(1, lines.size())) {
                final StringTokenizer words = new StringTokenizer(line);
                switch (words.hasMoreTokens() ? words.nextToken() : "") {
                    case SIZE -> {
                        width = Integer.parseInt(words.nextToken());
                        height = Integer.parseInt(words.nextToken());
                    }
                    case RATE -> rate = number(words);
                    case CUT -> cuts.add(new Cut(number(words), Carrier.valueOf(words.nextToken()), new Lens(number(
                            words), number(words)), number(words), new Vec3(number(words), number(words), number(
                                    words))));
                    case FLYING -> flown(new Flying(number(words), number(words), Boolean.parseBoolean(words
                            .nextToken()), List.of()));
                    case MARK -> flown(cuts.getLast().flying().with(new Waymark(number(words), new Vec3(number(words),
                            number(words), number(words)))));
                    case "" -> { }
                    default -> throw new IllegalArgumentException("a film's cuts have no such line: " + line);
                }
            }
        }

        /** The last piece read flown so. */
        private void flown(final Flying how) {
            cuts.set(cuts.size() - 1, cuts.getLast().flying(how));
        }

        private double number(final StringTokenizer words) {
            return Double.parseDouble(words.nextToken());
        }
    }
}
