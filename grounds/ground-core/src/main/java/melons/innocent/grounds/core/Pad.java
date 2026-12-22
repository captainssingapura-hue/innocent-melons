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
 * gone; where the land is lower than that already it is as it was. It is the same shape whoever asks. It faces as it is
 * told, its wide across its own frame and its deep along it, so it may lie turned any way on the land.
 *
 * @param across where its middle is
 * @param along  where its middle is
 * @param wide   how far its floor goes each side of that, across
 * @param deep   how far its floor goes each side of that, along
 * @param level  how high its floor is
 * @param rise   how much its sides go up for as much as they go out
 * @param out    how far beyond its floor it goes at most; its sides are out of the land by then
 * @param facing which way its own frame faces on the land
 */
public record Pad(double across, double along, double wide, double deep, double level, double rise, double out,
                  Facing facing) implements Dug {

    public Pad {
        if (!(wide > 0 && deep > 0 && rise > 0 && out >= 0)) {
            throw new IllegalArgumentException("a pit has a floor, and sides that go up and out");
        }
    }

    /** Facing as everything is made: its wide across the land and its deep along it. */
    public Pad(final double across, final double along, final double wide, final double deep, final double level,
               final double rise, final double out) {
        this(across, along, wide, deep, level, rise, out, new Facing());
    }

    /** A spot of the land, across and along, as it lies from its middle in its own frame. */
    private Spot own(final double x, final double z) {
        return facing.inward(new Spot(x - across, 0, z - along));
    }

    @Override
    public boolean holds(final double x, final double z) {
        final Spot own = own(x, z);
        return Math.abs(own.across()) <= wide + out && Math.abs(own.along()) <= deep + out;
    }

    @Override
    public Bounds round() {
        final List<Spot> edge = round(out);
        return new Bounds(new Spot(edge.stream().mapToDouble(Spot::across).min().orElseThrow(), level, edge.stream()
                .mapToDouble(Spot::along).min().orElseThrow()), new Spot(edge.stream().mapToDouble(Spot::across).max()
                        .orElseThrow(), level + rise * out, edge.stream().mapToDouble(Spot::along).max().orElseThrow()));
    }

    @Override
    public double high(final double x, final double z) {
        final Spot own = own(x, z);
        return holds(x, z) ? level + rise * Math.max(0, Math.max(Math.abs(own.across()) - wide, Math.abs(own.along())
                - deep)) : Double.POSITIVE_INFINITY;
    }

    @Override
    public Pad from(final Spot corner) {
        return new Pad(across - corner.across(), along - corner.along(), wide, deep, level - corner.up(), rise, out,
                facing);
    }

    /** Its floor and its four sides, to its right and left, before and behind. At any spot it is the highest. */
    private List<Plane> faces() {
        return List.of(new Plane(0, 0, level), side(facing.right(), wide), side(facing.right().back(), wide), side(
                facing, deep), side(facing.back(), deep));
    }

    /** The side that leans up toward {@code toward}, from its floor's edge so far that way from its middle. */
    private Plane side(final Facing toward, final double far) {
        return new Plane(rise * toward.across(), rise * toward.along(), level - rise * (toward.across() * across
                + toward.along() * along + far));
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

    /** Its four corners so far beyond its floor, on the land, going round as the land's own are. */
    private List<Spot> round(final double beyond) {
        final double x = wide + beyond;
        final double z = deep + beyond;
        final double up = level + rise * beyond;
        return List.of(corner(-x, up, -z), corner(x, up, -z), corner(x, up, z), corner(-x, up, z));
    }

    private Spot corner(final double x, final double up, final double z) {
        final Spot turned = facing.outward(new Spot(x, up, z));
        return new Spot(across + turned.across(), up, along + turned.along());
    }
}
