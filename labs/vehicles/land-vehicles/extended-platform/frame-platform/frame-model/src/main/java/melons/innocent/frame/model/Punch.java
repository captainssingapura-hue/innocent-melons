package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.forms.EarClipping;
import melons.innocent.parts.forms.Spot;

import java.util.List;
import java.util.function.Function;

/**
 * A piece of sheet with holes punched in it, drawn flat and set where the sheet is: its two faces and the holes' sides
 * through it; its outer edges left open, for the sheet to carry on from.
 *
 * @param outer   its outside's outline, drawn
 * @param inner   its inside's, of as many spots
 * @param holes   the holes in it, drawn
 * @param u       the way the drawing's along runs
 * @param v       the way the drawing's up runs
 * @param outside where a spot of the drawing is on the sheet's outside
 * @param inside  where it is on its inside
 */
public record Punch(List<Spot> outer, List<Spot> inner, List<List<Spot>> holes, Vec3 u, Vec3 v,
             Function<Spot, Skin.Corner> outside, Function<Spot, Skin.Corner> inside) {

    /** It put into {@code skin}. */
    public void into(final Skin skin) {
        final List<Spot> spots = face(skin, outer, outside);
        face(skin, inner, inside);
        int from = outer.size();
        for (final List<Spot> hole : holes) {
            walled(skin, spots.subList(from, from + hole.size()));
            from += hole.size();
        }
    }

    /** One face of it: its spots, the outline's first and then each hole's. */
    private List<Spot> face(final Skin skin, final List<Spot> outline, final Function<Spot, Skin.Corner> where) {
        final EarClipping cut = new EarClipping(outline, holes);
        final List<Spot> spots = cut.spots();
        final List<Integer> three = cut.triangles();
        for (int k = 0; k + 2 < three.size(); k += 3) {
            skin.three(where.apply(spots.get(three.get(k))), where.apply(spots.get(three.get(k + 1))),
                    where.apply(spots.get(three.get(k + 2))));
        }
        return spots;
    }

    /** The sides of a hole, through the sheet, facing its middle. */
    private void walled(final Skin skin, final List<Spot> hole) {
        for (int k = 0; k < hole.size(); k++) {
            final Spot p = hole.get(k);
            final Spot q = hole.get((k + 1) % hole.size());
            final Spot way = p.to(q);
            if (Math.hypot(way.u(), way.v()) > 1e-12) {
                skin.flat(u.times(way.v()).minus(v.times(way.u())), outside.apply(p).at(), outside.apply(q).at(),
                        inside.apply(q).at(), inside.apply(p).at());
            }
        }
    }
}
