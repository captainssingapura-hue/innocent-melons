package melons.innocent.demos.aotai;

import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/** The Ao-Tai ridge, walked and flown over, with what is built there. */
public final class AoTaiWalk {

    private AoTaiWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new BaseWalk(new AoTaiBase().base()).walked();
    }
}
