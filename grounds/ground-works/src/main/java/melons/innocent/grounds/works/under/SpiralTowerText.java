package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A spiral tower as it is written down, a line to each thing said of it: what it is called, as a {@code tower}; each
 * part of something that it {@code supports}; where its {@code middle} is; how far round that its {@code rings} are;
 * how wide a {@code column} is either way, and a {@code beam} wide and deep; how thick the slab of its {@code floor}
 * is, and how wide and deep the girder under that; and each column that it {@code stands} on, in which ring, which way,
 * from how high and to how high. In metres.
 */
public record SpiralTowerText() {

    public SpiralTower read(final String text) {
        final Reading reading = new Reading("a spiral tower");
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        Optional<SpiralTower.Middle> middle = Optional.empty();
        Optional<List<Double>> rings = Optional.empty();
        Optional<SpiralTower.Section> column = Optional.empty();
        Optional<SpiralTower.Section> beam = Optional.empty();
        Optional<SpiralTower.Floor> floor = Optional.empty();
        final List<SpiralTower.Column> columns = new ArrayList<>();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "tower" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports.add(line.part());
                case "middle" -> middle = reading.once(middle, line, new SpiralTower.Middle(line.number(), line
                        .number()));
                case "rings" -> rings = reading.once(rings, line, line.numbers());
                case "column" -> column = reading.once(column, line, new SpiralTower.Section(line.number(), line
                        .number()));
                case "beam" -> beam = reading.once(beam, line, new SpiralTower.Section(line.number(), line.number()));
                case "floor" -> floor = reading.once(floor, line, new SpiralTower.Floor(line.number(), line
                        .number(), line.number()));
                case "stands" -> columns.add(new SpiralTower.Column((int) line.number(), line.number(), line.number(),
                        line.number()));
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        return new SpiralTower(reading.had(name, "its name"), supports, reading.had(middle, "where its middle is"),
                reading.had(rings, "its rings"), reading.had(column, "its columns"), reading.had(beam, "its beams"),
                reading.had(floor, "its floors"), columns);
    }

    /** {@code tower} as it is written, {@code said} of it first. */
    public String text(final SpiralTower tower, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\ntower " + tower.name() + "\n");
        tower.supports().forEach(part -> text.append(String.format(Locale.ROOT, "supports %.3f %.3f %s\n", part.from(),
                part.to(), part.of())));
        text.append(String.format(Locale.ROOT, "middle %.2f %.2f\nrings", tower.middle().x(), tower.middle().z()));
        tower.rings().forEach(ring -> text.append(String.format(Locale.ROOT, " %.2f", ring)));
        text.append(String.format(Locale.ROOT, "\ncolumn %.2f %.2f\nbeam %.2f %.2f\nfloor %.2f %.2f %.2f\n", tower
                .column().one(), tower.column().other(), tower.beam().one(), tower.beam().other(), tower.floor().slab(),
                tower.floor().wide(), tower.floor().deep()));
        tower.columns().forEach(one -> text.append(String.format(Locale.ROOT, "stands %d  %.1f  %.1f %.1f\n", one
                .ring(), one.way(), one.foot(), one.top())));
        return text.toString();
    }
}
