package melons.innocent.maps.offroad;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Mass;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Sheets;

import java.util.ArrayList;
import java.util.List;

/**
 * A board of black and white squares over a track, on a post at either side of it, where a lap begins and ends: for a
 * track that nothing can be painted on. The highest of what is driven goes under it.
 *
 * @param called what it is called
 * @param left   where the post on the left stands, in the land's frame, in centimetres, whatever its height
 * @param right  and the one on the right
 */
record Banner(String called, Spot left, Spot right) implements Laying {

    // in centimetres
    /** How high the board's foot is over the higher of the posts' feet. */
    static final double CLEAR = 480;
    /** How long a side of a square is, about; how many there are one over another. */
    private static final double SQUARE = 36;
    private static final int ROWS = 3;
    /** Half of how thick the board is, how far its white squares stand out of it, and half of how thick a post is. */
    private static final double THICK = 4;
    private static final double OUT = 1;
    private static final double POST = 9;
    private static final double DEEP = 60;

    @Override
    public Stretch on(final Relief natural) {
        final double under = natural.natural(left.across(), left.along());
        final double beyond = natural.natural(right.across(), right.along());
        final Spot at = new Spot(left.across(), under, left.along());
        final Spot across = new Spot(right.across() - left.across(), 0, right.along() - left.along());
        final double foot = Math.max(under, beyond) - under + CLEAR;
        final double top = foot + ROWS * SQUARE;
        final Cast board = cast(new Spot(0, 0, 0), across, THICK, top, ROWS * SQUARE);
        final List<Cast> posts = List.of(post(new Spot(0, 0, 0), across.unit(), top, 0), post(across, across.unit(),
                top, beyond - under));
        final List<Patch> dark = new ArrayList<>(new Sheets().round(board));
        posts.forEach(post -> dark.addAll(new Sheets().round(post)));
        final List<Patch> white = new ArrayList<>();
        final int many = (int) Math.round(across.length() / SQUARE);
        for (int row = 0; row < ROWS; row++) {
            for (int one = row % 2; one < many; one += 2) {
                white.addAll(new Sheets().round(cast(across.times((double) one / many), across.times((one + 1.0)
                        / many), THICK + OUT, top - row * SQUARE, SQUARE)));
            }
        }
        final List<List<Cast>> met = List.of(List.of(board), List.of(posts.getFirst()), List.of(posts.getLast()));
        return new Stretch(called, List.of(), new Stretch.Body(at, new Mass(List.of()).of(met), new Faces(List.of(),
                List.of(new Sheet(dark, new Cover(new Materials.Render(), 0.05, 0.05, 0.06, false)), new Sheet(white,
                        new Cover(new Materials.Render(), 0.93, 0.93, 0.92, false))))), List.of());
    }

    /** One from below its foot, that is so high, up to {@code top}. */
    private Cast post(final Spot middle, final Spot way, final double top, final double foot) {
        return cast(middle.minus(way.times(POST)), middle.plus(way.times(POST)), POST, top, top - foot + DEEP);
    }

    /** From one spot to another, so far to either side, its top so high over them and it {@code tall}. */
    private Cast cast(final Spot from, final Spot to, final double half, final double high, final double tall) {
        final Spot way = to.minus(from).unit();
        final Spot aside = new Spot(-way.along() * half, 0, way.across() * half);
        final Spot up = new Spot(0, high, 0);
        return new Cast(new Flat(List.of(from.minus(aside).plus(up), to.minus(aside).plus(up), to.plus(aside).plus(up),
                from.plus(aside).plus(up))), tall);
    }
}
