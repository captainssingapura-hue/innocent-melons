package melons.innocent.road.tiles;

import melons.innocent.road.spec.Lining;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A tile of road to be drawn, with its junctions: its surface, its lines, what carries it and stands along it, and its
 * signs, parted by what each is made of, every sheet in the tile's own frame from its near left corner, as high as
 * the map. Made whole, and then only read.
 */
public final class Sheets {

    private final Key tile;
    private final Sheet surface = new Sheet();
    private final Sheet lines = new Sheet();
    private final Sheet concrete = new Sheet();
    private final Sheet metal = new Sheet();
    private final Sheet earth = new Sheet();
    private final Sheet lamps = new Sheet();
    private final Sheet flowers = new Sheet();
    private final Sheet green = new Sheet();
    private final Sheet blue = new Sheet();
    private final List<Stood> trees = new ArrayList<>();
    private final Map<Lining.Course, Sheet> lined = new LinkedHashMap<>();

    /** {@code tile} of {@code roads}. */
    public Sheets(final Roads roads, final Key tile) {
        this.tile = tile;
        roads.furnished().courses().forEach(course -> lined.put(course, new Sheet()));
        final Drawing cast = new Drawing(concrete, tile);
        roads.plates(tile).forEach(plate -> plate.on(surface, concrete, lines, tile));
        roads.signs(tile).forEach(sign -> sign.on(new Drawing(sign.fast() ? green : blue, tile), new Drawing(lines,
                tile), new Drawing(metal, tile)));
        for (final Stretch stretch : roads.in(tile)) {
            final Shared shared = roads.shared(stretch);
            new Surfaced(shared).on(new Drawing(surface, tile));
            new Painted(roads, shared.piece()).on(lines, tile);
            new Carrying(roads, shared).on(cast);
            new Banked(shared).on(new Drawing(earth, tile), cast);
            final List<Padded> laid = roads.paddings(shared);
            padded(laid);
            trees.addAll(new Avenue(roads, stretch.road(), laid).stood());
            new Boxed(roads, shared.piece()).on(cast, new Drawing(lamps, tile));
            roads.barriers(shared).forEach(barrier -> {
                new Barred(barrier).on(new Drawing(metal, tile), cast);
                roads.furnished().lining(stretch.road(), barrier).ifPresent(lining ->
                        new Lined(barrier, lining).on(lined, tile));
            });
        }
    }

    private void padded(final List<Padded> lengths) {
        final Drawing hedges = new Drawing(flowers, tile);
        for (int k = 0; k < lengths.size(); k++) {
            final Padded one = lengths.get(k);
            one.on(new Drawing(earth, tile), new Drawing(concrete, tile), hedges);
            if (k == 0 || !one.on(lengths.get(k - 1))) {
                one.ended(true, new Drawing(concrete, tile), hedges);
            }
            if (k == lengths.size() - 1 || !lengths.get(k + 1).on(one)) {
                one.ended(false, new Drawing(concrete, tile), hedges);
            }
        }
    }

    public Key tile() {
        return tile;
    }

    public Sheet surface() {
        return surface;
    }

    public Sheet lines() {
        return lines;
    }

    /** Decks, piers, walls, tunnels and the barriers on them. */
    public Sheet concrete() {
        return concrete;
    }

    /** Rails and their posts, and the posts of signs. */
    public Sheet metal() {
        return metal;
    }

    /** The banks of the earth made up under roads, and the grass between them. */
    public Sheet earth() {
        return earth;
    }

    /** Hedges in flower. */
    public Sheet flowers() {
        return flowers;
    }

    /** The boards of signs on fast roads, green; and of those on others, blue. */
    public Sheet green() {
        return green;
    }

    public Sheet blue() {
        return blue;
    }

    /** The trees that stand along its roads. */
    public List<Stood> trees() {
        return List.copyOf(trees);
    }

    /** The panels on tunnels' walls: each course's that there is in any lining, in that order. */
    public List<Sheet> lined() {
        return List.copyOf(lined.values());
    }

    /** The lamps in tunnels. */
    public Sheet lamps() {
        return lamps;
    }
}
