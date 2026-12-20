package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;

import java.util.ArrayList;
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
                  double out) implements Dug {

    public Pad {
        if (!(wide > 0 && deep > 0 && rise > 0 && out >= 0)) {
            throw new IllegalArgumentException("a pit has a floor, and sides that go up and out");
        }
    }

    @Override
    public boolean holds(final double x, final double z) {
        return Math.abs(x - across) <= wide + out && Math.abs(z - along) <= deep + out;
    }

    @Override
    public Bounds round() {
        return new Bounds(new Spot(across - wide - out, level, along - deep - out), new Spot(across + wide + out, level
                + rise * out, along + deep + out));
    }

    @Override
    public double high(final double x, final double z) {
        return holds(x, z) ? level + rise * Math.max(0, Math.max(Math.abs(x - across) - wide, Math.abs(z - along)
                - deep)) : Double.POSITIVE_INFINITY;
    }

    @Override
    public Pad from(final Spot corner) {
        return new Pad(across - corner.across(), along - corner.along(), wide, deep, level - corner.up(), rise, out);
    }

    /** Its floor and its four sides. At any spot it is as high as the highest of them. */
    private List<Plane> faces() {
        return List.of(new Plane(0, 0, level), new Plane(rise, 0, level - rise * (across + wide)), new Plane(-rise, 0,
                level + rise * (across - wide)), new Plane(0, rise, level - rise * (along + deep)), new Plane(0, -rise,
                        level + rise * (along - deep)));
    }

    @Override
    public Spot facing(final double x, final double z) {
        return faces().stream().max(Comparator.comparingDouble(face -> face.high(x, z))).orElseThrow().facing();
    }

    @Override
    public Form.Off off(final Spot spot) {
        final Plane nearest = faces().stream().min(Comparator.comparingDouble(face -> face.over(spot))).orElseThrow();
        return new Form.Off(nearest.over(spot), nearest.facing());
    }

    @Override
    public List<Flat> flats() {
        final List<Flat> flats = new ArrayList<>(List.of(new Flat(round(0))));
        if (out > 0) {
            final List<Spot> floor = round(0);
            final List<Spot> edge = round(out);
            for (int side = 0; side < 4; side++) {
                final int next = (side + 1) % 4;
                flats.add(new Flat(List.of(floor.get(side), edge.get(side), edge.get(next), floor.get(next))));
            }
        }
        return flats;
    }

    /** Its four corners so far beyond its floor. */
    private List<Spot> round(final double beyond) {
        final double x = wide + beyond;
        final double z = deep + beyond;
        final double up = level + rise * beyond;
        return List.of(new Spot(across - x, up, along - z), new Spot(across + x, up, along - z), new Spot(across + x,
                up, along + z), new Spot(across - x, up, along + z));
    }
}
