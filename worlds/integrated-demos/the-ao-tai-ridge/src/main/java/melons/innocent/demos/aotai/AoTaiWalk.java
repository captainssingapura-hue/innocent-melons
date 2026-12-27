package melons.innocent.demos.aotai;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** The Ao-Tai ridge, walked and flown over, with what is built there. */
public final class AoTaiWalk {

    public static void main(final String[] args) throws IOException {
        new AoTaiWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new BaseWalk(new AoTaiBase().base()).outing();
    }
}
