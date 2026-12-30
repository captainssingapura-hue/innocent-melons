package melons.innocent.grounds.works.under;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Above;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What is seen of an earthwork's earth on a land: as much of its top as is above that, since the rest is in it. Its bed
 * is of gravel. Its sides are covered with what grows on the land there, as it is at the time of the year, and are of
 * gravel as well where nothing does.
 */
record Seen(Relief on) {

    /** Of a bed and the sides to it, told in a frame in which the land's own begins at {@code back}. */
    Faces of(final List<Flat> bed, final List<Flat> sides, final Spot back) {
        final Above above = new Above(on);
        final Spot there = new Spot(0, 0, 0).minus(back);
        // the gravel first, though there be none: it is what the earth is of where it is dug bare
        final Map<Node, List<Flat>> covered = new LinkedHashMap<>(Map.of(new Materials.Gravel(), new ArrayList<>()));
        above.of(from(bed, back)).forEach(flat -> covered.get(new Materials.Gravel()).add(flat));
        above.of(from(sides, back)).forEach(flat -> covered.computeIfAbsent(cover(flat), none -> new ArrayList<>())
                .add(flat));
        final List<Sheet> sheets = new ArrayList<>();
        covered.forEach((of, flats) -> sheets.add(new Sheets().of(from(flats, there), new Cover(of))));
        return new Faces(List.of(), sheets);
    }

    private List<Flat> from(final List<Flat> flats, final Spot corner) {
        return flats.stream().map(flat -> flat.from(corner)).toList();
    }

    /** What covers a piece of a side, as the land is at its middle where that is so steep. */
    private Node cover(final Flat side) {
        final Spot middle = side.corners().stream().reduce(Spot::plus).orElseThrow().times(1.0 / side.corners().size());
        final double upward = side.plane().facing().up();
        final Ground cover = on.cover(middle.across(), middle.along(), middle.up(), upward);
        return switch (cover) {
            case GRASS, FADED_GRASS, DRY_GRASS, SNOW -> cover.material();
            // no tree stands on it: it is as the wood's floor beside it
            case FOREST, LITTER -> cover.trodden();
            default -> new Materials.Gravel();
        };
    }
}
