package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a spiral tower, the roads on it and the land fit, each as it is stated and none knowing the others: each
 * column begins in the land; every beam under a floor rests on a column at one end at the least, and nearly all do at
 * both; there is room for a lorry between a floor and the beams over it; and its floors are over the land.
 *
 * @param tower the tower
 * @param under the underside of each thing it supports, in centimetres and over the sea
 * @param land  the land as it lies
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedTower(SpiralTower tower, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    private static final double INTO = 1;
    private static final double LORRY = 5.2;
    /** Of all the beams there are, how many rest on two columns. */
    private static final double WHOLE = 0.85;
    private static final Spot NOWHERE = new Spot(0, 0, 0);

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final List<Strip> floors = new Bed(tower, under).surfaces().each();
        final BuiltTower built = new BuiltTower(tower, floors, NOWHERE);
        for (final SpiralTower.Column column : tower.columns()) {
            final double high = built.column(column).top().corners().stream().mapToDouble(spot -> land.made(spot
                    .across(), spot.along()) + datum).min().orElseThrow();
            if (high / METRE - column.foot() < INTO) {
                problems.add(String.format("its column in ring %d at %.0f° begins %.1f m over the land", column.ring(),
                        column.way(), column.foot() - high / METRE));
            }
        }
        int beams = 0;
        int whole = 0;
        for (final double way : tower.ways()) {
            for (final Strip floor : floors) {
                final List<Double> ups = new ArrayList<>();
                for (final BuiltTower.Passed passed : built.passed(floor, way)) {
                    final int rests = rests(built, way, built.beam(way, passed));
                    beams++;
                    whole += rests == 2 ? 1 : 0;
                    if (rests == 0) {
                        problems.add(String.format("a beam at %.0f° rests on no column", way));
                    }
                    ups.add((passed.inner().up() + passed.outer().up()) / 2 / METRE);
                }
                ups.sort(Double::compare);
                for (int k = 1; k < ups.size(); k++) {
                    if (ups.get(k) - ups.get(k - 1) - tower.floor().all() - tower.beam().other() < LORRY) {
                        problems.add(String.format("no room for a lorry under a beam at %.0f°", way));
                    }
                }
            }
        }
        if (whole < WHOLE * beams) {
            problems.add(String.format("only %d of its %d beams rest on two columns", whole, beams));
        }
        for (final Strip floor : floors) {
            final double least = floor.round().stream().mapToDouble(spot -> new Rim(land, datum).over(spot)).min()
                    .orElseThrow() / METRE - tower.floor().all();
            if (least < 0) {
                problems.add(String.format("a floor is %.1f m in the land", -least));
            }
        }
        return problems;
    }

    /** At how many of its ends a beam is as long as to a column that goes up to it. */
    private int rests(final BuiltTower built, final double way, final Cast beam) {
        int rests = 0;
        for (final int end : new int[] {0, 1}) {
            final List<Spot> corners = beam.top().corners();
            final Spot middle = (end == 0 ? corners.get(0).plus(corners.get(3)) : corners.get(1).plus(corners.get(2)))
                    .times(0.5);
            rests += tower.columns().stream().filter(one -> one.way() == way).anyMatch(one -> {
                final Cast column = built.column(one);
                return column.top().holds(middle.across(), middle.along()) && column.top().corners().getFirst().up()
                        >= middle.up() - beam.top().corners().getFirst().up() + beam.foot().corners().getFirst().up();
            }) ? 1 : 0;
        }
        return rests;
    }

    /** Its columns as they stand, over the sea: whoever knows what else is there can ask whether they are clear. */
    public List<Cast> columns() {
        final BuiltTower built = new BuiltTower(tower, new Bed(tower, under).surfaces().each(), NOWHERE);
        return tower.columns().stream().map(built::column).toList();
    }
}
