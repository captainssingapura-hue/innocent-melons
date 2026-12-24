package melons.innocent.grounds.pieces;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.works.Opened;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * A piece with its neighbours round it, each cut from the same land right beside the last, so that they join as the
 * land does: none, the eight about it, or so many rings. Each is a piece by itself, with a frame of its own, and may
 * be shown by a technique of its own. All stand on one foot, so they make one block.
 *
 * @param middle the piece
 * @param rings  how many rings of neighbours are round it
 */
public record Siblings(Piece middle, int rings) {

    private static final double METRE = 100;

    /** Which of them one is: so many pieces across and along from the middle one, which is nothing and nothing. */
    public record At(int across, int along) {

        public boolean middle() {
            return across == 0 && along == 0;
        }
    }

    public Siblings {
        if (rings < 0) {
            throw new IllegalArgumentException("so many rings, or none: " + rings);
        }
    }

    /** Every one there would be, the middle one first and the nearest before the further. */
    private List<At> wanted() {
        final List<At> all = new ArrayList<>();
        for (int ring = 0; ring <= rings; ring++) {
            for (int along = -ring; along <= ring; along++) {
                for (int across = -ring; across <= ring; across++) {
                    if (Math.max(Math.abs(across), Math.abs(along)) == ring) {
                        all.add(new At(across, along));
                    }
                }
            }
        }
        return all;
    }

    /** Every one there is: those the land it is cut from reaches to. */
    public List<At> all() {
        return wanted().stream().filter(at -> middle.beside(at.across(), at.along()).isPresent()).toList();
    }

    /** How many are left out, the land they would be cut from not reaching so far. */
    public int missing() {
        return wanted().size() - all().size();
    }

    /** Where the middle of one is from the middle of the middle one, in centimetres. */
    public Vec3 stands(final At at) {
        return new Vec3(at.across() * middle.metres() * METRE, 0, at.along() * middle.metres() * METRE);
    }

    /** Whether one has nothing beside it that way: its cut side is then the group's own rim there. */
    public boolean rim(final At at, final int across, final int along) {
        return !all().contains(new At(at.across() + across, at.along() + along));
    }

    /** All of them worked out, on whatever threads there are: no card is asked. */
    public Map<At, Opened> opened() {
        final List<At> all = all();
        if (all.size() == 1) {
            return Map.of(all.getFirst(), middle.walk().opened());
        }
        final List<Cut> cuts = all.stream().map(at -> middle.beside(at.across(), at.along()).orElseThrow()).toList();
        final OptionalDouble foot = cuts.parallelStream().mapToDouble(middle::foot).min();
        final List<Opened> opened = cuts.parallelStream().map(cut -> middle.walk(cut, foot).opened()).toList();
        final Map<At, Opened> made = new LinkedHashMap<>();
        for (int one = 0; one < all.size(); one++) {
            made.put(all.get(one), opened.get(one));
        }
        return made;
    }
}
