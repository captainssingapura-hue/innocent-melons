package com.example.fxsuite.building;

import java.util.List;
import java.util.Optional;

/**
 * Whether a flat stretch is covered by solids with no gap: a floor, or a wall. It is cut where the solids end,
 * again and again, till each piece is in one of them, or in none.
 *
 * @param solids the solids
 */
record Covered(List<Hull> solids) {

    /** A gap less than this each way is none. */
    private static final double FINE = 5;
    private static final double EDGE = 0.05;

    /** A gap in {@code stretch}, an upright box with hardly any thickness one way; nothing, where there is none. */
    Optional<Hull> gap(final Hull stretch) {
        return gap(stretch, solids.stream().filter(solid -> solid.near(stretch)).toList());
    }

    private Optional<Hull> gap(final Hull piece, final List<Hull> near) {
        if (near.stream().anyMatch(solid -> solid.holds(piece))) {
            return Optional.empty();
        }
        int longest = 0;
        int sides = 0;
        for (int way = 0; way < 3; way++) {
            longest = size(piece, way) > size(piece, longest) ? way : longest;
            sides += size(piece, way) > FINE ? 1 : 0;
        }
        if (sides < 2) {
            return Optional.empty();
        }
        final List<Hull> met = near.stream().filter(solid -> solid.meets(piece)).toList();
        if (met.isEmpty()) {
            return Optional.of(piece);
        }
        // where a solid ends, as near the middle as there is such a place, so that little is left each time
        int best = longest;
        double at = (piece.least()[longest] + piece.most()[longest]) / 2;
        double off = Double.MAX_VALUE;
        for (int way = 0; way < 3; way++) {
            final double middle = (piece.least()[way] + piece.most()[way]) / 2;
            for (final Hull solid : met) {
                for (final double end : new double[] {solid.least()[way], solid.most()[way]}) {
                    final double far = Math.abs(end - middle) / size(piece, way);
                    if (far < off && end > piece.least()[way] + EDGE && end < piece.most()[way] - EDGE) {
                        best = way;
                        at = end;
                        off = far;
                    }
                }
            }
        }
        // and where every one of them goes right across, one being slantwise, at the middle of the longest way
        return cut(piece, best, at, met);
    }

    private Optional<Hull> cut(final Hull piece, final int way, final double at, final List<Hull> near) {
        final double[] most = piece.most().clone();
        final double[] least = piece.least().clone();
        most[way] = at;
        least[way] = at;
        return gap(new Hull(piece.least(), most), near).or(() -> gap(new Hull(least, piece.most()), near));
    }

    private double size(final Hull piece, final int way) {
        return piece.most()[way] - piece.least()[way];
    }
}
