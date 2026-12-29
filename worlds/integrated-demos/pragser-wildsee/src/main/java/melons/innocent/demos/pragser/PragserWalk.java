package melons.innocent.demos.pragser;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** Pragser Wildsee, walked and flown over. */
public final class PragserWalk {

    public static void main(final String[] args) throws IOException {
        new PragserWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new BaseWalk(new PragserBase().base()).outing();
    }
}
