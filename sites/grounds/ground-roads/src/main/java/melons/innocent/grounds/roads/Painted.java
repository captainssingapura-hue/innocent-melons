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
import java.util.stream.Stream;

/**
 * What is painted on a part of a section, as its specification has it: lines along it, and chequers across it that no
 * line goes over. Strokes are counted from where the
 * section begins, so that they go on over a join between two parts of it.
 *
 * @param pavement what they are painted on
 * @param lines    the lines
 * @param across   the chequers, and all of the pavement that they go across
 * @param begins   how far along the section the part begins, in centimetres
 */
record Painted(List<Flat> pavement, List<Ruling.Line> lines, List<Chequered> across, double begins) {

    /** How far over the pavement paint is drawn, so that the two are not in one plane. */
    private static final double THICK = 1;
    /** A line is no further than this over the pavement that it is on, or under it. */
    private static final double NEAR = 50;

    Painted {
        pavement = List.copyOf(pavement);
        lines = List.copyOf(lines);
        across = List.copyOf(across);
    }

    /** Those of a road whose lanes lie across it alike all the way. */
    Painted(final Strip top, final Lanes lanes, final Marks marks, final double begins) {
        this(top.flats(), new Ruling(marks).across(top, lanes), marks.across().stream().map(one -> new Chequered(top,
                one, begins, begins + top.along().getLast())).toList(), begins);
    }

    /** Them all, a sheet to each colour there is. */
    List<Sheet> sheets() {
        final Map<Mark.Paint, List<Flat>> painted = new EnumMap<>(Mark.Paint.class);
        lines.forEach(line -> painted.computeIfAbsent(line.mark().paint(), none -> new ArrayList<>()).addAll(strokes(
                line.where(), line.mark())));
        across.forEach(one -> painted.computeIfAbsent(Mark.Paint.WHITE, none -> new ArrayList<>()).addAll(one
                .squares()));
        return painted.entrySet().stream().map(one -> new Sheets().of(laid(one.getValue()), cover(one.getKey())))
                .toList();
    }

    private Cover cover(final Mark.Paint paint) {
        return switch (paint) {
            case WHITE -> new Cover(new Materials.RoadPaint());
            // road paint is white whatever it is told; render is as matt, and is the colour it is told
            case YELLOW -> new Cover(new Materials.Render(), 0.95, 0.68, 0.10, false);
        };
    }

    /**
     * As much over the pavement everywhere as paint is thick: cut where the pavement's own flat pieces meet. Where the
     * road winds over itself a line is over or under other turns of it as well, and is laid on none but its own.
     */
    private List<Flat> laid(final List<Flat> all) {
        final List<Bounds> boxes = pavement.stream().map(Flat::round).toList();
        final List<Flat> laid = new ArrayList<>();
        for (final Flat line : all) {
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

    /** From where along the part to where something is painted. */
    private record Stroke(double from, double to) {
    }

    /** What is painted of a line: all of it that is said to be, but where there are chequers. */
    private List<Flat> strokes(final Strip line, final Mark mark) {
        final double length = line.along().getLast();
        List<Stroke> strokes = mark.broken() ? broken(length, mark) : List.of(new Stroke(0, length));
        if (across.isEmpty() && !mark.broken()) {
            return line.flats();
        }
        for (final Chequered one : across) {
            final double from = one.along(one.said().at(), length);
            final double to = one.along(one.said().to(), length);
            strokes = strokes.stream().flatMap(stroke -> Stream.of(new Stroke(stroke.from(), Math.min(stroke.to(),
                    from)), new Stroke(Math.max(stroke.from(), to), stroke.to()))).toList();
        }
        return strokes.stream().filter(stroke -> stroke.to() > stroke.from() + THICK).flatMap(stroke -> line.part(
                stroke.from(), stroke.to()).flats().stream()).toList();
    }

    private List<Stroke> broken(final double length, final Mark mark) {
        final List<Stroke> strokes = new ArrayList<>();
        final double every = mark.stroke() + mark.gap();
        for (double s = -(begins % every); s < length; s += every) {
            strokes.add(new Stroke(Math.max(0, s), Math.min(length, s + mark.stroke())));
        }
        return strokes;
    }
}
