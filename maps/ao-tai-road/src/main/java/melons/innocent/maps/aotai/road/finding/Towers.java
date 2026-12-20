package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.ProposedTower;
import melons.innocent.grounds.works.under.SpiralTower;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.aotai.road.Ramp;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the tower of a ramp of the ridge's road, and writes it down in the directory that is told, which ramp being
 * told after that: a floor to each carriageway, from where its last groundwork before the ramp ends to where its first
 * one after it begins.
 */
public final class Towers {

    private static final String SAID = "Found on the land by Towers, and kept. Its floors are had from the roads.";
    /** How many ways from its middle it has columns in. */
    private static final int FRAMES = 16;
    /** How far from a road's middle a ring of columns is beside it, and how wide a column is either way, in metres. */
    private static final double BESIDE = 6;
    private static final SpiralTower.Section COLUMN = new SpiralTower.Section(1.8, 2.8);
    private static final SpiralTower.Section BEAM = new SpiralTower.Section(1.8, 1.8);
    private static final SpiralTower.Floor FLOOR = new SpiralTower.Floor(0.3, 4.5, 1.2);

    public static void main(final String[] args) throws IOException {
        final Base ridge = new AoTai().chart().base();
        for (int k = 1; k < args.length; k++) {
            final int ramp = Integer.parseInt(args[k]);
            Files.writeString(Path.of(args[0], new RidgeGroundworks().file(ramp)), new SupportingText().text(
                    new Towers().found(ridge, ramp), SAID));
        }
    }

    SpiralTower found(final Base ridge, final int which) {
        final Ramp ramp = new RidgeRoads().ramps().get(which - 1);
        final double datum = ridge.called().datum();
        final List<Double> rings = List.of(ramp.inner() - BESIDE, (ramp.inner() + ramp.outer()) / 2, ramp.outer()
                + BESIDE);
        final SpiralTower bare = new SpiralTower("Ramp " + which + ": spiral tower", parts(which),
                new SpiralTower.Middle(ramp.x(), ramp.z()), rings, COLUMN, BEAM, FLOOR, List.of());
        return new ProposedTower(bare, FRAMES, new RidgeGroundworks().laid(bare, datum).undersides(), ridge.natural(),
                datum).found();
    }

    /** The eastbound's, and then the westbound's, each the way it goes. */
    private List<Part> parts(final int ramp) {
        final List<Part> parts = new ArrayList<>();
        for (final String way : List.of("Eastbound", "Westbound")) {
            final int before = way.equals("Eastbound") ? ramp : ramp + 1;
            final int after = way.equals("Eastbound") ? ramp + 1 : ramp;
            final double ends = length(way + " " + before);
            parts.add(new Part(way + " " + before, Math.floor(ends) - Beds.RAMPS, ends));
            parts.add(new Part(way + " round ramp " + ramp, 0, length(way + " round ramp " + ramp)));
            parts.add(new Part(way + " " + after, 0, Beds.RAMPS));
        }
        return parts;
    }

    /** How long a section is, to the millimetre, which is how it is written down. */
    private double length(final String section) {
        return new RidgeRoads().map().sections().stream().map(one -> (PlainSection) one.section()).filter(one -> one
                .name().equals(section)).mapToDouble(one -> Math.floor(new PlainWorks(one).length() * 10) / 1_000)
                .findFirst().orElseThrow();
    }
}
