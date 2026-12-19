package melons.innocent.demos.aotai;

import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.real.Start;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.towers.core.Tower;

import java.io.IOException;
import java.util.List;

/** The Ao-Tai ridge, walked and flown over, with what is built there. */
public final class AoTaiWalk {

    private AoTaiWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final RealLand real = new RealLand(new Place("aotai"));
        new BaseWalk(new Mapped(real).base("The Ao-Tai ridge, from real elevation data, and what is built there",
                List.of(new Tower()), new OnAoTai().composed(), new Start(real).at())).walked();
    }
}
