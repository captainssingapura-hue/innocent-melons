package melons.innocent.grounds.kept;

import melons.innocent.grounds.climate.Climate;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Months;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.CropsKind;
import melons.innocent.grounds.leaves.Extent;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.FinerHeights;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.KnownClimate;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NamedPeak;
import melons.innocent.grounds.leaves.NamedPeaks;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.Numbers;
import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.Rock;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.grounds.leaves.RunningWaters;
import melons.innocent.grounds.leaves.StandingWater;
import melons.innocent.grounds.leaves.StandingWaters;
import melons.innocent.grounds.leaves.Tarn;
import melons.innocent.grounds.leaves.TreeTops;
import melons.innocent.grounds.leaves.WoodsKind;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.Supplier;

/**
 * The leaves of a land read from what {@link AsText} wrote, wherever it comes from. Each line has to be the one that is
 * looked for; there is no word in it that says what is to be made of it, or where anything else is to be found. A text
 * that is cut short, or does not agree with itself or its grids, is refused with the line that is wrong.
 */
record FromText(String text, Grids grids) {

    LandLeaves leaves() {
        final Lines lines = new Lines(text);
        try {
            return all(lines);
        } catch (final IllegalArgumentException wrong) {
            throw new IllegalArgumentException("leaves not to be read, at line " + lines.number() + ": " + wrong
                    .getMessage(), wrong);
        }
    }

    private LandLeaves all(final Lines lines) {
        final String form = lines.after("land-leaves");
        if (!form.equals(String.valueOf(AsText.FORM))) {
            throw new IllegalArgumentException("they are of another form, " + form);
        }
        final String name = lines.name("name");
        final Location location = location(lines, "location");
        final double[] extent = lines.numbers("extent", 2);
        final NaturalLand land = new NaturalLand();
        final LandLeaves leaves = new LandLeaves(location, new Extent(name, extent[0], extent[1]), character(lines))
                .with(land.ground(), heights(lines, "ground")).with(land.finer(), new FinerHeights(several(lines,
                        "finer-ground", () -> heights(lines, "finer")))).with(land.cover(), cover(lines)).with(land
                                .trees(), trees(lines)).with(land.standing(), standing(lines)).with(land.running(),
                                        new RunningWaters(several(lines, "running-waters", () -> running(lines))))
                .with(land.planted(), new PlantedAreas(several(lines, "planted-ground", () -> new PlantedArea(
                        PlantedArea.Planting.valueOf(lines.after("planted")), spots(lines))))).with(land.peaks(),
                                new NamedPeaks(several(lines, "named-peaks", () -> peak(lines)))).with(land.climate(),
                                        climate(lines));
        if (!lines.name("end").equals(name) || !lines.over()) {
            throw new IllegalArgumentException("they do not end as they began");
        }
        return leaves;
    }

    private PlaceCharacter character(final Lines lines) {
        final double[] over = lines.numbers("lines", 3);
        return new PlaceCharacter(over[0], over[1], over[2], Rock.valueOf(lines.after("rock")), WoodsKind.valueOf(lines
                .after("woods")), CropsKind.valueOf(lines.after("crops")));
    }

    private HeightGrid heights(final Lines lines, final String word) {
        final double over = lines.numbers(word, 1)[0];
        final Points points = points(lines);
        return new HeightGrid(points, over, figures(lines, points));
    }

    private Points points(final Lines lines) {
        final List<String> said = lines.words("points", 5);
        return new Points(Double.parseDouble(said.get(0)), Double.parseDouble(said.get(1)), Double.parseDouble(said.get(
                2)), Integer.parseInt(said.get(3)), Integer.parseInt(said.get(4)));
    }

    private Figures figures(final Lines lines, final Points points) {
        final Exactness exactness = Exactness.valueOf(lines.after("written"));
        return exactness.figures(kept(lines, new PartedPoints(points, side(lines)).parting()));
    }

    private CoverGrid cover(final Lines lines) {
        if (!there(lines, "cover")) {
            return new CoverGrid();
        }
        final int[] cells = lines.words("cells", 4).stream().mapToInt(Integer::parseInt).toArray();
        final int[] numbers = kept(lines, new Parting(cells[0], cells[1], cells[2], cells[3], side(lines)));
        final byte[] written = new byte[numbers.length];
        for (int at = 0; at < written.length; at++) {
            if (numbers[at] < 0 || numbers[at] > Byte.MAX_VALUE) {
                throw new IllegalArgumentException("there is no cover numbered " + numbers[at]);
            }
            written[at] = (byte) numbers[at];
        }
        return new CoverGrid(cells[0], cells[1], cells[2], cells[3], new Numbers(written));
    }

    private TreeTops trees(final Lines lines) {
        if (!there(lines, "tree-tops")) {
            return new TreeTops();
        }
        final Points points = points(lines);
        return new TreeTops(points, figures(lines, points));
    }

    private boolean there(final Lines lines, final String word) {
        final int many = lines.many(word);
        if (many > 1) {
            throw new IllegalArgumentException("there is one of " + word + " or none");
        }
        return many == 1;
    }

    private int side(final Lines lines) {
        return Integer.parseInt(lines.after("squares"));
    }

    private int[] kept(final Lines lines, final Parting parting) {
        final List<String> said = lines.words("kept", 2);
        return new GridFile(parting).numbers(grids.of(said.get(1), Integer.parseInt(said.get(0))));
    }

    private StandingWaters standing(final Lines lines) {
        final List<StandingWater> lakes = several(lines, "lakes", () -> {
            final String name = lines.name("lake");
            final double deepest = lines.numbers("deepest", 1)[0];
            return new StandingWater(name, spots(lines), deepest);
        });
        return new StandingWaters(lakes, several(lines, "tarns", () -> {
            final String name = lines.name("tarn");
            final Location middle = location(lines, "middle");
            final double[] sizes = lines.numbers("sizes", 5);
            return new Tarn(name, middle, sizes[0], sizes[1], sizes[2], sizes[3], sizes[4]);
        }));
    }

    private RunningWater running(final Lines lines) {
        final String name = lines.name("running");
        return new RunningWater(RunningWater.Runs.valueOf(lines.after("runs")), name, spots(lines));
    }

    private KnownClimate climate(final Lines lines) {
        if (!there(lines, "climate")) {
            return new KnownClimate();
        }
        final double[] warmth = lines.numbers("warmth", 3);
        final double[] falls = lines.numbers("falls", 2);
        return new KnownClimate(Optional.of(new Climate(new Months(warmth[0], warmth[1]), warmth[2], new Months(
                falls[0], falls[1]))));
    }

    private NamedPeak peak(final Lines lines) {
        final String latin = lines.name("peak");
        final String written = lines.name("written-there");
        final Location at = location(lines, "at");
        final String metres = lines.after("metres");
        return new NamedPeak(at, latin, written, metres.equals(AsText.UNKNOWN) ? OptionalDouble.empty() : OptionalDouble
                .of(Double.parseDouble(metres)));
    }

    private List<Location> spots(final Lines lines) {
        return several(lines, "spots", () -> location(lines, "at"));
    }

    private Location location(final Lines lines, final String word) {
        final double[] at = lines.numbers(word, 2);
        return new Location(at[0], at[1]);
    }

    private <T> List<T> several(final Lines lines, final String word, final Supplier<T> one) {
        final int many = lines.many(word);
        final List<T> several = new ArrayList<>();
        while (several.size() < many) {
            several.add(one.get());
        }
        return several;
    }
}
