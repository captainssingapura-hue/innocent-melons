package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A sign beside a road telling the way with arrows: a board on two posts, facing the traffic it is for, white arrows
 * raised on its face. On the map, in centimetres.
 *
 * @param x       how far east the middle of its foot is
 * @param z       how far north
 * @param up      how high the road beside it is
 * @param heading which way the traffic it faces goes, in degrees as a road heads
 * @param fast    whether it is for a fast road, and green; else blue
 * @param wide    how wide its board is
 * @param high    how high
 * @param arrows  what it shows
 */
public record Sign(double x, double z, double up, double heading, boolean fast, double wide, double high,
                   List<Arrow> arrows) implements Scalar {

    /** How high over the road its board's foot is. */
    public static final double FOOT = 220;
    /** How thick its board is, and its posts. */
    private static final double THICK = 6;
    public static final double POST = 10;
    /** How far its arrows stand off its face. */
    private static final double RAISED = 1.5;
    /** How far into the ground its posts go. */
    private static final double SUNK = 50;
    /** Where its posts are across its board, as a share of how wide it is either side of its middle. */
    private static final double POSTS = 0.6;
    /** How wide an arrow's shaft is, and its head, and how long its head. */
    private static final double SHAFT = 22;
    private static final double HEAD = 60;
    private static final double POINT = 50;

    /**
     * An arrow on a sign.
     *
     * @param across where its foot is across the board, from its middle, right as more
     * @param above  how far over the board's foot
     * @param turned which way it points, in degrees round from straight up, right as more
     * @param length how long it is
     */
    public record Arrow(double across, double above, double turned, double length) implements Scalar {
    }

    public Sign {
        arrows = List.copyOf(arrows);
    }

    /** Where its posts stand, on the map: how far east and north each is. */
    public List<double[]> posts() {
        return List.of(place(-POSTS * wide / 2, -THICK - POST / 2), place(POSTS * wide / 2, -THICK - POST / 2));
    }

    /** How low its posts go: into the ground, whether the road beside it is on the ground or over it. */
    public double low() {
        return Math.min(0, up) - SUNK;
    }

    /** How high its board's top is. */
    public double top() {
        return up + FOOT + high;
    }

    /** Where on the map either end of its board is, over the ground. */
    List<double[]> ends() {
        return List.of(place(-wide / 2, -THICK / 2), place(wide / 2, -THICK / 2));
    }

    /** It drawn: its board on {@code board}, its arrows on {@code paint}, its posts on {@code metal}. */
    void on(final Drawing board, final Drawing paint, final Drawing metal) {
        final double[] toward = place(0, 1);
        final Sheet.Point front = new Sheet.Point(toward[0] - x, 0, toward[1] - z);
        box(board, -wide / 2, wide / 2, -THICK, 0, FOOT, FOOT + high);
        for (final double[] post : List.of(new double[] {-POSTS * wide / 2}, new double[] {POSTS * wide / 2})) {
            box(metal, post[0] - POST / 2, post[0] + POST / 2, -THICK - POST, -THICK, low() - up, FOOT + high);
        }
        for (final Arrow arrow : arrows) {
            arrowed(paint, arrow, front);
        }
    }

    /** A box from {@code left} to {@code right} across, {@code behind} to {@code before} toward the traffic. */
    private void box(final Drawing drawing, final double left, final double right, final double behind,
                     final double before, final double low, final double top) {
        final double[][] round = {{left, before}, {right, before}, {right, behind}, {left, behind}};
        final double[] centre = place((left + right) / 2, (behind + before) / 2);
        for (int k = 0; k < round.length; k++) {
            final double[] one = round[k];
            final double[] next = round[(k + 1) % round.length];
            final double[] middle = place((one[0] + next[0]) / 2, (one[1] + next[1]) / 2);
            drawing.sheet().face(point(drawing, one[0], one[1], low), point(drawing, next[0], next[1], low),
                    point(drawing, next[0], next[1], top), point(drawing, one[0], one[1], top), new Sheet.Point(
                            middle[0] - centre[0], 0, middle[1] - centre[1]));
        }
        for (final double level : new double[] {low, top}) {
            drawing.sheet().face(point(drawing, left, before, level), point(drawing, right, before, level),
                    point(drawing, right, behind, level), point(drawing, left, behind, level), new Sheet.Point(0,
                            level == top ? 1 : -1, 0));
        }
    }

    /** One of its arrows, a shaft and a head, a little before its face. */
    private void arrowed(final Drawing paint, final Arrow arrow, final Sheet.Point front) {
        final double along = Math.toRadians(arrow.turned());
        final double au = StrictMath.sin(along);
        final double av = StrictMath.cos(along);
        final double shaft = arrow.length() - POINT;
        final double[] foot = {arrow.across(), FOOT + arrow.above()};
        final double[] neck = {foot[0] + au * shaft, foot[1] + av * shaft};
        final double[] tip = {foot[0] + au * arrow.length(), foot[1] + av * arrow.length()};
        paint.sheet().face(face(paint, foot, av, -au, -SHAFT / 2), face(paint, foot, av, -au, SHAFT / 2),
                face(paint, neck, av, -au, SHAFT / 2), face(paint, neck, av, -au, -SHAFT / 2), front);
        paint.sheet().face(face(paint, neck, av, -au, -HEAD / 2), face(paint, neck, av, -au, HEAD / 2),
                face(paint, tip, av, -au, 0), face(paint, tip, av, -au, 0), front);
    }

    /** A place on its face: {@code side} out from {@code at} across the arrow, which way is {@code (su, sv)}. */
    private Sheet.Point face(final Drawing paint, final double[] at, final double su, final double sv,
                             final double side) {
        return point(paint, at[0] + su * side, RAISED, at[1] + sv * side);
    }

    /** A place by it, so far across its board, toward the traffic, and up from the road, in the tile's frame. */
    private Sheet.Point point(final Drawing drawing, final double across, final double toward, final double over) {
        final double[] at = place(across, toward);
        return drawing.at(at[0], up + over, at[1]);
    }

    /** Where on the map a place is, so far across its board, right as more, and toward the traffic. */
    private double[] place(final double across, final double toward) {
        final double way = Math.toRadians(heading);
        final double ahead = -toward;
        return new double[] {x + across * StrictMath.cos(way) + ahead * StrictMath.sin(way),
            z - across * StrictMath.sin(way) + ahead * StrictMath.cos(way)};
    }
}
