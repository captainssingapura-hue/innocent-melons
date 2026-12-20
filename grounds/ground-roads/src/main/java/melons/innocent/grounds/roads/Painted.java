package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Sheets;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The lines painted along a part of a section, as its specification has them. Strokes are counted from where the
 * section begins, so that they go on over a join between two parts of it.
 *
 * @param top    the pavement's top
 * @param lanes  its lanes
 * @param marks  the lines
 * @param begins how far along the section the part begins, in centimetres
 */
record Painted(Strip top, Lanes lanes, Marks marks, double begins) {

    /** How far over the pavement paint is drawn, so that the two are not in one plane. */
    private static final double THICK = 1;
    /** A line is no further than this over the pavement that it is on, or under it. */
    private static final double NEAR = 50;

    /** Them all, a sheet to each colour there is. */
    List<Sheet> sheets() {
        final Map<Mark.Paint, List<Flat>> lines = new EnumMap<>(Mark.Paint.class);
        final double last = lanes.line(lanes.count());
        marks.left().ifPresent(mark -> painted(mark, lanes.line(0), lines));
        marks.right().ifPresent(mark -> painted(mark, last - mark.wide(), lines));
        for (int lane = 1; lane < lanes.count(); lane++) {
            final double middle = lanes.line(lane);
            marks.between().ifPresent(mark -> painted(mark, middle - mark.wide() / 2, lines));
        }
        return lines.entrySet().stream().map(one -> new Sheets().of(laid(one.getValue()), cover(one.getKey())))
                .toList();
    }

    private void painted(final Mark mark, final double in, final Map<Mark.Paint, List<Flat>> lines) {
        final Strip line = from(in, mark.wide());
        lines.computeIfAbsent(mark.paint(), none -> new ArrayList<>()).addAll(mark.broken() ? broken(line, mark) : line
                .flats());
    }

    private Cover cover(final Mark.Paint paint) {
        return switch (paint) {
            case WHITE -> new Cover(new Materials.RoadPaint());
            // road paint is white whatever it is told; render is as matt, and is the colour it is told
            case YELLOW -> new Cover(new Materials.Render(), 0.95, 0.68, 0.10, false);
        };
    }

    /** A line from so far in from the left edge, so wide. */
    private Strip from(final double in, final double wide) {
        return top.leftward(-in - wide, -in);
    }

    /**
     * As much over the pavement everywhere as paint is thick: cut where the pavement's own flat pieces meet. Where the
     * road winds over itself a line is over or under other turns of it as well, and is laid on none but its own.
     */
    private List<Flat> laid(final List<Flat> lines) {
        final List<Flat> pavement = top.flats();
        final List<Bounds> boxes = pavement.stream().map(Flat::round).toList();
        final List<Flat> laid = new ArrayList<>();
        for (final Flat line : lines) {
            final Bounds box = line.round();
            final Spot more = new Spot(0, NEAR, 0);
            final Bounds near = new Bounds(box.least().minus(more), box.most().plus(more));
            for (int k = 0; k < pavement.size(); k++) {
                if (boxes.get(k).overlaps(near)) {
                    pavement.get(k).under(line).ifPresent(on -> laid.add(on.from(new Spot(0, -THICK, 0))));
                }
            }
        }
        return laid;
    }

    private List<Flat> broken(final Strip line, final Mark mark) {
        final List<Flat> strokes = new ArrayList<>();
        final double length = line.along().getLast();
        final double every = mark.stroke() + mark.gap();
        for (double s = -(begins % every); s < length; s += every) {
            final double from = Math.max(0, s);
            final double to = Math.min(length, s + mark.stroke());
            if (to > from + THICK) {
                strokes.addAll(line.part(from, to).flats());
            }
        }
        return strokes;
    }
}
