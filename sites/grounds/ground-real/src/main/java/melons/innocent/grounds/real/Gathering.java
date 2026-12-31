package melons.innocent.grounds.real;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.Extent;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.NamedPeaks;
import melons.innocent.grounds.leaves.NaturalLand;
import melons.innocent.grounds.leaves.PlantedArea;
import melons.innocent.grounds.leaves.PlantedAreas;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.grounds.leaves.RunningWaters;
import melons.innocent.grounds.leaves.StandingWaters;
import melons.innocent.grounds.leaves.TreeTops;

import java.util.List;
import java.util.Optional;

/**
 * The leaves of a real place's land gathered out of what has been fetched of it: the elevation, the land cover, the
 * trees' heights, the surveys and the maps of waters and ways. This and what it calls upon is all that reads any of
 * that; the land is worked out from the leaves, and never asks where they are from.
 */
public record Gathering(LandLeaves leaves) {

    /** How far apart the points of the ground are, in centimetres; and how many times nearer a survey's are kept. */
    private static final double APART = 3_125;
    private static final double SURVEYED = 16;

    /** What is known of {@code place} by the whole Earth's data and the maps. */
    public Gathering(final Place place) {
        this(new Gathering(new LandLeaves(new Location(place.north(), place.east()), new Extent(place.name(), place
                .wide(), place.deep()), place.covering().said())).mapped(new MappedWays(place).all()).leaves);
    }

    /** The land they come to, as fine as {@code -Dland.fine=} says; else {@code usual} halvings finer. */
    public RealLand land(final int usual) {
        return new RealLand(leaves, usual);
    }

    /** The place whose leaves they are. */
    private Place place() {
        return new Place(leaves);
    }

    private Gathering with(final Attribute attribute, final ValueObject value) {
        return new Gathering(leaves.with(attribute, value));
    }

    /** With the ground, what covers it, its trees, its running water and what is planted; {@code ways} are its ways. */
    private Gathering mapped(final List<MappedWays.Way> ways) {
        final Place place = place();
        final NaturalLand land = new NaturalLand();
        final CoverGrid cover = "rule".equals(System.getProperty("land.cover")) ? new CoverGrid() : new LandCover(ways
                .isEmpty() ? Optional.empty() : Optional.of(new Unbuilt(place, ways))).over(place);
        final TreeHeights heights = new TreeHeights();
        final TreeTops trees = !"rule".equals(System.getProperty("land.cover")) && heights.had(place)
                ? new TopsOfTrees(place, cover, new MappedTallness(place, heights)).tops() : new TreeTops();
        final PlantedAreas planted = new PlantedAreas(ways.stream().filter(way -> way.sort() == MappedWays.Sort.PALMS)
                .map(way -> new PlantedArea(PlantedArea.Planting.OIL_PALMS, way.points().stream().map(
                        MappedWaters.At::location).toList())).toList());
        return with(land.cover(), cover).with(land.trees(), trees).with(land.ground(), ground(place, trees)).with(land
                .running(), running(place)).with(land.planted(), planted).with(land.peaks(), new NamedPeaks(
                        new Names(place).peaks()));
    }

    /** Its bare ground, over a level a whole number of kilometres over the sea. */
    private HeightGrid ground(final Place place, final TreeTops trees) {
        final double wide = place.wide() * 100;
        final double deep = place.deep() * 100;
        final int columns = (int) Math.round(wide / APART) + 1;
        final int rows = (int) Math.round(deep / APART) + 1;
        final Elevation elevation = new Elevation();
        final float[] measured = new float[columns * rows];
        for (int at = 0; at < measured.length; at++) {
            measured[at] = (float) elevation.metres(place.north((at / columns * APART - deep / 2) / 100), place.east((at
                    % columns * APART - wide / 2) / 100));
        }
        final float[] metres = trees.known() ? new UnderTrees(trees).ground(measured, columns, APART) : measured;
        double least = Double.MAX_VALUE;
        for (final float one : metres) {
            least = Math.min(least, one);
        }
        final double over = 1_000 * Math.floor(least / 1_000);
        final float[] high = new float[metres.length];
        for (int at = 0; at < high.length; at++) {
            high[at] = (float) ((metres[at] - over) * 100);
        }
        return new HeightGrid(new Points(-wide / 2, -deep / 2, APART, columns, rows), over, new Figures(high));
    }

    private RunningWaters running(final Place place) {
        return new RunningWaters(new MappedWaters(place).all().stream().filter(water -> water.lies()
                == MappedWaters.Lies.RUNNING).map(water -> new RunningWater(switch (water.sort()) {
                    case "river" -> RunningWater.Runs.RIVER;
                    case "stream" -> RunningWater.Runs.STREAM;
                    default -> RunningWater.Runs.DITCH;
                }, water.name(), water.points().stream().map(MappedWaters.At::location).toList())).toList());
    }

    /**
     * And its ground as finely as its country has surveyed it, wherever that has been fetched. At its border a survey
     * runs out into the land as that is, made {@code fine} halvings finer than its points.
     */
    public Gathering surveyed(final int fine) {
        return with(new NaturalLand().finer(), new FineSurveys().in(land(fine).shape(), place(), leaves.ground().over(),
                APART / SURVEYED));
    }

    /** And {@code lakes} with beds, as many of them as the map of its waters has. */
    public Gathering sounded(final List<Sounded> lakes) {
        return with(new NaturalLand().standing(), new StandingWaters(lakes.stream().flatMap(lake -> lake.in(place())
                .stream()).toList(), leaves.standing().tarns()));
    }

    /** And {@code lakes} with beds, known by their sizes alone. */
    public Gathering sized(final List<Lake> lakes) {
        return with(new NaturalLand().standing(), new StandingWaters(leaves.standing().lakes(), lakes.stream().map(
                Lake::said).toList()));
    }
}
