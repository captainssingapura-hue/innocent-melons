package melons.innocent.demos.resort;

import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Surveyed;
import melons.innocent.grounds.winter.Winter;
import melons.innocent.grounds.works.BaseWalk;

import melons.innocent.grounds.works.Besides;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The ski resort walked and flown over. It is always winter there, under snow, unless
 * {@code -Dland.growth.woods=} or {@code -Dland.snow=false} says otherwise; and since a meter brings a snowfield
 * to grey, it is exposed 1.3 stops lighter unless {@code -Dbench.bright.stops=} says. Its marked areas are picked out
 * on the land, each a fence of light round it with its name over it, unless {@code -Dresort.marked=false}. Where the
 * views it is covered by are kept, its ski runs are searched for as it is walked, and the trees on them go as they
 * are found ({@link ResortSearch}); with {@code -Dresort.runs=cleared} no tree stands on any open ground from the
 * start, and with {@code -Dresort.runs=wooded} the hill is all woods as the land-cover map has it.
 */
public final class ResortWalk {

    private ResortWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new Season().said();
        final ResortOpen open = new ResortOpen();
        final Surveyed surveyed = new Surveyed(open.place());
        final String runs = System.getProperty("resort.runs", "searched");
        final RealLand wooded = new ResortBase().land();
        final List<Besides> besides = new ArrayList<>();
        final RealLand land;
        if ("wooded".equals(runs) || !open.had() || !surveyed.had()) {
            land = wooded;
            besides.addAll(new Winter.Asked(land.relief(), land.heights().base()).besides());
        } else if ("cleared".equals(runs)) {
            land = new ResortBase().cleared(wooded, open.open());
            besides.addAll(new Winter.Asked(land.relief(), land.heights().base()).besides());
        } else {
            final ResortSearch search = new ResortSearch(new ResortSought(open, open.open(), new Evened(surveyed
                    .heights(), 30)));
            land = new ResortBase().cleared(wooded, search.clearings());
            besides.addAll(new Winter.Asked(land.relief(), land.heights().base()).besides(search.clearings()
                    ::counted));
            besides.add(search);
        }
        if (!"false".equals(System.getProperty("resort.marked"))) {
            besides.add(new ResortHighlights().beside(land.relief()));
        }
        new BaseWalk(new ResortBase().base(land), besides).walked();
    }
}
