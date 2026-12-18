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
 * so tiles stacked on each other draw nothing twice.
 */
public record TileFacesOf(Attribute relief, Attribute at, Attribute surface) implements Derivation {

    /** How far a surface may lean and still be grass: the least its facing is upward. */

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
        final List<Patch> rock = covered.computeIfAbsent(Ground.ROCK, cover -> new ArrayList<>());
        final double level = new Stack(land).corner(at).up();
        for (int row = 0; row + 1 < rows.rows(); row++) {
            for (int column = 0; column + 1 < rows.columns(); column++) {
                final List<Spot> corners = List.of(top.point(column, row), top.point(column + 1, row),
                        top.point(column + 1, row + 1), top.point(column, row + 1));
                final double mean = corners.stream().mapToDouble(Spot::up).average().orElseThrow();
                if (mean > 0 && mean <= size) {
                    final List<Spot> facings = corners.stream().map(corner -> top.facing(corner.across(),
                            corner.along())).toList();
                    final double upward = facings.stream().mapToDouble(Spot::up).min().orElseThrow();
                    covered.computeIfAbsent(land.cover(level + mean, upward), cover -> new ArrayList<>()).add(
                            new Patch(corners, facings));
                }
            }
        }
        final int last = new Stack(land).across() - 1;
        for (int point = 0; point + 1 < rows.columns(); point++) {
            if (at.row() == 0) {
                cut(rock, top.point(point + 1, 0), top.point(point, 0), new Spot(0, 0, -1), size);
            }
            if (at.row() == last) {
                cut(rock, top.point(point, rows.rows() - 1), top.point(point + 1, rows.rows() - 1), new Spot(0, 0, 1),
                        size);
            }
            if (at.column() == 0) {
                cut(rock, top.point(0, point), top.point(0, point + 1), new Spot(-1, 0, 0), size);
            }
            if (at.column() == last) {
                cut(rock, top.point(rows.columns() - 1, point + 1), top.point(rows.columns() - 1, point),
                        new Spot(1, 0, 0), size);
            }
        }
        return new Faces(List.of(), covered.entrySet().stream().map(one -> new Sheet(one.getValue(),
                one.getKey().cover())).toList());
    }

    /** The cut face under the surface's edge from {@code one} to {@code other}, as much of it as is in the tile. */
    private void cut(final List<Patch> rock, final Spot one, final Spot other, final Spot out, final double size) {
        final double first = Math.clamp(one.up(), 0, size);
        final double second = Math.clamp(other.up(), 0, size);
        if (first > 0 || second > 0) {
            rock.add(new Patch(List.of(new Spot(one.across(), 0, one.along()), new Spot(other.across(), 0,
                    other.along()), new Spot(other.across(), second, other.along()), new Spot(one.across(), first,
                    one.along())), List.of(out, out, out, out)));
        }
    }
}
