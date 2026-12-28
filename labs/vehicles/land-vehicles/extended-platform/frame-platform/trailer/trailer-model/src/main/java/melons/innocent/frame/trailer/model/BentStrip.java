package melons.innocent.frame.trailer.model;

import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The drawing of a strip of plate from its edge, bent at each corner of the line one face of it follows.
 *
 * @param line  that line
 * @param thick how thick it is, to the left of the line as that goes on; to the right if less than nought
 */
record BentStrip(List<Spot> line, double thick) {

    BentStrip {
        line = List.copyOf(line);
        if (line.size() < 2 || thick == 0) {
            throw new IllegalArgumentException("a strip some way long, and some thickness");
        }
    }

    /** Its outline, round. */
    List<Spot> outline() {
        final List<Spot> round = new ArrayList<>(line);
        round.addAll(other().reversed());
        return round;
    }

    /** The line its other face follows, as many corners to it, each where the faces either side of it meet. */
    List<Spot> other() {
        final List<Spot> other = new ArrayList<>();
        for (int k = 0; k < line.size(); k++) {
            final Spot before = left(Math.max(k - 1, 0));
            final Spot after = left(Math.min(k, line.size() - 2));
            final double out = thick / (1 + before.u() * after.u() + before.v() * after.v());
            other.add(new Spot(line.get(k).u() + out * (before.u() + after.u()),
                    line.get(k).v() + out * (before.v() + after.v())));
        }
        return other;
    }

    /** The way to the left of the piece from the corner {@code k} on, one long. */
    private Spot left(final int k) {
        final Spot way = line.get(k).to(line.get(k + 1));
        final double length = Math.hypot(way.u(), way.v());
        return new Spot(-way.v() / length, way.u() / length);
    }
}
