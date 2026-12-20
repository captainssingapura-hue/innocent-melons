package melons.innocent.grounds.works.earth;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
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
