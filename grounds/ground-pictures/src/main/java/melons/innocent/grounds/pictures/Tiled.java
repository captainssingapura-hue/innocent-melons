package melons.innocent.grounds.pictures;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An area on the ground as square tiles of a grid fixed to it: a tile is named by how many tiles east and north of
 * the grid's own corner it is, the corner being where east and north are nothing.
 *
 * @param side  how long a tile's side is, in metres
 * @param tiles the tiles, each east then north
 */
public record Tiled(double side, Set<List<Integer>> tiles) {

    public Tiled {
        tiles = Set.copyOf(tiles);
    }

    /** How much ground it takes, in square metres. */
    public double squareMetres() {
        return tiles.size() * side * side;
    }

    /** The largest part of it whose tiles all share a side with another of the part. */
    public Tiled largest() {
        final Set<List<Integer>> left = new HashSet<>(tiles);
        Set<List<Integer>> largest = Set.of();
        while (!left.isEmpty()) {
            final Set<List<Integer>> part = new HashSet<>();
            final Deque<List<Integer>> going = new ArrayDeque<>(List.of(left.iterator().next()));
            while (!going.isEmpty()) {
                final List<Integer> at = going.removeFirst();
                if (left.remove(at)) {
                    part.add(at);
                    going.add(List.of(at.get(0) + 1, at.get(1)));
                    going.add(List.of(at.get(0) - 1, at.get(1)));
                    going.add(List.of(at.get(0), at.get(1) + 1));
                    going.add(List.of(at.get(0), at.get(1) - 1));
                }
            }
            largest = part.size() > largest.size() ? part : largest;
        }
        return new Tiled(side, largest);
    }

    /**
     * Its largest part with no hollow left in it: where tiles go all round something that is not of it, a building
     * say, the fewest tiles in a straight line between the hollow and the outside are given up, so that one edge goes
     * round the part and round what it leaves out alike.
     */
    public Tiled opened() {
        final Set<List<Integer>> part = new HashSet<>(largest().tiles());
        for (int tried = 0; tried < 64 && !part.isEmpty(); tried++) {
            final int west = part.stream().mapToInt(tile -> tile.get(0)).min().orElse(0) - 1;
            final int east = part.stream().mapToInt(tile -> tile.get(0)).max().orElse(0) + 1;
            final int south = part.stream().mapToInt(tile -> tile.get(1)).min().orElse(0) - 1;
            final int north = part.stream().mapToInt(tile -> tile.get(1)).max().orElse(0) + 1;
            final Set<List<Integer>> outside = new HashSet<>();
            final Deque<List<Integer>> going = new ArrayDeque<>(List.of(List.of(west, south)));
            while (!going.isEmpty()) {
                final List<Integer> at = going.removeFirst();
                if (at.get(0) >= west && at.get(0) <= east && at.get(1) >= south && at.get(1) <= north
                        && !part.contains(at) && outside.add(at)) {
                    going.add(List.of(at.get(0) + 1, at.get(1)));
                    going.add(List.of(at.get(0) - 1, at.get(1)));
                    going.add(List.of(at.get(0), at.get(1) + 1));
                    going.add(List.of(at.get(0), at.get(1) - 1));
                }
            }
            List<List<Integer>> fewest = null;
            for (int x = west; x <= east && fewest == null; x++) {
                for (int y = south; y <= north && fewest == null; y++) {
                    if (!part.contains(List.of(x, y)) && !outside.contains(List.of(x, y))) {
                        fewest = way(part, outside, x, y);
                    }
                }
            }
            if (fewest == null) {
                break;
            }
            fewest.forEach(part::remove);
        }
        return new Tiled(side, part).largest();
    }

    /** The fewest tiles in a straight line from a hollow's place to the outside, of the four ways there are. */
    private List<List<Integer>> way(final Set<List<Integer>> part, final Set<List<Integer>> outside, final int x,
                                    final int y) {
        List<List<Integer>> fewest = null;
        for (final int[] step : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            final List<List<Integer>> crossed = new ArrayList<>();
            List<Integer> at = List.of(x + step[0], y + step[1]);
            while (!outside.contains(at) && crossed.size() < 4_096) {
                if (part.contains(at)) {
                    crossed.add(at);
                }
                at = List.of(at.get(0) + step[0], at.get(1) + step[1]);
            }
            fewest = fewest == null || crossed.size() < fewest.size() ? crossed : fewest;
        }
        return fewest;
    }

    /**
     * Its outer edge going round, each corner so far east and north, in metres: of its largest part opened, so what a
     * hollow held is outside the edge, and corners along a straight side left out. Nothing, if it has no tile.
     */
    public List<double[]> outline() {
        final Set<List<Integer>> part = opened().tiles();
        // each side of a tile that no tile of the part is beyond, gone along with the part on its right
        final Map<List<Integer>, List<List<Integer>>> onward = new HashMap<>();
        for (final List<Integer> tile : part) {
            final int east = tile.get(0);
            final int north = tile.get(1);
            edge(onward, part, east, north + 1, east + 1, north + 1, List.of(east, north + 1));
            edge(onward, part, east + 1, north + 1, east + 1, north, List.of(east + 1, north));
            edge(onward, part, east + 1, north, east, north, List.of(east, north - 1));
            edge(onward, part, east, north, east, north + 1, List.of(east - 1, north));
        }
        List<List<Integer>> longest = List.of();
        while (!onward.isEmpty()) {
            final List<List<Integer>> loop = new ArrayList<>();
            final List<Integer> begun = onward.keySet().iterator().next();
            List<Integer> at = begun;
            do {
                loop.add(at);
                final List<List<Integer>> next = onward.get(at);
                final List<Integer> to = next.removeLast();
                if (next.isEmpty()) {
                    onward.remove(at);
                }
                at = to;
            } while (!at.equals(begun) && onward.containsKey(at));
            longest = loop.size() > longest.size() ? loop : longest;
        }
        final List<double[]> outline = new ArrayList<>();
        for (int at = 0; at < longest.size(); at++) {
            final List<Integer> before = longest.get(Math.floorMod(at - 1, longest.size()));
            final List<Integer> here = longest.get(at);
            final List<Integer> after = longest.get((at + 1) % longest.size());
            final boolean straight = (here.get(0) - before.get(0)) * (after.get(1) - here.get(1)) == (here.get(1)
                    - before.get(1)) * (after.get(0) - here.get(0));
            if (!straight) {
                outline.add(new double[] {here.get(0) * side, here.get(1) * side});
            }
        }
        return outline;
    }

    private void edge(final Map<List<Integer>, List<List<Integer>>> onward, final Set<List<Integer>> part,
                      final int fromEast, final int fromNorth, final int toEast, final int toNorth,
                      final List<Integer> beyond) {
        if (!part.contains(beyond)) {
            onward.computeIfAbsent(List.of(fromEast, fromNorth), corner -> new ArrayList<>()).add(List.of(toEast,
                    toNorth));
        }
    }
}
