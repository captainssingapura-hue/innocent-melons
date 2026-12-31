package melons.innocent.grounds.kept;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.PlaceCharacter;
import melons.innocent.grounds.leaves.Points;
import melons.innocent.grounds.leaves.RunningWater;
import melons.innocent.grounds.leaves.StandingWater;
import melons.innocent.grounds.leaves.Tarn;
import melons.innocent.grounds.leaves.TreeTops;

import java.util.List;

/**
 * The leaves of a land written down for {@link FromText}: a text for people to read, with one thing in each line, that
 * says of every grid where it lies and which bytes among {@code grids} it is.
 */
record AsText(LandLeaves leaves, Grids grids) {

    /** The form it is written in: one more whenever a text of before could not be read any more. */
    static final int FORM = 2;
    /** What stands for a figure nobody has said. */
    static final String UNKNOWN = "unknown";
    /** How wide a square of heights is about, in centimetres; and how many cells one of cover is. */
    private static final double SQUARE = 100_000;
    private static final int COVER_SQUARE = 128;
    private static final int LEAST_SIDE = 16;
    private static final int MOST_SIDE = 2_048;

    String text() {
        final StringBuilder text = new StringBuilder();
        line(text, "land-leaves", FORM);
        line(text, "name", quoted(leaves.extent().name()));
        line(text, "location", leaves.location().north(), leaves.location().east());
        line(text, "extent", leaves.extent().wide(), leaves.extent().deep());
        final PlaceCharacter character = leaves.character();
        line(text, "lines", character.snow(), character.scree(), character.trees());
        line(text, "rock", character.rock());
        line(text, "woods", character.woods());
        line(text, "crops", character.crops());
        heights(text, "ground", leaves.ground(), Exactness.EXACT);
        line(text, "finer-ground", leaves.finer().grids().size());
        leaves.finer().grids().forEach(grid -> heights(text, "finer", grid,
                Exactness.CENTIMETRES));
        cover(text, leaves.cover());
        trees(text, leaves.trees());
        waters(text);
        line(text, "named-peaks", leaves.peaks().all().size());
        leaves.peaks().all().forEach(peak -> {
            line(text, "peak", quoted(peak.latin()));
            line(text, "written-there", quoted(peak.written()));
            line(text, "at", peak.at().north(), peak.at().east());
            line(text, "metres", peak.metres().isPresent() ? peak.metres().getAsDouble() : UNKNOWN);
        });
        line(text, "climate", leaves.climate().climate().isPresent() ? 1 : 0);
        leaves.climate().climate().ifPresent(climate -> {
            line(text, "warmth", climate.warm().january(), climate.warm().july(), climate.high());
            line(text, "falls", climate.falls().january(), climate.falls().july());
        });
        line(text, "end", quoted(leaves.extent().name()));
        return text.toString();
    }

    private void heights(final StringBuilder text, final String word, final HeightGrid grid,
                         final Exactness exactness) {
        line(text, word, grid.over());
        points(text, grid.points(), grid.high(), exactness);
    }

    private void cover(final StringBuilder text, final CoverGrid cover) {
        line(text, "cover", cover.known() ? 1 : 0);
        if (cover.known()) {
            line(text, "cells", cover.west(), cover.south(), cover.columns(), cover.rows());
            final int[] numbers = new int[cover.written().count()];
            for (int at = 0; at < numbers.length; at++) {
                numbers[at] = cover.written().at(at);
            }
            kept(text, new Parting(cover.west(), cover.south(), cover.columns(), cover.rows(), COVER_SQUARE), numbers);
        }
    }

    private void trees(final StringBuilder text, final TreeTops trees) {
        line(text, "tree-tops", trees.known() ? 1 : 0);
        if (trees.known()) {
            points(text, trees.points(), trees.over(), Exactness.CENTIMETRES);
        }
    }

    private void points(final StringBuilder text, final Points points, final Figures figures,
                        final Exactness exactness) {
        line(text, "points", points.west(), points.south(), points.apart(), points.columns(), points.rows());
        line(text, "written", exactness);
        final int side = (int) Math.clamp(Math.round(SQUARE / points.apart()), LEAST_SIDE, MOST_SIDE);
        kept(text, new PartedPoints(points, side).parting(), exactness.numbers(figures));
    }

    private void kept(final StringBuilder text, final Parting parting, final int[] numbers) {
        final byte[] bytes = new GridFile(parting).bytes(numbers);
        line(text, "squares", parting.side());
        line(text, "kept", bytes.length, grids.put(bytes));
    }

    private void waters(final StringBuilder text) {
        line(text, "lakes", leaves.standing().lakes().size());
        for (final StandingWater lake : leaves.standing().lakes()) {
            line(text, "lake", quoted(lake.name()));
            line(text, "deepest", lake.deepest());
            spots(text, lake.shore());
        }
        line(text, "tarns", leaves.standing().tarns().size());
        for (final Tarn tarn : leaves.standing().tarns()) {
            line(text, "tarn", quoted(tarn.name()));
            line(text, "middle", tarn.middle().north(), tarn.middle().east());
            line(text, "sizes", tarn.length(), tarn.width(), tarn.way(), tarn.surface(), tarn.deepest());
        }
        line(text, "running-waters", leaves.running().all().size());
        for (final RunningWater water : leaves.running().all()) {
            line(text, "running", quoted(water.name()));
            line(text, "runs", water.runs());
            spots(text, water.line());
        }
        line(text, "planted-ground", leaves.planted().all().size());
        leaves.planted().all().forEach(area -> {
            line(text, "planted", area.with());
            spots(text, area.round());
        });
    }

    private void spots(final StringBuilder text, final List<Location> spots) {
        line(text, "spots", spots.size());
        spots.forEach(spot -> line(text, "at", spot.north(), spot.east()));
    }

    private String quoted(final String name) {
        if (name.chars().anyMatch(one -> Character.isISOControl(one) || one == '\u2028' || one == '\u2029')) {
            throw new IllegalArgumentException("a name is written in one line");
        }
        return '"' + name + '"';
    }

    private void line(final StringBuilder text, final String word, final Object... said) {
        text.append(word);
        for (final Object one : said) {
            text.append(' ').append(one);
        }
        text.append('\n');
    }
}
