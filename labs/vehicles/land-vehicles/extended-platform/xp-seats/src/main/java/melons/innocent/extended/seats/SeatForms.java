package melons.innocent.extended.seats;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.SeatParts;
import melons.innocent.vehiclelab.forms.Blocks;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;
import melons.innocent.vehiclelab.forms.Stuffed;

import java.util.ArrayList;
import java.util.List;

/**
 * The forms of what any seat has: the tracks it slides along, the pan on those, the back's frame, and a cushion of
 * foam on either.
 *
 * @param seat  its figures
 * @param walls how thick its sheet is
 */
record SeatForms(SeatLines seat, SeatWalls walls) {

    private static final int ROUND = 24;
    /** How far short of the cushion's front the pan ends, and how far in from its ends its runners are. */
    private static final double SHORT = 1;
    private static final double RUNNER = 3;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /** Two channels, open above, their undersides at {@code low}, along from {@code back} to {@code front}. */
    Mesh tracks(final SeatLines.Track track, final double low, final double back, final double front) {
        final double wall = walls.of(new SeatParts.SeatTrack());
        final double top = seat.sat().y() - track.under();
        final List<Mesh> all = new ArrayList<>();
        for (final int side : List.of(-1, 1)) {
            final double middle = middle() + side * track.half();
            final double half = track.wide() / 2;
            final double in = half - wall;
            all.add(new Blocks().upright(List.of(new Spot(middle - half, low), new Spot(middle + half, low),
                    new Spot(middle + half, top), new Spot(middle + in, top), new Spot(middle + in, low + wall),
                    new Spot(middle - in, low + wall), new Spot(middle - in, top), new Spot(middle - half, top)),
                    List.of(), back, front));
        }
        return new Blocks().joined(all);
    }

    /**
     * The sheet under the cushion, {@code half} out on either side and on for {@code behind} behind it, two runners
     * down from that, and a strip under each that slides on its track.
     */
    Mesh pan(final double half, final double behind, final SeatLines.Track track) {
        final double thick = walls.of(new SeatParts.SeatPan());
        final double front = seat.cushion().length() - SHORT;
        final double wide = track.wide();
        final double foot = seat.sat().y() - track.under();
        final double low = foot + thick;
        final Vec3 back = seat.cushioned(RUNNER - behind, -thick);
        final Vec3 end = seat.cushioned(front - RUNNER, -thick);
        final List<Spot> runner = List.of(new Spot(back.z(), low), new Spot(end.z(), low), new Spot(end.z(), end.y()),
                new Spot(back.z(), back.y()));
        final double off = track.half();
        return new Blocks().joined(List.of(
                new Plate(List.of(new Spot(-half, -behind), new Spot(half, -behind), new Spot(half, front),
                        new Spot(-half, front)), List.of(), seat.cushioned(0, -thick / 2), OUT, seat.way(), thick)
                        .mesh(),
                new Plate(runner, List.of(), new Vec3(middle() - off, 0, 0), AHEAD, UP, thick).mesh(),
                new Plate(runner, List.of(), new Vec3(middle() + off, 0, 0), AHEAD, UP, thick).mesh(),
                new Blocks().box(middle() - off - wide / 2, middle() - off + wide / 2, foot, low, back.z(), end.z()),
                new Blocks().box(middle() + off - wide / 2, middle() + off + wide / 2, foot, low, back.z(), end.z())));
    }

    /**
     * The sheet behind the back, narrower where the head is, and on either side of it what is drawn as {@code side},
     * up along the back and ahead of it, with {@code holes} in it.
     */
    Mesh frame(final List<Spot> side, final List<List<Spot>> holes) {
        final SeatLines.Back back = seat.back();
        final double thick = walls.of(new SeatParts.SeatBackFrame());
        final double half = back.wide() / 2;
        final double head = back.head() / 2;
        final List<Spot> drawn = new Outlines(ROUND).rounded(List.of(new Spot(-half, 0), new Spot(half, 0),
                new Spot(half, back.from()), new Spot(head, back.high()), new Spot(-head, back.high()),
                new Spot(-half, back.from())), 1.5);
        final List<Spot> cheek = side.stream().map(s -> s.v() == 0 ? new Spot(s.u(), -thick) : s).toList();
        final Vec3 off = OUT.times(half + thick / 2);
        final Vec3 foot = seat.leant(0, 0);
        return new Blocks().joined(List.of(
                new Plate(drawn, List.of(), seat.leant(0, -thick / 2), OUT, seat.up(), thick).mesh(),
                new Plate(cheek, holes, foot.plus(off), seat.up(), seat.ahead(), thick).mesh(),
                new Plate(cheek, holes, foot.minus(off), seat.up(), seat.ahead(), thick).mesh()));
    }

    /** Higher at its sides than between them, and round at its ends. */
    Mesh cushion() {
        final SeatLines.Cushion is = seat.cushion();
        final double half = is.wide() / 2;
        final List<Spot> right = List.of(new Spot(0, 1), new Spot(half - 13, 1.02), new Spot(half - 8, 1.12),
                new Spot(half - 2.4, 1.18), new Spot(half - 0.8, 1.06), new Spot(half, 0.76));
        final List<Spot> over = new ArrayList<>(right.reversed().stream().map(s -> new Spot(-s.u(), s.v())).toList());
        over.addAll(right.subList(1, right.size()));
        final List<Stuffed.Stop> all = over.stream().map(s -> {
            final double deep = s.v() * is.thick() / 2;
            return new Stuffed.Stop(seat.cushioned(is.length() / 2, deep).plus(OUT.times(s.u())),
                    is.length() / 2 - (s.v() < 1 ? 1.5 : 0), deep);
        }).toList();
        return new Stuffed(seat.way(), seat.way().cross(OUT), all).mesh();
    }

    /**
     * From {@code low} over the frame's foot: as wide there as that lets it, {@code wide} each way up to the shoulders,
     * narrow at its top.
     */
    Mesh back(final double low, final double wide) {
        final SeatLines.Back back = seat.back();
        final double foot = back.wide() / 2 - 0.6;
        final double head = back.head() / 2 + 1.5;
        final double deep = back.thick() / 2;
        final List<Stuffed.Stop> all = new ArrayList<>();
        stop(all, low, foot - 1, 0.7 * deep);
        stop(all, low + 3, foot, deep);
        stop(all, 15, foot, deep);
        stop(all, 20, wide - 0.2, deep);
        stop(all, back.from() - 19, wide, deep);
        stop(all, back.from() - 2, wide - 1.4, 0.92 * deep);
        stop(all, back.from() + 7, head + 3, 0.86 * deep);
        stop(all, back.from() + 14, head + 0.5, 0.92 * deep);
        stop(all, back.high() - 1, head, 0.88 * deep);
        stop(all, back.high() + 1.5, head - 1.5, 0.6 * deep);
        return new Stuffed(OUT, seat.ahead(), all).mesh();
    }

    private void stop(final List<Stuffed.Stop> all, final double up, final double wide, final double deep) {
        all.add(new Stuffed.Stop(seat.leant(up, deep), wide, deep));
    }

    private double middle() {
        return seat.hip().x();
    }
}
