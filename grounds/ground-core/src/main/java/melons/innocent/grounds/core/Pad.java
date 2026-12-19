package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Comparator;
import java.util.List;

/**
 * A pit dug in a land for something to stand in: a level floor so far each side of a spot, across and along, and from
 * each edge of it a side that leans outward, up to where it comes out of the land. All that is over floor and sides is
 * gone; where the land is lower than that already it is as it was. It is the same shape whoever asks.
 *
 * @param across where its middle is
 * @param along  where its middle is
 * @param wide   how far its floor goes each side of that, across
 * @param deep   how far its floor goes each side of that, along
 * @param level  how high its floor is
 * @param rise   how much its sides go up for as much as they go out
 * @param out    how far beyond its floor it goes at most; its sides are out of the land by then
 */
public record Pad(double across, double along, double wide, double deep, double level, double rise,
                  double out) implements Scalar {

    public Pad {
        if (!(wide > 0 && deep > 0 && rise > 0 && out >= 0)) {
            throw new IllegalArgumentException("a pit has a floor, and sides that go up and out");
        }
    }

    /** Whether a spot is over its floor or its sides. */
    public boolean holds(final double x, final double z) {
        return Math.abs(x - across) <= wide + out && Math.abs(z - along) <= deep + out;
    }

    /** Whether any of it is over or under {@code box}. */
    public boolean over(final Bounds box) {
        return box.least().across() <= across + wide + out && box.most().across() >= across - wide - out && box.least()
                .along() <= along + deep + out && box.most().along() >= along - deep - out;
    }

    /** How high nothing is left over at a spot: its floor or its side there; no end of height, beyond it. */
    public double high(final double x, final double z) {
        return holds(x, z) ? level + rise * Math.max(0, Math.max(Math.abs(x - across) - wide, Math.abs(z - along)
                - deep)) : Double.POSITIVE_INFINITY;
    }

    /** The same pit from {@code corner}. */
    Pad from(final Spot corner) {
        return new Pad(across - corner.across(), along - corner.along(), wide, deep, level - corner.up(), rise, out);
    }

    /** Its floor and its four sides. At any spot it is as high as the highest of them. */
    List<Plane> faces() {
        return List.of(new Plane(0, 0, level), new Plane(rise, 0, level - rise * (across + wide)), new Plane(-rise, 0,
                level + rise * (across - wide)), new Plane(0, rise, level - rise * (along + deep)), new Plane(0, -rise,
                        level + rise * (along - deep)));
    }

    /** The one of its faces that is nearest a spot in it, straight. */
    Plane nearest(final Spot spot) {
        return faces().stream().min(Comparator.comparingDouble(face -> face.over(spot))).orElseThrow();
    }
}
