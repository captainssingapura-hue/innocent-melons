package melons.innocent.demos.resort;

import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Surveyed;
import melons.innocent.grounds.views.Commas;
import melons.innocent.grounds.winter.Winter;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import melons.innocent.grounds.works.Besides;
import melons.innocent.grounds.works.RunsLaid;
import melons.innocent.ropeways.walk.RopewayBeside;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The ski resort walked and flown over. It is always winter there, under snow, unless
 * {@code -Dland.growth.woods=} or {@code -Dland.snow=false} says otherwise; and since a meter brings a snowfield
 * to grey, it is exposed 1.3 stops lighter unless {@code -Dbench.bright.stops=} says. Its marked areas are picked out
 * on the land, each a fence of light round it with its name over it, unless {@code -Dresort.marked=false}. Where the
 * views it is covered by are kept, its ski runs are searched for as it is walked, and the trees on them go as they
 * are found ({@link ResortSearch}); with {@code -Dresort.runs=cleared} no tree stands on any open ground from the
 * start, and with {@code -Dresort.runs=wooded} the hill is all woods as the land-cover map has it. The runs whose
 * names {@code -Dresort.laid=} begins, 大将军 unless said and none with {@code none}, are laid as they follow the
 * land: groomed snow between red fences.
 */
public final class ResortWalk {

    public static void main(final String[] args) throws IOException {
        new ResortWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() throws IOException {
        new Season().said();
        final ResortOpen open = new ResortOpen();
        final Surveyed surveyed = new Surveyed(open.place());
        final String runs = System.getProperty("resort.runs", "searched");
        final RealLand wooded = new ResortBase().land();
        final List<Besides> besides = new ArrayList<>();
        final ResortLanes lanes = new ResortLanes(open.place());
        final List<String> lifts = new Commas(System.getProperty("resort.lifts", "all")).parts();
        final boolean lifted = !lifts.contains("none");
        final boolean bare = "wooded".equals(runs) || !open.had() || !surveyed.had();
        final Optional<ResortSearch> search = bare || "cleared".equals(runs) ? Optional.empty() : Optional.of(
                new ResortSearch(new ResortSought(open, open.open(), new Evened(surveyed.heights(), 30))));
        final RealLand felled;
        if (bare) {
            felled = wooded;
        } else if (search.isPresent()) {
            felled = new ResortBase().cleared(wooded, lanes.with(search.get().clearings()));
        } else {
            final var opened = open.open();
            felled = new ResortBase().cleared(wooded, lanes.with((across, along) -> opened.at(across / 100,
                    along / 100)));
        }
        final RealLand land = felled;
        if (search.isPresent()) {
            besides.addAll(new Winter.Asked(land.relief(), land.heights().base()).besides(search.get().clearings()
                    ::counted));
            besides.add(search.get());
        } else {
            besides.addAll(new Winter.Asked(land.relief(), land.heights().base()).besides());
        }
        final String laid = System.getProperty("resort.laid", "大将军");
        if (!bare && !"none".equals(laid)) {
            besides.add(new RunsLaid(land.relief(), new ResortLaid(open, open.open()).runs(new Commas(laid).parts())));
        }
        if (!"false".equals(System.getProperty("resort.marked"))) {
            besides.add(new ResortHighlights().beside(land.relief()));
        }
        final ResortLifts resort = new ResortLifts(open.place(), land.relief());
        final List<RopewayBeside> ropeways = lifted ? resort.ropeways(lifts) : List.of();
        besides.addAll(ropeways);
        // a lift's stations are buildings: sited on the base, each on its groundwork, which levels its ground and
        // digs its bay before anything of it is built
        return new BaseWalk(lifted ? new ResortBase().base(land, resort.kinds(), resort.stations(ropeways))
                : new ResortBase().base(land), besides).outing();
    }
}
