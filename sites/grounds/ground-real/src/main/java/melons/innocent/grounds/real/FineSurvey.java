package melons.innocent.grounds.real;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Refining;

import java.util.Optional;

/**
 * What a country's own survey has of a place: the bare ground, its trees and houses not in it, as heights
 * over the place's base at spots of the place.
 */
final class FineSurvey implements Refining.Finer {

    private static final double CENTIMETRES = 100;
    /** How far apart, in metres, the grid is asked where a spot is; between, it is straight to a millimetre. */
    private static final double ASKED = 250;

    private final Place place;
    private final double base;
    private final SurveySheets sheets;
    private final int columns;
    private final int rows;
    private final double[] across;
    private final double[] down;

    /** What {@code sheets} have of {@code place}, whose heights are to be over {@code base} metres. */
    FineSurvey(final Place place, final double base, final SurveySheets sheets) {
        this.place = place;
        this.base = base;
        this.sheets = sheets;
        this.columns = (int) Math.ceil(place.wide() / ASKED) + 1;
        this.rows = (int) Math.ceil(place.deep() / ASKED) + 1;
        this.across = new double[columns * rows];
        this.down = new double[columns * rows];
        final Grid grid = sheets.grid();
        for (int at = 0; at < across.length; at++) {
            final Grid.On on = grid.on(place.north(at / columns * ASKED - place.deep() / 2), place.east(at % columns
                    * ASKED - place.wide() / 2));
            across[at] = sheets.across(on);
            down[at] = sheets.down(on);
        }
    }

    /** The oblong of the place it may say anything of; nothing, where it lies elsewhere. */
    Optional<Bounds> round() {
        double west = Double.MAX_VALUE;
        double east = -Double.MAX_VALUE;
        double south = Double.MAX_VALUE;
        double north = -Double.MAX_VALUE;
        final double step = ASKED / 5;
        for (double x = -place.wide() / 2; x <= place.wide() / 2; x += step) {
            for (double z = -place.deep() / 2; z <= place.deep() / 2; z += step) {
                if (within(x * CENTIMETRES, z * CENTIMETRES) > 0) {
                    west = Math.min(west, x - step);
                    east = Math.max(east, x + step);
                    south = Math.min(south, z - step);
                    north = Math.max(north, z + step);
                }
            }
        }
        return west > east ? Optional.empty() : Optional.of(new Bounds(new Spot(west * CENTIMETRES, 0, south
                * CENTIMETRES), new Spot(east * CENTIMETRES, 0, north * CENTIMETRES)));
    }

    /** What {@code of} says at a spot of the place, between the spots the grid was asked of. */
    private double between(final double[] of, final double x, final double z) {
        final double far = Math.clamp((x / CENTIMETRES + place.wide() / 2) / ASKED, 0, columns - 1);
        final double back = Math.clamp((z / CENTIMETRES + place.deep() / 2) / ASKED, 0, rows - 1);
        final int column = Math.min((int) far, columns - 2);
        final int row = Math.min((int) back, rows - 2);
        final double s = far - column;
        final double t = back - row;
        final int at = row * columns + column;
        return (1 - t) * ((1 - s) * of[at] + s * of[at + 1]) + t * ((1 - s) * of[at + columns] + s * of[at + columns
                + 1]);
    }

    @Override
    public double high(final double x, final double z) {
        return (sheets.metres(between(across, x, z), between(down, x, z)) - base) * CENTIMETRES;
    }

    @Override
    public double within(final double x, final double z) {
        return sheets.within(between(across, x, z), between(down, x, z)) * CENTIMETRES;
    }
}
