package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Ruled;
import melons.innocent.road.sections.dressing.Mark;
import melons.innocent.road.sections.dressing.Marks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Where lines are painted along a part of a road, and which: as its lanes lie, and as its dressing has them. */
record Ruling(Marks marks) {

    /** A line to be painted: where, level, and what. */
    record Line(Strip where, Mark mark) {
    }

    /** Those of a road whose {@code lanes} lie across it alike all the way. */
    List<Line> across(final Strip top, final Lanes lanes) {
        final List<Line> lines = new ArrayList<>();
        final double last = lanes.line(lanes.count());
        marks.left().ifPresent(mark -> lines.add(line(top, mark, lanes.line(0))));
        marks.right().ifPresent(mark -> lines.add(line(top, mark, last - mark.wide())));
        for (int lane = 1; lane < lanes.count(); lane++) {
            final double middle = lanes.line(lane);
            marks.between().ifPresent(mark -> lines.add(line(top, mark, middle - mark.wide() / 2)));
        }
        return lines;
    }

    /** A line from so far in from the left edge. */
    private Line line(final Strip top, final Mark mark, final double in) {
        return new Line(top.leftward(-in - mark.wide(), -in), mark);
    }

    /** Those of one whose lanes lie as {@code ruled} says, told from {@code begins}. */
    List<Line> along(final List<Ruled> ruled, final Spot begins) {
        final List<Line> lines = new ArrayList<>();
        for (final Ruled one : ruled) {
            final Optional<Mark> mark = switch (one.kind()) {
                case LEFT -> marks.left();
                case RIGHT -> marks.right();
                case BETWEEN -> marks.between();
            };
            final List<Spot> line = one.line().stream().map(at -> new Spot(at.x(), at.up(), at.z()).minus(begins))
                    .toList();
            mark.ifPresent(said -> lines.add(new Line(switch (one.kind()) {
                case LEFT -> beside(line, 0, said.wide());
                case RIGHT -> beside(line, -said.wide(), 0);
                case BETWEEN -> beside(line, -said.wide() / 2, said.wide() / 2);
            }, said)));
        }
        return lines;
    }

    /** What is along a line from so far to the right of it to so far. */
    private Strip beside(final List<Spot> line, final double from, final double to) {
        final List<Spot> left = new ArrayList<>();
        final List<Spot> right = new ArrayList<>();
        for (int k = 0; k < line.size(); k++) {
            final Spot way = line.get(Math.min(k + 1, line.size() - 1)).minus(line.get(Math.max(k - 1, 0)));
            final Spot out = new Spot(way.along(), 0, -way.across()).unit();
            left.add(line.get(k).plus(out.times(from)));
            right.add(line.get(k).plus(out.times(to)));
        }
        return new Strip(left, right);
    }
}
