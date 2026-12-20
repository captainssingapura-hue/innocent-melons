package melons.innocent.grounds.works.under;

import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A box tunnel as it is written down, a line to each thing said of it: what it is called, as a {@code box}; each part
 * of something that it {@code supports}; how {@code high} its roof is; how thick its {@code concrete} is, walls, roof,
 * floor and the wall across its roof; how deep its {@code cover} of earth is, and what that is covered with; its
 * {@code windows}, if it has any: in which wall, from where, how many, how wide, how far apart, and from how high to
 * how high; and {@code beside} either wall, how high the land is dug away from, and then each {@code slope} of that, so
 * far along, so steep and so far out; and whether it is dug away {@code behind} its first end, and its last. In metres.
 */
public record BoxTunnelText() {

    public BoxTunnel read(final String text) {
        final List<String> lines = text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList();
        final List<Part> supports = new ArrayList<>();
        Optional<BoxTunnel.Windows> windows = Optional.empty();
        for (final String line : lines) {
            if (line.startsWith("supports ")) {
                final String[] part = line.split("\\s+", 4);
                supports.add(new Part(part[3], Double.parseDouble(part[1]), Double.parseDouble(part[2])));
            } else if (line.startsWith("windows ")) {
                final double[] told = told(line, 2, 6);
                windows = Optional.of(new BoxTunnel.Windows(right(line), told[0], (int) told[1], told[2], told[3],
                        told[4], told[5]));
            }
        }
        final double[] concrete = told(one(lines, "concrete "), 1, 4);
        final String[] cover = one(lines, "cover ").split("\\s+");
        return new BoxTunnel(one(lines, "box ").substring(4), supports, told(one(lines, "high "), 1, 1)[0],
                new BoxTunnel.Concrete(concrete[0], concrete[1], concrete[2], concrete[3]), new BoxTunnel.Cover(Double
                        .parseDouble(cover[1]), Ground.valueOf(cover[2].toUpperCase(Locale.ROOT))), windows,
                beside(lines, false), beside(lines, true), new BoxTunnel.Behind(lines.contains("behind first"), lines
                        .contains("behind last")));
    }

    private boolean right(final String line) {
        return line.split("\\s+")[1].equals("right");
    }

    private String one(final List<String> lines, final String begins) {
        return lines.stream().filter(line -> line.startsWith(begins)).findFirst().orElseThrow(
                () -> new IllegalArgumentException("not said of a box tunnel: its " + begins));
    }

    private BoxTunnel.Beside beside(final List<String> lines, final boolean right) {
        final String said = one(lines, "beside " + (right ? "right" : "left"));
        final List<BoxTunnel.Slope> slopes = new ArrayList<>();
        for (int k = lines.indexOf(said) + 1; k < lines.size() && lines.get(k).startsWith("slope "); k++) {
            final double[] told = told(lines.get(k), 1, 3);
            slopes.add(new BoxTunnel.Slope(told[0], told[1], told[2]));
        }
        return new BoxTunnel.Beside(told(said, 2, 1)[0], slopes);
    }

    /** The numbers on a line after so many words. */
    private double[] told(final String line, final int after, final int many) {
        final double[] told = Arrays.stream(line.trim().split("\\s+")).skip(after).mapToDouble(Double::parseDouble)
                .toArray();
        if (told.length != many) {
            throw new IllegalArgumentException(many + " numbers, and not: " + line);
        }
        return told;
    }

    /** {@code box} as it is written, {@code said} of it first. */
    public String text(final BoxTunnel box, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\nbox " + box.name() + "\n");
        box.supports().forEach(part -> text.append(told("supports %.3f %.3f ", part.from(), part.to())).append(part
                .of()).append('\n'));
        text.append(told("high %.2f\nconcrete %.2f %.2f %.2f %.2f\ncover %.2f ", box.high(), box.concrete().walls(),
                box.concrete().roof(), box.concrete().floor(), box.concrete().brow(), box.cover().deep())).append(box
                        .cover().with().name().toLowerCase(Locale.ROOT)).append('\n');
        box.windows().ifPresent(one -> text.append("windows ").append(one.right() ? "right" : "left").append(told(
                " %.2f  %.0f  %.2f %.2f  %.2f %.2f\n", one.from(), (double) one.many(), one.wide(), one.apart(), one
                        .sill(), one.head())));
        for (final boolean right : new boolean[] {false, true}) {
            text.append("beside ").append(right ? "right" : "left").append(told(" %.2f\n", box.beside(right).high()));
            box.beside(right).slopes().forEach(one -> text.append(told("slope %.1f  %.3f %.1f\n", one.along(), one
                    .steep(), one.out())));
        }
        text.append(box.behind().first() ? "behind first\n" : "").append(box.behind().last() ? "behind last\n" : "");
        return text.toString();
    }

    private String told(final String form, final Double... numbers) {
        return String.format(Locale.ROOT, form, (Object[]) numbers);
    }
}
