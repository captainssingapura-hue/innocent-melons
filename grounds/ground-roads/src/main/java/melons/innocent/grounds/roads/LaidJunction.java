package melons.innocent.grounds.roads;

import melons.innocent.core.attributes.Existence;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.under.Formation;
import melons.innocent.grounds.works.under.Formations;
import melons.innocent.road.sections.JunctionSection;

import java.util.List;
import java.util.Map;

/**
 * A formation with the junction that it supports on it, from what is specified of either and nothing else.
 *
 * @param work     the formation
 * @param junction what is on it
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record LaidJunction(Formation work, JunctionSection junction, double datum) implements Laying {

    public LaidJunction {
        if (!work.of().equals(junction.name())) {
            throw new IllegalArgumentException(work.name() + " supports " + work.of() + ", and not " + junction.name());
        }
    }

    private LaidOn laid() {
        final JunctionGround ground = new JunctionGround();
        final Existence one = ground.existence(junction.name(), Map.of(ground.stated(), junction));
        return new LaidOn(ground, List.of(one), datum);
    }

    /** The junction's underside, over the sea. */
    public Area underside() {
        return laid().undersides(Area.class).getFirst();
    }

    @Override
    public Stretch on(final Relief natural) {
        return laid().on(work, new Formations(List.of(new JunctionGround().underside())), natural);
    }
}
