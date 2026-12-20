package melons.innocent.demos.aotai.road;

import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/** The Ao-Tai ridge with the road along it, walked and flown over, its map beside; or not, {@code -Dmap=false}. */
public final class AoTaiRoadWalk {

    private AoTaiRoadWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Base base = new AoTaiRoadBase().base();
        if ("false".equals(System.getProperty("map"))) {
            new BaseWalk(base).walked();
        } else {
            new BaseWalk(base).walked(new RoadWindow(base.called().datum()));
        }
    }
}
