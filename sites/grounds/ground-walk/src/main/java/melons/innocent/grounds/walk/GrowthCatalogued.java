package melons.innocent.grounds.walk;

import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Plants;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.core.Growing;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * What grows on a land as stand-ins, for the catalogue: the trees one by one, the rest by the patch. Few faces each,
 * and so with no levels; the trees far off are pictures, taken as a land's woods are drawn.
 */
public record GrowthCatalogued() {

    /**
     * One sort as it is formed.
     *
     * @param parts its meshes, each of one colour
     */
    public record Formed(List<GrowthFormed.Part> parts) {
    }

    /** Each of them. */
    public List<Entry> entries() {
        return Arrays.stream(Growing.values()).map(this::grown).toList();
    }

    private Entry grown(final Growing sort) {
        final Entry entry = switch (sort) {
            case BROADLEAF -> said(new Plants.Tree(), "Broadleaf", "A stand-in for a tree in full leaf.");
            case PALE_BROADLEAF -> said(new Plants.Tree(), "Pale broadleaf", "The same, its leaves paler.");
            case CONIFER -> said(new Plants.Tree(), "Conifer", "A stand-in for a fir: a trunk under two cones.");
            case SHRUBS -> said(new Plants.Shrub(), "Shrubs", "A patch of low bushes.");
            case GRASS -> said(new Plants.GroundCover(), "Grass", "A patch of tufts.");
            case FLOWERS -> said(new Plants.GroundCover(), "Wild flowers", "A patch of tufts with flowers among them.");
            case UNDERGROWTH -> said(new Plants.GroundCover(), "Undergrowth", "A patch of ferns and small bushes, as"
                    + " under trees.");
            case CABBAGE -> said(new Plants.GroundCover(), "Cabbage", "A patch of cabbages in rows.");
            case LETTUCE -> said(new Plants.GroundCover(), "Lettuce", "A patch of lettuces in rows.");
            case CAULIFLOWER -> said(new Plants.GroundCover(), "Cauliflower", "A patch of cauliflowers in rows.");
            case TOMATO -> said(new Plants.GroundCover(), "Tomato", "A patch of tomatoes, staked, in rows.");
            case MAIZE -> said(new Plants.GroundCover(), "Maize", "A patch of maize in rows, over a person's height.");
            case POTATO -> said(new Plants.GroundCover(), "Potato", "A patch of potatoes in rows.");
        };
        final Entry formed = entry.giving(Gives.PARTS, Formed.class, () -> new Formed(new GrowthFormed().of(sort)));
        return sort.tree() ? formed.giving(Gives.SOLID, Umbrella.class, () -> new Stem(sort, 1).solid()) : formed;
    }

    private Entry said(final Leaf<?> kind, final String title, final String said) {
        return new Entry(title.toLowerCase(Locale.ROOT) + " stand-in", new Named<>(kind, title), said);
    }
}
