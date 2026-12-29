package melons.innocent.demos.tai;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** Mount Tai, walked and flown over. */
public final class TaiWalk {

    public static void main(final String[] args) throws IOException {
        new TaiWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new BaseWalk(new TaiBase().base()).outing();
    }
}
