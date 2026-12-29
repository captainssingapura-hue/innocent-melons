package melons.innocent.plants.walk;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.catalogue.Entry;
import com.example.fxsuite.catalogue.Gives;
import com.example.fxsuite.catalogue.Named;
import com.example.fxsuite.existence.Plants;
import melons.innocent.plants.mocks.PlantMock;
import melons.innocent.plants.mocks.PlantSheet;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Tree;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * The trees that are grown bough by bough, for the catalogue: one of each sort. Its levels are its stages, each cut
 * from the tree as grown; its impostor is made of it on the card ({@link Impostors}); its sheet is measured from
 * it, and the mock made to that is in leaf, for where it is one of many.
 */
public record TreesCatalogued() {

    /** Each of them. */
    public List<Entry> entries() {
        return Arrays.stream(Kind.values()).map(this::tree).toList();
    }

    private Entry tree(final Kind kind) {
        return new Entry(called(kind), new Named<>(new Plants.Tree(), kind.said()),
                said(kind)).giving(Gives.PARTS, Tree.class, () -> kind.tree(1))
                .giving(Gives.SHEET, PlantSheet.class, () -> new Measured(kind).sheet())
                .giving(Gives.MOCK, PlantMock.class, () -> new PlantMock(new Measured(kind).sheet()))
                .giving(Gives.LEVELS, Tree.class, () -> kind.tree(1))
                .giving(Gives.IMPOSTOR, WoodDrawn.Grown.class, () -> new WoodDrawn.Grown(kind, kind.tree(1)))
                .giving(Gives.SOLID, Block.class, () -> new Trunk(kind.tree(1).boughs().getFirst()).at(0, 0, 1));
    }

    /** What it is called: as it is said, but with no capital where it is named after no place. */
    private String called(final Kind kind) {
        return kind == Kind.POPLAR || kind == Kind.PINE ? kind.said() : kind.said().toLowerCase(Locale.ROOT);
    }

    private String said(final Kind kind) {
        return switch (kind) {
            case OAK -> "Grown in the open: a short thick trunk, forking low into a broad crown.";
            case WALNUT -> "A short stout trunk, a few heavy boughs, and twigs that end thick and blunt.";
            case BIRCH -> "Tall and slender, its bark white, its fine twigs hanging at their ends.";
            case POPLAR -> "A Lombardy poplar: a column, many times as high as it is wide.";
            case WILLOW -> "A weeping willow: wide boughs, and long twigs that hang straight down.";
            case PLANE -> "Tall and broad, its bark in patches of cream, olive and brown.";
            case RAIN_TREE -> "As along Singapore's roads: clear to over a lorry's height, and wider than high.";
            case PINE -> "A Chinese pine grown old: flat-topped, its needles in level pads all winter.";
        };
    }
}
