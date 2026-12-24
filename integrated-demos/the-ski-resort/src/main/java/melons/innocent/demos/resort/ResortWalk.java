package melons.innocent.demos.resort;

import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.winter.Winter;
import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/**
 * The ski resort walked and flown over. It is always winter there, under snow, unless
 * {@code -Dland.growth.woods=} or {@code -Dland.snow=false} says otherwise; and since a meter brings a snowfield
 * to grey, it is exposed 1.3 stops lighter unless {@code -Dbench.bright.stops=} says.
 */
public final class ResortWalk {

    private ResortWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new Season().said();
        final RealLand land = new ResortBase().land();
        new BaseWalk(new ResortBase().base(land), new Winter.Asked(land.relief(), land.heights().base()).besides())
                .walked();
    }
}
