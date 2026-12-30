package com.example.fxsuite.vulkan.bench.film;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a film is seen from, one of the ready-made ways, and through what. A longer lens stands further off, for what
 * the film is of to be as large in it; as it was played, it is seen by the game's own camera, whatever the lens.
 *
 * @param angles from where
 * @param lens   through what
 * @param fills  how much of the picture's width what it is of fills: a share
 */
public record Aimed(Angles angles, Lens lens, double fills) implements Aim {

    /** How long a piece lasts where they change, at most and at least, in seconds. */
    private static final double LONGEST = 8;
    private static final double SHORTEST = 2.5;

    public Aimed {
        if (!(fills > 0)) {
            throw new IllegalArgumentException("what a film is of fills some of it: " + fills);
        }
    }

    @Override
    public Cuts cuts(final double seconds) {
        final List<Carrier> each = angles.carriers();
        final List<Cut> all = new ArrayList<>();
        // a short film has some of each
        final double lasts = each.size() == 1 ? Double.POSITIVE_INFINITY : Math.clamp(seconds / each.size(), SHORTEST,
                LONGEST);
        for (int piece = 0; piece == 0 || piece * lasts < seconds - lasts / 2; piece++) {
            all.add(new Cut(piece == 0 ? 0 : piece * lasts, each.get(piece % each.size()), lens, fills));
        }
        return new Cuts(all);
    }

    @Override
    public String toString() {
        return angles.toString();
    }
}
