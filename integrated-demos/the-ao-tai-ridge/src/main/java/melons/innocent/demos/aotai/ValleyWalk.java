package melons.innocent.demos.aotai;

import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.winter.Winter;
import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/**
 * The farmed valley north of the Ao-Tai ridge, walked and flown over: {@code -Daotai.main=ValleyWalk}. Its broadleaved
 * woods are bare, as in winter, with {@code -Dland.growth.woods=winter}.
 */
public final class ValleyWalk {

    private ValleyWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final RealLand land = new ValleyBase().land();
        new BaseWalk(new ValleyBase().base(land), new Winter.Asked(land.relief(), land.heights().base()).besides())
                .walked();
    }
}
