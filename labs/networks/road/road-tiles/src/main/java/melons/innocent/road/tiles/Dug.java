package melons.innocent.road.tiles;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where a network's roads are dug into the ground, in a trench or a tunnel, and how low: the ground a car under it is
 * on. Worked out once, and then asked from any thread.
 */
public final class Dug {

    private final Map<Key, List<Piece>> pieces = new HashMap<>();
    private double lowest;

    public Dug(final Roads roads) {
        for (final Key tile : roads.tiles()) {
            for (final Stretch stretch : roads.in(tile)) {
                final Piece piece = roads.piece(stretch);
                boolean dug = false;
                for (int k = 1; k < piece.rows().size(); k++) {
                    dug |= piece.roofed(k) || piece.open(k);
                }
                if (dug) {
                    lowest = Math.min(lowest, piece.lowest() - Piece.DEEP);
                    over(stretch.box()).forEach(key -> pieces.computeIfAbsent(key, k -> new ArrayList<>()).add(piece));
                }
            }
        }
    }

    private List<Key> over(final Stretch.Box box) {
        final Key from = new Key(box.x0(), box.z0());
        final Key to = new Key(box.x1(), box.z1());
        final List<Key> over = new ArrayList<>();
        for (int i = from.across(); i <= to.across(); i++) {
            for (int j = from.along(); j <= to.along(); j++) {
                over.add(new Key(i, j));
            }
        }
        return over;
    }

    /** How high the ground is at a place, where it would be {@code ground} high. */
    public double height(final double x, final double z, final double ground) {
        double height = ground;
        for (final Piece piece : pieces.getOrDefault(new Key(x, z), List.of())) {
            final double dug = piece.dug(x, z);
            height = dug < height ? dug : height;
        }
        return height;
    }

    /** Whether any of a box over the map may be dug into. */
    public boolean touches(final double x0, final double z0, final double x1, final double z1) {
        return over(new Stretch.Box(x0, z0, x1, z1)).stream().anyMatch(pieces::containsKey);
    }

    /** How low it is anywhere. */
    public double lowest() {
        return lowest;
    }
}
