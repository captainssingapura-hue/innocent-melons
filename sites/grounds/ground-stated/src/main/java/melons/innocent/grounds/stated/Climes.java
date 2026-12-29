package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Fresh;
import melons.innocent.grounds.climate.Here;
import melons.innocent.grounds.climate.Ice;
import melons.innocent.grounds.climate.Leaves;
import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Season;
import melons.innocent.grounds.climate.Shift;
import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.Warmer;
import melons.innocent.grounds.climate.Weather;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.climate.YearSoFar;

import melons.innocent.core.attributes.Resolved;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What the climate of a land comes to as it is stated: the month, how much warmer it is and what snow has just fallen
 * are said, and what is worked out from them, and from where the land is, is told here. What was asked once is kept.
 *
 * @param working what is worked out from what is said
 * @param at      where the land is
 * @param had     what was asked already
 */
record Climes(Working working, Location at, Map<Stated, Optional<Clime>> had) {

    Climes(final Working working, final Location at) {
        this(working, at, new ConcurrentHashMap<>());
    }

    /** What the month that is stated comes to; nothing, where none is, or where no climate is known. */
    Optional<Clime> of(final Stated stated) {
        return stated.month().isEmpty() ? Optional.empty() : had.computeIfAbsent(new Stated().warmer(stated.warmer())
                .month(stated.month()).fresh(stated.fresh()), this::worked);
    }

    private Optional<Clime> worked(final Stated stated) {
        final Here here = working.here();
        final Resolved all = working.of(new Leaves(at).with(new Season().month(), stated.month().orElseThrow()).with(
                new Shift().warmer(), new Warmer(stated.warmer())).with(new Weather().fresh(), new Fresh(stated
                        .fresh())));
        // all of them come of the climate: where that is known all are, and else none
        return all.value(working.ask(here.snow()), Snow.class).map(snow -> new Clime(snow, all.value(working.ask(here
                .fallen()), Snow.class).orElseThrow(), all.value(working.ask(here.soFar()), YearSoFar.class)
                .orElseThrow(), all.value(working.ask(here.ice()), Ice.class).orElseThrow()));
    }
}
