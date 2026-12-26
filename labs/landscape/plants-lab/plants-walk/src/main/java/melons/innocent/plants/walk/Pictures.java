package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.bake.Allsides;
import com.example.fxsuite.vulkan.term.Allround;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Direction;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Skyways;

import java.util.List;

/**
 * How a tree is pictured for its impostor, and how the card that wears the pictures is of them.
 *
 * @param sides how many ways it is pictured from, and how large each picture is
 * @param deep  how many times each picture is read again where the tree is as deep as the last reading said it is
 * @param sharp how much more than its share the nearest of the three pictures counts for: one, for no more
 * @param least how much of a point an evergreen has to be for its card to be there at all
 */
public record Pictures(Allsides sides, int deep, double sharp, double least) {

    /** Where a pixel covers so many points of a picture more than one, an evergreen is there where so much less is. */
    private static final double COARSE = 4;
    private static final double THINNER = 0.2;

    /**
     * As a run asks: {@code -Dimpostor.across=} 10, {@code low=} 2, {@code points=} 1024, {@code margin=},
     * {@code deep=} 2, {@code sharp=} 2 and {@code least=} 0.5.
     */
    public Pictures() {
        this(new Allsides(new Skyways(Integer.getInteger("impostor.across", 10), Double.parseDouble(System.getProperty(
                "impostor.low", "2"))), Integer.getInteger("impostor.points", 1_024),
                        Double.parseDouble(System.getProperty("impostor.margin", "0.06"))),
                Integer.getInteger("impostor.deep", 2),
                Double.parseDouble(System.getProperty("impostor.sharp", "2")),
                Double.parseDouble(System.getProperty("impostor.least", "0.5")));
    }

    /**
     * The same read once each, wherever the tree is deep there, and the nearest counting for the more to make up for
     * it: for trees so far off that what stands before their middles is hardly seen to be out of its place, since how
     * long a card takes to draw goes by how many times its pictures are read.
     */
    Pictures plainly() {
        return new Pictures(sides, 0, 2 * sharp, least);
    }

    /**
     * What a card is of: {@code solid}, there wherever enough of the tree is and else not at all; or else hiding as
     * much as the tree does there. As much of the sun reaches a point as the tree lets by to it, and all of the light
     * on everything alike, as it does on a tree drawn as itself.
     */
    Surface surface(final boolean solid) {
        final Allround seen = new Allround(sides.sheet(), deep, sharp);
        final Direction faces = seen.facing();
        final Surface of = new Surface(seen.colour(), List.of(), new Colour(0, 0, 0), 8).facing(faces).shaded(
                new Real(1), seen.sunned());
        // read coarsely a picture is evened, and what is thin or full of holes comes to less than it is anywhere
        final double point = 2 * (1 + sides.margin()) * sides.ways().across() / sides.points();
        final Real coarse = new Seen().covers().over(Math.sqrt(2) * point).less(new Real(1)).over(COARSE).held(0, 1);
        final Real enough = new Real(1).less(coarse.times(THINNER)).times(least);
        return solid ? of.onlyWhere(seen.there().times(0.5).over(enough)) : of.veiling(seen.there().held(0, 1));
    }
}
