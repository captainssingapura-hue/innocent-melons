package melons.innocent.parts.panels;

import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A dashboard: panels put together, each where it is from the dashboard's own middle, in centimetres.
 *
 * @param panels them
 */
public record DashboardSheet(List<Placed> panels) {

    /** How far apart panels are, in centimetres. */
    private static final double GAP = 0.8;

    /** A panel, and how far to the right and up its middle is. */
    public record Placed(PanelSheet panel, double across, double up) {
    }

    public DashboardSheet {
        panels = List.copyOf(panels);
        if (panels.isEmpty()) {
            throw new IllegalArgumentException("a dashboard has a panel at least");
        }
    }

    /** {@code panels} side by side, from the left. */
    public static final class Row {

        private final List<Placed> placed = new ArrayList<>();
        private double end;

        /** {@code panel} next. */
        public Row with(final PanelSheet panel) {
            final double from = placed.isEmpty() ? 0 : end + GAP;
            placed.add(new Placed(panel, from + panel.wide() / 2, 0));
            end = from + panel.wide();
            return this;
        }

        /** They as one. */
        public DashboardSheet made() {
            return new DashboardSheet(placed.stream().map(one -> new Placed(one.panel(), one.across() - end / 2, 0))
                    .toList());
        }
    }

    /** This over {@code other}, each in its middle. */
    public DashboardSheet over(final DashboardSheet other) {
        final double up = (other.high() + GAP) / 2;
        final double down = (high() + GAP) / 2;
        return new DashboardSheet(Stream.concat(panels.stream().map(one -> new Placed(one.panel(), one.across(), one
                .up() + up)), other.panels.stream().map(one -> new Placed(one.panel(), one.across(), one.up()
                        - down))).toList());
    }

    /** How wide it is altogether. */
    public double wide() {
        return 2 * panels.stream().mapToDouble(one -> Math.abs(one.across()) + one.panel().wide() / 2).max()
                .orElseThrow();
    }

    /** And how high. */
    public double high() {
        return 2 * panels.stream().mapToDouble(one -> Math.abs(one.up()) + one.panel().high() / 2).max()
                .orElseThrow();
    }

    /**
     * What a hand is on.
     *
     * @param on      the panel that it is on
     * @param fitting what
     * @param aside   how far to the right of the middle of that
     * @param over    and how far over it
     */
    public record Touched(Placed on, Fitting fitting, double aside, double over) {
    }

    /** What is at ({@code across}, {@code up}); nothing, where there is only a plate or none. */
    public Optional<Touched> at(final double across, final double up) {
        return panels.stream().flatMap(one -> one.panel().fittings().stream().filter(fitting -> fitting.holds(across
                - one.across(), up - one.up())).map(fitting -> new Touched(one, fitting, across - one.across()
                        - fitting.across(), up - one.up() - fitting.up()))).findFirst();
    }
}
