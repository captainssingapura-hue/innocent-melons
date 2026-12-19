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
        final int far = new Stack(land).along() - 1;
        final double skirt = land.skirt();
        final double rim = Math.max(land.rim(), skirt * 1.01);
        for (int point = 0; point + 1 < rows.columns(); point++) {
            cut(covered, land, level, top, top.point(point + 1, 0), top.point(point, 0), new Spot(0, 0, -1), size,
                    at.row() == 0 ? rim : skirt);
            cut(covered, land, level, top, top.point(point, rows.rows() - 1), top.point(point + 1,
                    rows.rows() - 1), new Spot(0, 0, 1), size, at.row() == far ? rim : skirt);
            cut(covered, land, level, top, top.point(0, point), top.point(0, point + 1), new Spot(-1, 0, 0), size,
                    at.column() == 0 ? rim : skirt);
            cut(covered, land, level, top, top.point(rows.columns() - 1, point + 1), top.point(
                    rows.columns() - 1, point), new Spot(1, 0, 0), size, at.column() == last ? rim : skirt);
        }
        return new Faces(List.of(), covered.entrySet().stream().map(one -> new Sheet(one.getValue(),
                one.getKey().cover())).toList());
    }

    /** The cut face under the surface's edge from {@code one} to {@code other}, as much of it as is in the tile. */
    /**
     * A face straight down from the surface's edge between two points, so far down and no further than the tile's
     * foot. At the map's edge it is the land's cut face, of rock and facing out. At an edge shared with another tile
     * it is a skirt, seen only where the two tiles are looked at differently and their edges part: it is covered
     * and faces as the surface it hangs from, so it is told from that surface as little as may be.
     */
    private void cut(final Map<Ground, List<Patch>> covered, final Relief land, final double level,
                     final Surface top, final Spot one, final Spot other, final Spot out, final double size,
                     final double down) {
        final double rim = Math.max(land.rim(), land.skirt() * 1.01);
        final double first = Math.clamp(one.up(), 0, size);
        final double second = Math.clamp(other.up(), 0, size);
        final double under = Math.clamp(one.up() - down, 0, size);
        final double beneath = Math.clamp(other.up() - down, 0, size);
        if (first > under || second > beneath) {
            final boolean skirt = down < rim;
            final Spot faces = top.facing(one.across(), one.along());
            final Spot facing = top.facing(other.across(), other.along());
            final Ground cover = skirt ? land.cover(level + (one.up() + other.up()) / 2, Math.min(faces.up(),
                    facing.up())) : Ground.ROCK;
            covered.computeIfAbsent(cover, ground -> new ArrayList<>()).add(new Patch(List.of(new Spot(one.across(),
                    under, one.along()), new Spot(other.across(), beneath, other.along()), new Spot(other.across(),
                    second, other.along()), new Spot(one.across(), first, one.along())), skirt ? List.of(faces,
                    facing, facing, faces) : List.of(out, out, out, out)));
        }
    }
}
