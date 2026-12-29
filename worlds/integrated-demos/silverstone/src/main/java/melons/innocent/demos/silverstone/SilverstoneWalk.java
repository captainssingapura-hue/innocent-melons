package melons.innocent.demos.silverstone;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** The country round Silverstone, walked and flown over. */
public final class SilverstoneWalk {

    public static void main(final String[] args) throws IOException {
        new SilverstoneWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new BaseWalk(new SilverstoneBase().base()).outing();
    }
}
