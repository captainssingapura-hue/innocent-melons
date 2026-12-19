package melons.innocent.demos.aotai.road;

import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/** The Ao-Tai ridge with the road along it, walked and flown over. */
public final class AoTaiRoadWalk {

    private AoTaiRoadWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new BaseWalk(new AoTaiRoadBase().base()).walked();
    }
}
