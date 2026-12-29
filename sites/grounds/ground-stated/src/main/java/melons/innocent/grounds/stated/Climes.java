package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Leaves;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Season;
import melons.innocent.grounds.climate.Shift;
import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.Warmer;
import melons.innocent.grounds.climate.Working;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What the climate of a land comes to as it is stated: the month and how much warmer it is are said, and what is worked
 * out from them, and from where the land is, is told here. What was asked once is kept.
 *
 * @param working what is worked out from what is said
 * @param at      where the land is
 * @param had     what was asked already
 */
record Climes(Working working, Location at, Map<Stated, Optional<Snow>> had) {

    Climes(final Working working, final Location at) {
        this(working, at, new ConcurrentHashMap<>());
    }

    /**
     * How deep snow lies at every height in the month that is stated; nothing, where none is, or where no climate is
     * known.
     */
    Optional<Snow> snow(final Stated stated) {
        return stated.month().isEmpty() ? Optional.empty() : had.computeIfAbsent(new Stated().warmer(stated.warmer())
                .month(stated.month()), this::worked);
    }

    private Optional<Snow> worked(final Stated stated) {
        final Here here = working.here();
        return working.of(new Leaves(at).with(new Season().month(), stated.month().orElseThrow()).with(new Shift()
                .warmer(), new Warmer(stated.warmer()))).value(working.ask(here.snow()), Snow.class);
    }
}
