package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * How a tile's faces are laid out: as much of the land's surface as lies in its layer, in patches from point to point,
 * grass where it is gentle and rock where it is steep; and, where the tile is at the map's edge, the cut face of the
 * ground there, from the surface down to the tile's bottom. Each patch of the surface is of one tile's and no other's,
 * so tiles stacked on each other draw nothing twice. Where something is dug, the surface is cut to its very edge and
 * its floor and sides are drawn in place of it.
 */
public record TileFacesOf(Attribute relief, Attribute at, Attribute surface) implements Derivation {

    /** How much a skirt faces outward at least. */
    private static final double OUTWARD = 0.01;

    @Override
    public String name() {
        return "the faces of a tile";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(relief, at, surface)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Relief land = (Relief) given.get(0);
        final TileAt at = (TileAt) given.get(1);
        final Surface top = (Surface) given.get(2);
        final Lattice rows = top.lattice();
        final double size = land.tile();
        final Map<Ground, List<Patch>> covered = new EnumMap<>(Ground.class);
        final double level = new Stack(land).corner(at).up();
        final Leaning faced = new Leaning(land, new Stack(land).corner(at), top);
        final Covering covering = new Covering(faced, level);
        final Seams seams = new Seams(top);
        final Map<Integer, List<Cell.Part>> cut = seams.cells(key -> inside(covering, key, rows, size) || outermost(
                top, key));
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                final int key = seams.key(column, row);
                if (inside(covering, key, rows, size)) {
                    final List<Spot> corners = covering.corners(column, row);
                    final List<Spot> facings = covering.facings(corners);
                    final Ground cover = covering.cell(corners, facings);
                    if (cut.containsKey(key)) {
                        dug(covered, covering, cut.get(key), cover);
                    } else {
                        covered.computeIfAbsent(cover, ground -> new ArrayList<>()).add(new Patch(corners, facings));
                    }
                }
            }
        }
        hung(covered, land, at, faced, cut);
        return new Faces(List.of(), covered.entrySet().stream().map(one -> new Sheet(one.getValue(),
                one.getKey().cover())).toList());
    }

    /** All that hangs from the surface's edges, the four of them. */
    private void hung(final Map<Ground, List<Patch>> covered, final Relief land, final TileAt at, final Leaning faced,
                      final Map<Integer, List<Cell.Part>> cut) {
        final Surface top = faced.top();
        final Seams seams = new Seams(top);
        final Stack stack = new Stack(land);
        final Hang skirt = new Hang(land.skirt(), false);
        final Hang rim = new Hang(land.rim(), true);
        final int most = top.lattice().columns() - 1;
        for (int point = 0; point < most; point++) {
            for (final Side side : List.of(new Side(seams.key(point, 0), top.point(point + 1, 0), top.point(point, 0),
                    new Spot(0, 0, -1), at.row() == 0 ? rim : skirt), new Side(seams.key(point, most - 1), top.point(
                            point, most), top.point(point + 1, most), new Spot(0, 0, 1), at.row() == stack.along() - 1
                                    ? rim : skirt), new Side(seams.key(0, point), top.point(0, point), top.point(0,
                                            point + 1), new Spot(-1, 0, 0), at.column() == 0 ? rim : skirt), new Side(
                                                    seams.key(most - 1, point), top.point(most, point + 1), top.point(
                                                            most, point), new Spot(1, 0, 0), at.column() == stack
                                                                    .across() - 1 ? rim : skirt))) {
                cut(covered, land, stack.corner(at).up(), faced, new Edge(top, cut.getOrDefault(side.cell(), List
                        .of())).from(side.one(), side.other()), side.out(), land.tile(), side.down());
            }
        }
    }

    /** A cell's side at the surface's edge, from one point to the other: which way is out, and what hangs from it. */
    private record Side(int cell, Spot one, Spot other, Spot out, Hang down) {
    }

    /** Whether a cell of the surface is this tile's: so high in the middle as to be in its layer. */
    private boolean inside(final Covering covering, final int key, final Lattice rows, final double size) {
        final double mean = covering.corners(key % rows.columns(), key / rows.columns()).stream().mapToDouble(Spot::up)
                .average().orElseThrow();
        return mean > 0 && mean <= size;
    }

    /**
     * Whether a cell is at the surface's edge and any of it over the tile's foot: whatever is dug there, a face hangs
     * from it, whichever tile the cell itself is of.
     */
    private boolean outermost(final Surface top, final int key) {
        final int column = key % top.lattice().columns();
        final int row = key / top.lattice().columns();
        return (column == 0 || row == 0 || column == top.lattice().columns() - 2 || row == top.lattice().rows() - 2)
                && Math.max(Math.max(top.point(column, row).up(), top.point(column + 1, row).up()), Math.max(top.point(
                        column, row + 1).up(), top.point(column + 1, row + 1).up())) > 0;
    }

    /**
     * The surface where something is dug in it, each flat piece as patches of four corners: the ground that is left
     * covered as it is all over the cell, and what is dug as it lies.
     */
    private void dug(final Map<Ground, List<Patch>> covered, final Covering covering, final List<Cell.Part> pieces,
                     final Ground ground) {
        for (final Cell.Part piece : pieces) {
            final List<Spot> corners = piece.corners();
            final List<Spot> facings = covering.facings(piece);
            final List<Patch> patches = covered.computeIfAbsent(covering.piece(piece, facings, ground), none ->
                    new ArrayList<>());
            // from its middle, so that a corner on a straight edge of it is a corner of what is drawn as well
            final Spot middle = corners.stream().reduce(Spot::plus).orElseThrow().times(1.0 / corners.size());
            final Spot facing = facings.stream().reduce(Spot::plus).orElseThrow().unit();
            for (int corner = 0; corner < corners.size(); corner += 2) {
                final int next = (corner + 1) % corners.size();
                final int last = corner + 2 <= corners.size() ? (corner + 2) % corners.size() : next;
                patches.add(new Patch(List.of(middle, corners.get(corner), corners.get(next), corners.get(last)), List
                        .of(facing, facings.get(corner), facings.get(next), facings.get(last))));
            }
        }
    }

    /** What hangs from an edge: how far down, and whether it is the land's cut face, at the map's edge, or a skirt. */
    private record Hang(double down, boolean cut) {
    }

    /**
     * A face straight down from the surface's edge, from spot to spot of {@code along}, so far down and no further than
     * the tile's foot. At the map's edge it is the land's cut face, of rock and facing out. At an edge shared with
     * another tile it is a skirt, seen only where the two tiles are looked at differently and their edges part: it is
     * covered and faces as the surface it hangs from, so it is told from that surface as little as may be, but never in
     * under it: whoever draws a face only from the side it faces would not have it where the ground rises to its edge.
     */
    private void cut(final Map<Ground, List<Patch>> covered, final Relief land, final double level,
                     final Leaning faced, final List<Spot> along, final Spot out, final double size,
                     final Hang down) {
        for (int point = 0; point + 1 < along.size(); point++) {
            straight(covered, land, level, faced, along.get(point), along.get(point + 1), out, size, down);
        }
    }

    /**
     * One straight piece of such a face. Where the surface goes under the tile's foot along it, the face ends where it
     * does: a corner held up at the foot would stand over the surface there, and cast a shadow on it.
     */
    private void straight(final Map<Ground, List<Patch>> covered, final Relief land, final double level,
                          final Leaning faced, final Spot one, final Spot other, final Spot out, final double size,
                          final Hang down) {
        hung(covered, land, level, faced, new Risen(one, other).from(), new Risen(other, one).from(), out, size, down);
    }

    /** A point of an edge, or, where it is under the tile's foot and the next is over it, where the edge comes up. */
    private record Risen(Spot one, Spot other) {

        Spot from() {
            return one.up() < 0 && other.up() > 0 ? one.plus(other.minus(one).times(-one.up() / (other.up() - one
                    .up()))) : one;
        }
    }

    private void hung(final Map<Ground, List<Patch>> covered, final Relief land, final double level,
                      final Leaning faced, final Spot one, final Spot other, final Spot out, final double size,
                      final Hang down) {
        final double first = Math.clamp(one.up(), 0, size);
        final double second = Math.clamp(other.up(), 0, size);
        // a block with a level foot is cut down to it all along its edge, and nothing hangs lower
        final double foot = Math.clamp(land.foot().orElse(level) - level, 0, size);
        final boolean footed = down.cut() && land.foot().isPresent();
        final double under = footed ? foot : Math.max(foot, Math.clamp(one.up() - down.down(), 0, size));
        final double beneath = footed ? foot : Math.max(foot, Math.clamp(other.up() - down.down(), 0, size));
        if (first > under || second > beneath) {
            final boolean skirt = !down.cut();
            final Spot faces = faced.facing(one.across(), one.along());
            final Spot facing = faced.facing(other.across(), other.along());
            final Ground cover = skirt ? faced.covered(List.of(one, other), level + (one.up() + other.up()) / 2,
                    Math.min(faces.up(), facing.up())) : land.ofItsRock(Ground.ROCK);
            covered.computeIfAbsent(cover, ground -> new ArrayList<>()).add(new Patch(List.of(new Spot(one.across(),
                    under, one.along()), new Spot(other.across(), beneath, other.along()), new Spot(other.across(),
                    second, other.along()), new Spot(one.across(), first, one.along())), skirt ? List.of(outward(faces,
                            out), outward(facing, out), outward(facing, out), outward(faces, out)) : List.of(out, out,
                                    out, out)));
        }
    }

    /** A facing with as much of it as is against {@code out} left away, and the least bit of that way in its place. */
    private Spot outward(final Spot facing, final Spot out) {
        final double along = facing.dot(out);
        return along >= OUTWARD ? facing : facing.plus(out.times(OUTWARD - along)).unit();
    }
}
