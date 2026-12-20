package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A piece of something solid between two faces, whichever way they look: one stave of a barrel.
 *
 * @param one   the corners of the one, in order round it
 * @param other those of the other, corner for corner
 */
public record Stave(List<Spot> one, List<Spot> other) implements Faced {

    public Stave {
        one = List.copyOf(one);
        other = List.copyOf(other);
        if (one.size() != other.size()) {
            throw new IllegalArgumentException("two faces of as many corners: " + one + ", " + other);
        }
    }

    @Override
    public List<List<Spot>> faces() {
        final List<List<Spot>> faces = new ArrayList<>(List.of(one, other));
        for (int corner = 0; corner < one.size(); corner++) {
            final int next = (corner + 1) % one.size();
            faces.add(List.of(one.get(corner), one.get(next), other.get(next), other.get(corner)));
        }
        return faces;
    }
}
