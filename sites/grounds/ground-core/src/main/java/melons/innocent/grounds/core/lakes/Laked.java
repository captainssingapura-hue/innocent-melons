package melons.innocent.grounds.core.lakes;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Felled;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Lakes;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.core.Woods;

import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;
import java.util.stream.Stream;

/**
 * A land's heights with its lakes in them: as they were, but that each lake has its bed and its bank, and that nothing
 * grows and no house stands in its water.
 */
public final class Laked implements Heights, Lakes {

    /** How far from the water a plant's foot is at the least. */
    private static final double DRY = 150;
    /** How far to either side of a spot the land is asked, to say which way it faces. */
    private static final double ASIDE = 100;
    /** How much upward a bed must face for anything finer than rock to lie on it. */
    private static final double GENTLE = 0.62;

    private final Heights land;
    private final List<Basin> basins;

    public Laked(final Heights land, final List<Basin> basins) {
        this.basins = List.copyOf(basins);
        this.land = new Felled(land, (across, along) -> holds(across, along, DRY));
    }

    @Override
    public boolean holds(final double across, final double along, final double beyond) {
        return basins.stream().anyMatch(basin -> basin.within(across, along) > -beyond);
    }

    @Override
    public List<Still.Lying> waters() {
        return basins.stream().map(Basin::water).toList();
    }

    @Override
    public Optional<Lakes> lakes() {
        return Optional.of(this);
    }

    @Override
    public double high(final double across, final double along) {
        double high = land.high(across, along);
        for (final Basin basin : basins) {
            if (basin.near(across, along)) {
                high = basin.high(across, along, high);
            }
        }
        return high;
    }

    @Override
    public Optional<Spot> faces(final double across, final double along) {
        if (basins.stream().noneMatch(basin -> basin.near(across, along))) {
            return land.faces(across, along);
        }
        return Optional.of(new Spot(high(across - ASIDE, along) - high(across + ASIDE, along), 2 * ASIDE, high(across,
                along - ASIDE) - high(across, along + ASIDE)).unit());
    }

    @Override
    public Ground cover(final double high, final double upward) {
        return land.cover(high, upward);
    }

    @Override
    public Ground cover(final double across, final double along, final double high, final double upward) {
        return holds(across, along, 0) ? upward >= GENTLE ? Ground.SCREE : Ground.ROCK
                : land.cover(across, along, high, upward);
    }

    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        return Stream.concat(waters().stream(), others(land.waters(high)).stream()).toList();
    }

    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return dry(land.houses(high));
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return dry(land.houses(across, along, reach, high));
    }

    private List<Housed> dry(final List<Housed> all) {
        return all.stream().filter(one -> !holds(one.foot().across(), one.foot().along(), DRY)).toList();
    }

    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return land.grown(high);
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return land.grown(across, along, reach, high);
    }

    @Override
    public boolean grows() {
        return land.grows();
    }

    @Override
    public Optional<Woods> woods() {
        return land.woods();
    }

    @Override
    public double apart(final double usual) {
        return land.apart(usual);
    }

    @Override
    public Optional<Double> foot() {
        return land.foot();
    }
}
