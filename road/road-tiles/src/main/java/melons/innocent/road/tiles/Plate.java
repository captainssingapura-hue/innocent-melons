package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Opening;
import melons.innocent.road.design.Outline;
import melons.innocent.road.design.Sweep;

import java.util.ArrayList;
import java.util.List;

/**
 * A junction's ground as it is built: paved all over, level, as high as its roads where they come to it.
 *
 * @param area    the junction, laid out
 * @param outline the edge round it
 * @param box     what is round that on the map
 */
public record Plate(Area area, Outline outline, Stretch.Box box) implements Scalar {

    /** How far past its edges it is still stood on, so that nothing falls between it and a road; in centimetres. */
    private static final double PAST = 3;
    /** How far into the ground its sides go. */
    private static final double SUNK = 30;
    /** How wide the line is that traffic stops at, and how far before the junction; how far it lies over the road. */
    private static final double WIDE = 30;
    private static final double BEFORE = 60;
    private static final double OVER = 0.6;

    Plate(final Area area) {
        this(area, area.outline());
    }

    private Plate(final Area area, final Outline outline) {
        this(area, outline, new Round(outline).box());
    }

    /** What is round an edge. */
    private record Round(Outline outline) {

        Stretch.Box box() {
            return new Stretch.Box(outline.points().stream().mapToDouble(Sweep.Spot::x).min().orElseThrow(),
                    outline.points().stream().mapToDouble(Sweep.Spot::z).min().orElseThrow(),
                    outline.points().stream().mapToDouble(Sweep.Spot::x).max().orElseThrow(),
                    outline.points().stream().mapToDouble(Sweep.Spot::z).max().orElseThrow());
        }
    }

    /** How high its surface is. */
    public double up() {
        return area.junction().up() + Roads.PAVED;
    }

    /** How high it is at a place on the map; not a number, where it is not. */
    public double top(final double x, final double z) {
        return box.from(x, z) > PAST || outline.within(x, z) < -PAST ? Double.NaN : up();
    }

    /** How low it goes: into the ground it stands on, or what carries it. */
    public double low() {
        return Math.min(0, area.junction().up()) - SUNK;
    }

    /** Its surface and its sides drawn, and the line before it across every lane that comes in. */
    void on(final Sheet surface, final Sheet sides, final Sheet lines, final Key tile) {
        for (final Sweep.Spot[] corners : new Triangles(outline).all()) {
            surface.fan(List.of(point(tile, corners[0], up()), point(tile, corners[1], up()), point(tile, corners[2],
                    up())), new Sheet.Point(0, 1, 0));
        }
        final List<Sweep.Spot> round = outline.points();
        for (int k = 0; k < round.size(); k++) {
            final Sweep.Spot one = round.get(k);
            final Sweep.Spot next = round.get((k + 1) % round.size());
            // going round with the clock, what is outside is on the left
            sides.face(point(tile, one, low()), point(tile, next, low()), point(tile, next, up()), point(tile, one,
                    up()), new Sheet.Point(one.z() - next.z(), 0, next.x() - one.x()));
        }
        area.openings().forEach(opening -> stopped(opening, lines, tile));
    }

    private void stopped(final Opening opening, final Sheet lines, final Key tile) {
        final List<Opening.Lane> in = opening.lanes().stream().filter(Opening.Lane::in).toList();
        if (in.isEmpty()) {
            return;
        }
        final double left = in.stream().mapToDouble(lane -> lane.across() - lane.wide() / 2).min().orElseThrow();
        final double right = in.stream().mapToDouble(lane -> lane.across() + lane.wide() / 2).max().orElseThrow();
        final List<Sheet.Point> corners = new ArrayList<>();
        for (final double[] at : new double[][] {{left, BEFORE}, {right, BEFORE}, {right, BEFORE + WIDE}, {left, BEFORE
                + WIDE}}) {
            final Sweep.Spot across = opening.at(at[0]);
            corners.add(new Sheet.Point(across.x() + at[1] * opening.way().x() - tile.x(), up() + OVER, across.z()
                    + at[1] * opening.way().z() - tile.z()));
        }
        lines.fan(corners, new Sheet.Point(0, 1, 0));
    }

    private Sheet.Point point(final Key tile, final Sweep.Spot spot, final double up) {
        return new Sheet.Point(spot.x() - tile.x(), up, spot.z() - tile.z());
    }
}
