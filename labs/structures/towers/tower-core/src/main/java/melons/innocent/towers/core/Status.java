package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Map;
import java.util.SplittableRandom;

/**
 * The state of every panel of a building as it is set beforehand, as one thing the building has: asked of by each
 * panel, for itself. It says little: a state for all of them, and over that only what is otherwise, by a rule or panel
 * by panel. What is changed in play is not here.
 */
public sealed interface Status extends Scalar {

    /** The state of the panel at {@code where}. */
    PanelState of(Where where);

    /** Every panel in one state. */
    record All(PanelState state) implements Status {

        @Override
        public PanelState of(final Where where) {
            return state;
        }
    }

    /** As {@code under}, but those panels named, each in the state said. */
    record Sparse(Status under, Map<Where, PanelState> said) implements Status {

        public Sparse {
            said = Map.copyOf(said);
        }

        @Override
        public PanelState of(final Where where) {
            return said.getOrDefault(where, under.of(where));
        }
    }

    /** As {@code under}, but every panel of the lowest {@code storeys} storeys in {@code state}. */
    record UpTo(Status under, int storeys, PanelState state) implements Status {

        @Override
        public PanelState of(final Where where) {
            return where.storey() < storeys ? state : under.of(where);
        }
    }

    /** As {@code under}, but so great a share of the panels, which ones by {@code seed}, in {@code state}. */
    record Scattered(Status under, double share, long seed, PanelState state) implements Status {

        @Override
        public PanelState of(final Where where) {
            return new SplittableRandom(seed * 31 + where.side().ordinal() * 7_919L + where.bay() * 104_729L
                    + where.storey() * 1_299_709L).nextDouble() < share ? state : under.of(where);
        }
    }

    /** As {@code under}, but every panel of {@code about}'s side within {@code reach} panels of it in {@code state}. */
    record Blast(Status under, Where about, double reach, PanelState state) implements Status {

        @Override
        public PanelState of(final Where where) {
            return where.side() == about.side() && Math.hypot(where.storey() - about.storey(),
                    where.bay() - about.bay()) <= reach ? state : under.of(where);
        }
    }
}
