package melons.innocent.towers.core;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * A trim as it is made, in its side's frame: across from the side's near end, up from the ground, and along out of the
 * tower. From how long and high the side is and what the tower's envelope, top and corners are.
 */
record Trimmed(double wide, double high, Envelope envelope, Top top, Corners corners) {

    /** How far back into the wall a trim reaches, and the joint between two stones. */
    private static final double BACK = 30;
    private static final double JOINT = 1;

    /** How far the envelope stands out from the lines of the columns. */
    private double out() {
        return switch (envelope) {
            case Envelope.CurtainWall wall -> 12;
            case Envelope.Mirrored wall -> 12;
            case Envelope.Banded banded -> 20;
            case Envelope.Punched punched -> 25;
            case Envelope.Finned finned -> 60;
        };
    }

    /** What the wall itself is of, and what it is dressed with. */
    private Function<Bounds, Panel> wall() {
        final Made made = new Made();
        return switch (envelope) {
            case Envelope.CurtainWall wall -> made::steel;
            case Envelope.Mirrored wall -> made::steel;
            case Envelope.Banded banded -> made::concrete;
            case Envelope.Punched punched -> made::brick;
            case Envelope.Finned finned -> made::bronze;
        };
    }

    private Function<Bounds, Panel> dressing() {
        final Made made = new Made();
        return switch (envelope) {
            case Envelope.CurtainWall wall -> made::steel;
            case Envelope.Mirrored wall -> made::steel;
            case Envelope.Banded banded -> made::concrete;
            case Envelope.Punched punched -> box -> new Panel(box, new Cover(new Materials.DressedStone()));
            case Envelope.Finned finned -> made::bronze;
        };
    }

    /** The pieces of the trim at {@code at}. */
    List<Panel> pieces(final TrimAt at) {
        return at.part() == TrimAt.Part.TOP ? top(at.side().across()) : corner(at.far());
    }

    /** Along the top: round the corners on a side that runs across, and between them on the others. */
    private List<Panel> top(final boolean round) {
        final Made made = new Made();
        final double[][] steps = switch (top) {
            case Top.Coping coping -> new double[][] {{0, 12, 8}};
            case Top.Cornice cornice -> new double[][] {{-34, -22, 8}, {-22, -10, 18}, {-10, 12, 34}, {12, 17, 28}};
        };
        final List<Panel> pieces = new ArrayList<>();
        for (final double[] step : steps) {
            final double reach = out() + step[2];
            final double past = round ? reach : -BACK;
            pieces.add(dressing().apply(made.box(-past, wide + past, high + step[0], high + step[1], -BACK, reach)));
        }
        return pieces;
    }

    /** Up a corner, at the side's near end or its far one. */
    private List<Panel> corner(final boolean far) {
        final Made made = new Made();
        final List<Panel> pieces = new ArrayList<>();
        final double out = out();
        switch (corners) {
            case Corners.Plain plain -> pieces.add(wall().apply(far ? made.box(wide, wide + out, 0, high, 0, out)
                    : made.box(-out, 0, 0, high, 0, out)));
            case Corners.Stones stones -> {
                final int courses = Math.max(1, (int) Math.round(high / stones.course()));
                final double each = high / courses;
                for (int course = 0; course < courses; course++) {
                    final boolean longer = (course % 2 == 0) == far;
                    final double here = longer ? stones.longer() : stones.shorter();
                    final double there = longer ? stones.shorter() : stones.longer();
                    final double reach = out + stones.proud();
                    final double v0 = course * each + JOINT;
                    final double v1 = (course + 1) * each - JOINT;
                    pieces.add(dressing().apply(far ? made.box(wide - here, wide + reach, v0, v1, -there, reach)
                            : made.box(-reach, here, v0, v1, -there, reach)));
                }
            }
        }
        return pieces;
    }
}
