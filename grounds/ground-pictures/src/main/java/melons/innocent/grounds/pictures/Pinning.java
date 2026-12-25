package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds where a picture lies on the ground from lines known there, with nothing picked by hand: of every place and
 * size the lines could be laid on the picture at, the one that puts most of them on snow. First coarsely, a point
 * taken as square and every sixth place tried; then finely round the best, each way's size by itself.
 *
 * @param laid  the picture, its snow found
 * @param lines the lines known on the ground
 */
public record Pinning(Laid laid, List<Traced> lines) {

    /** Sizes tried, in metres a point: from the least by so much a time, up to where the lines would be too small. */
    private static final double LEAST = 0.4;
    private static final double GROWS = 1.06;
    /** The lines are taken to reach over a third of the picture's lesser side at least. */
    private static final double REACHING = 3;
    private static final int PLACES = 6;

    /** A pin and how much of the lines it puts on snow, of one. */
    public record Pinned(Pin pin, double share) {
    }

    /** The best there is. */
    public Pinned pinned() {
        final List<Traced.Along> few = spots(60);
        final double reach = reach(few);
        final double most = reach * REACHING / Math.min(laid.picture().wide(), laid.picture().high());
        Pinned best = new Pinned(new Pin(0, 0, 1, 1), -1);
        for (double metres = LEAST; metres <= most; metres *= GROWS) {
            for (int across = 0; across < laid.picture().wide(); across += PLACES) {
                for (int down = 0; down < laid.picture().high(); down += PLACES) {
                    best = better(best, new Pin(across, down, metres, metres), few);
                }
            }
        }
        return refined(refined(best, spots(30), 1, 0.01), spots(10), 0.25, 0.0025);
    }

    private Pinned refined(final Pinned from, final List<Traced.Along> spots, final double place,
                           final double size) {
        final Pin was = from.pin();
        Pinned best = new Pinned(was, laid.share(was, spots));
        for (int across = -PLACES; across <= PLACES; across++) {
            for (int down = -PLACES; down <= PLACES; down++) {
                for (int wider = -PLACES; wider <= PLACES; wider++) {
                    for (int taller = -PLACES; taller <= PLACES; taller++) {
                        best = better(best, new Pin(was.across() + across * place, was.down() + down * place,
                                was.metresAcross() * (1 + wider * size), was.metresDown() * (1 + taller * size)),
                                spots);
                    }
                }
            }
        }
        return best;
    }

    private Pinned better(final Pinned best, final Pin pin, final List<Traced.Along> spots) {
        final double share = laid.share(pin, spots);
        return share > best.share() ? new Pinned(pin, share) : best;
    }

    private List<Traced.Along> spots(final double apart) {
        final List<Traced.Along> spots = new ArrayList<>();
        lines.forEach(line -> spots.addAll(line.every(apart)));
        return spots;
    }

    /** How far the lines reach, the greater of east to west and north to south, in metres. */
    private double reach(final List<Traced.Along> spots) {
        final double east = spots.stream().mapToDouble(Traced.Along::east).max().orElse(1) - spots.stream()
                .mapToDouble(Traced.Along::east).min().orElse(0);
        final double north = spots.stream().mapToDouble(Traced.Along::north).max().orElse(1) - spots.stream()
                .mapToDouble(Traced.Along::north).min().orElse(0);
        return Math.max(east, north);
    }
}
