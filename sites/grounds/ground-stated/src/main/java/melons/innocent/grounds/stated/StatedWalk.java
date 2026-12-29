package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;

import melons.innocent.grounds.climate.Location;
import melons.innocent.grounds.climate.Working;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Opened;
import melons.innocent.grounds.works.Outing;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * A walk over a real place's land by itself, with nothing built on it, stated otherwise while it goes.
 *
 * @param title   what it is called
 * @param real    the land
 * @param start   where the walk begins
 * @param working what is worked out of the climate there, which knows where climates are had from
 * @param stating what states it, and is told what comes of it
 */
public record StatedWalk(String title, RealLand real, String start, Working working, Stating stating) {

    /** It made ready to go. */
    public Outing outing() {
        return walk().outing(placing());
    }

    /** The walk, the land in it as it is of itself: to be put on the card by {@link #placing}. */
    public BaseWalk walk() {
        return new BaseWalk(new Mapped(real).base(title, List.of(), List.of(), start));
    }

    /** What puts it on the card as it is stated. */
    public Function<Opened, BiFunction<Card, Laid, com.example.fxsuite.vulkan.bench.Place>> placing() {
        return opened -> (card, laid) -> new StatedPlace(card, laid, real, opened, natural(), climes(), stating);
    }

    private Climes climes() {
        return new Climes(working, new Location(real.place().north(), real.place().east()));
    }

    /** The land as it is of itself. */
    Natural natural() {
        final Relief land = real.relief();
        double lowest = Double.MAX_VALUE;
        double highest = -Double.MAX_VALUE;
        for (double across = -land.side() / 2; across <= land.side() / 2; across += land.apart()) {
            for (double along = -land.deep() / 2; along <= land.deep() / 2; along += land.apart()) {
                final double high = land.natural(across, along);
                lowest = Math.min(lowest, high);
                highest = Math.max(highest, high);
            }
        }
        final double base = real.heights().base();
        return new Natural(real.place().name(), base + lowest / 100, base + highest / 100, real.place().covering(),
                offered());
    }

    private Set<Part> offered() {
        final Place place = real.place();
        final Set<Part> offered = EnumSet.noneOf(Part.class);
        final boolean seen = new LandCover().had(place.north(), place.east());
        if (seen || !real.lakes().isEmpty() || real.shape().lakes().isPresent()) {
            offered.add(Part.LAKES);
        }
        if (seen) {
            offered.add(Part.HOUSES);
        }
        if (!new MappedWaters(place).all().isEmpty()) {
            offered.add(Part.RIVERS);
        }
        if (real.shape().grows() || real.shape().woods().isPresent()) {
            offered.add(Part.GROWTH);
        }
        return offered;
    }
}
