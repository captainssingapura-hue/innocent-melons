package melons.innocent.demos.resort;

import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.winter.Winter;
import melons.innocent.grounds.works.BaseWalk;

import melons.innocent.grounds.works.Besides;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The ski resort walked and flown over. It is always winter there, under snow, unless
 * {@code -Dland.growth.woods=} or {@code -Dland.snow=false} says otherwise; and since a meter brings a snowfield
 * to grey, it is exposed 1.3 stops lighter unless {@code -Dbench.bright.stops=} says. Its marked areas are picked out on
 * the land, each a fence of light round it with its name over it, unless {@code -Dresort.marked=false}. Its marked areas are picked out
 * on the land, each a fence of light round it with its name over it, unless {@code -Dresort.marked=false}.
 */
public final class ResortWalk {

    private ResortWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new Season().said();
        final RealLand land = new ResortBase().land();
        final List<Besides> besides = new ArrayList<>(new Winter.Asked(land.relief(), land.heights().base())
                .besides());
        if (!"false".equals(System.getProperty("resort.marked"))) {
            besides.add(new ResortHighlights().beside(land.relief()));
        }
        new BaseWalk(new ResortBase().base(land), besides).walked();
    }
}
