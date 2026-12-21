package melons.innocent.grounds.works.under;

import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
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

    /** The land dug away beside one of its walls, as it is being read: its slopes are told after it. */
    private record Dug(boolean right, double high, List<BoxTunnel.Slope> slopes) {
    }

    public BoxTunnel read(final String text) {
        final Reading reading = new Reading("a box tunnel");
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        Optional<Double> high = Optional.empty();
        Optional<BoxTunnel.Concrete> concrete = Optional.empty();
        Optional<BoxTunnel.Cover> cover = Optional.empty();
        Optional<BoxTunnel.Windows> windows = Optional.empty();
        final List<Dug> beside = new ArrayList<>();
        final List<String> behind = new ArrayList<>();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "box" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports.add(line.part());
                case "high" -> high = reading.once(high, line, line.number());
                case "concrete" -> concrete = reading.once(concrete, line, new BoxTunnel.Concrete(line.number(),
                        line.number(), line.number(), line.number()));
                case "cover" -> cover = reading.once(cover, line, new BoxTunnel.Cover(line.number(), Ground
                        .valueOf(line.word().toUpperCase(Locale.ROOT))));
                case "windows" -> windows = reading.once(windows, line, new BoxTunnel.Windows(line.right(), line
                        .number(), (int) line.number(), line.number(), line.number(), line.number(), line.number()));
                case "beside" -> beside.add(new Dug(line.right(), line.number(), new ArrayList<>()));
                case "slope" -> last(reading, beside).slopes().add(new BoxTunnel.Slope(line.number(), line.number(),
                        line.number()));
                case "behind" -> behind.add(line.word());
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        return new BoxTunnel(reading.had(name, "its name"), supports, reading.had(high, "how high it is"), reading.had(
                concrete, "its concrete"), reading.had(cover, "its cover"), windows, beside(reading, beside, false),
                beside(reading, beside, true), new BoxTunnel.Behind(behind.contains("first"), behind.contains("last")));
    }

    private Dug last(final Reading reading, final List<Dug> beside) {
        return reading.had(beside.isEmpty() ? Optional.empty() : Optional.of(beside.getLast()),
                "which wall its slope is beside");
    }

    private BoxTunnel.Beside beside(final Reading reading, final List<Dug> all, final boolean right) {
        final Dug dug = reading.had(all.stream().filter(one -> one.right() == right).findFirst(), "the land beside its "
                + (right ? "right" : "left"));
        return new BoxTunnel.Beside(dug.high(), dug.slopes());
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
