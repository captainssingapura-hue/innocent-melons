package melons.innocent.grounds.works.under;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;

import java.util.ArrayList;
import java.util.List;

/** Flat pieces as a sheet of four-cornered patches, each facing as it lies. */
public record Sheets() {

    public Sheet of(final List<Flat> flats, final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        flats.forEach(flat -> patches.addAll(patches(flat.corners(), flat.plane().facing())));
        return new Sheet(patches, cover);
    }

    /** All the faces of a block, each facing out of it. */
    public List<Patch> round(final Cast block) {
        final List<Spot> corners = new ArrayList<>(block.top().corners());
        corners.addAll(block.foot().corners());
        final Spot middle = corners.stream().reduce(Spot::plus).orElseThrow().times(1.0 / corners.size());
        final List<Patch> patches = new ArrayList<>();
        for (final List<Spot> face : block.faces()) {
            patches.addAll(patches(face, away(face, middle)));
        }
        return patches;
    }

    /** The way a flat face faces that faces away from {@code behind}. */
    public Spot away(final List<Spot> corners, final Spot behind) {
        final Spot square = corners.get(1).minus(corners.get(0)).cross(corners.getLast().minus(corners.get(0))).unit();
        return square.dot(corners.getFirst().minus(behind)) < 0 ? square.times(-1) : square;
    }

    /** A flat face of so many corners, that faces so. */
    public List<Patch> patches(final List<Spot> corners, final Spot facing) {
        final List<Patch> patches = new ArrayList<>();
        for (int corner = 1; corner + 1 < corners.size(); corner += 2) {
            final int last = Math.min(corner + 2, corners.size() - 1);
            patches.add(new Patch(List.of(corners.getFirst(), corners.get(corner), corners.get(corner + 1), corners.get(
                    last)), List.of(facing, facing, facing, facing)));
        }
        return patches;
    }
}
