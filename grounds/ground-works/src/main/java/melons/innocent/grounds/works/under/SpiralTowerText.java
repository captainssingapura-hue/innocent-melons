package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A spiral tower as it is written down, a line to each thing said of it: what it is called, as a {@code tower}; each
 * part of something that it {@code supports}; where its {@code middle} is; how far round that its {@code rings} are;
 * how wide a {@code column} is either way, and a {@code beam} wide and deep; how thick the slab of its {@code floor}
 * is, and how wide and deep the girder under that; and each column that it {@code stands} on, in which ring, which way,
 * from how high and to how high. In metres.
 */
public record SpiralTowerText() {

    public SpiralTower read(final String text) {
        String name = "";
        final List<Part> supports = new ArrayList<>();
        final List<SpiralTower.Column> columns = new ArrayList<>();
        final Map<String, double[]> said = new HashMap<>();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] words = line.trim().split("\\s+", 2);
            switch (words[0]) {
                case "tower" -> name = words[1];
                case "supports" -> {
                    final String[] part = words[1].split("\\s+", 3);
                    supports.add(new Part(part[2], Double.parseDouble(part[0]), Double.parseDouble(part[1])));
                }
                case "stands" -> {
                    final double[] told = told(words[1]);
                    columns.add(new SpiralTower.Column((int) told[0], told[1], told[2], told[3]));
                }
                case "middle", "rings", "column", "beam", "floor" -> said.put(words[0], told(words[1]));
                default -> throw new IllegalArgumentException("not said of a spiral tower: " + line);
            }
        }
        final double[] middle = had(said, "middle");
        final double[] column = had(said, "column");
        final double[] beam = had(said, "beam");
        final double[] floor = had(said, "floor");
        return new SpiralTower(name, supports, new SpiralTower.Middle(middle[0], middle[1]), Arrays.stream(had(said,
                "rings")).boxed().toList(), new SpiralTower.Section(column[0], column[1]), new SpiralTower.Section(
                        beam[0], beam[1]), new SpiralTower.Floor(floor[0], floor[1], floor[2]), columns);
    }

    private double[] told(final String numbers) {
        return Arrays.stream(numbers.split("\\s+")).mapToDouble(Double::parseDouble).toArray();
    }

    private double[] had(final Map<String, double[]> said, final String what) {
        if (!said.containsKey(what)) {
            throw new IllegalArgumentException("not said of a spiral tower: its " + what);
        }
        return said.get(what);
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
