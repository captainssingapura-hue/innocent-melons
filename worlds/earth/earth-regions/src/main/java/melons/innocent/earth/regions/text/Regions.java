package melons.innocent.earth.regions.text;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.regions.Cells;
import melons.innocent.earth.studies.Climate;
import melons.innocent.earth.studies.Region;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;
import java.util.stream.Stream;

/**
 * The regions of a text, read one after another, and their cells given to them.
 *
 * @param cells whose each cell is, which is nobody's yet
 * @param lines the text, at the first of them
 */
record Regions(Cells cells, Lines lines) {

    /** So many that each cell can say whose it is. */
    private static final int MOST = Byte.MAX_VALUE;
    private static final int HEX = 16;

    /** So many of them. */
    List<Region> read(final int many) {
        final List<String> names = lines.saying("region");
        if (many < 1 || many > MOST || names.size() != many || names.stream().distinct().count() < many) {
            throw new IllegalArgumentException(many + " regions are said, and " + names.size() + " told of");
        }
        final Beside beside = new Beside(names);
        final Filling filling = new Filling(cells);
        final List<Region> regions = new ArrayList<>();
        final List<Outline> outlines = new ArrayList<>();
        for (int whose = 1; whose <= many; whose++) {
            regions.add(region());
            final Said size = new Said(lines.after("  size"));
            final String all = size.until(" cells").replace(",", "");
            lines.after("  from");
            final List<Outline> round = new ArrayList<>();
            while (lines.at("  outline ")) {
                round.add(outline(beside));
            }
            final int filled = filling.fill(whose, round);
            if (filled != Integer.parseInt(all)) {
                throw new IllegalArgumentException("the ways round it shut in " + filled + " cells, and not " + all);
            }
            outlines.addAll(round);
        }
        filling.agreed(outlines);
        return regions;
    }

    private Region region() {
        final String name = lines.after("region");
        final String after = lines.after("  divided");
        final List<Spot> seeds = words(lines.after("  seeds")).map(Said::new).map(said -> new Spot(Double.parseDouble(
                said.until(",")), Double.parseDouble(said.rest()))).toList();
        final String ground = lines.after("  ground");
        final Said climate = new Said(lines.after("  climate"));
        final Climate warm = new Climate(Double.parseDouble(climate.between("January ", " in the north, ")), Double
                .parseDouble(climate.until(" in the south, July ")), Double.parseDouble(climate.until(", rain ")),
                Integer.parseInt(climate.until(" mm")));
        final String ice = lines.after("  ice");
        final List<String> typical = list(lines.after("  landforms"));
        final List<String> inPlaces = lines.at("  in places ") ? list(lines.after("  in places")) : List.of();
        return new Region(name, after, seeds, ground, warm, ice, typical, inPlaces, Integer.parseInt(lines.after(
                "  colour"), HEX));
    }

    private Outline outline(final Beside beside) {
        final Degrees degrees = new Degrees();
        final Said from = new Said(lines.after("  outline"));
        final int row = cells.north() - degrees.minutes(from.between("from ", " "));
        final int column = degrees.minutes(from.rest()) - cells.west();
        final List<Side> sides = new ArrayList<>();
        while (lines.at("    beside ")) {
            sides.add(new Side(beside.of(lines.after("    beside")), lines.words("      ").stream().map(this::step)
                    .toList()));
        }
        return new Outline(row, column, sides);
    }

    private Step step(final String word) {
        final Way way = Stream.of(Way.values()).filter(one -> one.letter() == word.charAt(0)).findFirst().orElseThrow(
                () -> new IllegalArgumentException("no way to go: " + word));
        return new Step(way, Integer.parseInt(word.substring(1)));
    }

    private List<String> list(final String line) {
        final List<String> all = new ArrayList<>();
        final Said said = new Said(line + FromText.AND);
        while (!said.rest().isEmpty()) {
            all.add(said.until(FromText.AND));
        }
        return line.isEmpty() ? List.of() : all;
    }

    private Stream<String> words(final String line) {
        final StringTokenizer words = new StringTokenizer(line);
        return Stream.generate(words::nextToken).limit(words.countTokens());
    }
}
