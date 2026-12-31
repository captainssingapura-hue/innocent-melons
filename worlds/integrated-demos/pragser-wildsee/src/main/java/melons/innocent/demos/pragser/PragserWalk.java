package melons.innocent.demos.pragser;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** Pragser Wildsee with the path along its shore, walked and flown over. */
public final class PragserWalk {

    public static void main(final String[] args) throws IOException {
        new PragserWalk().outing().run();
    }

    /** The walk. */
    public BaseWalk walk() {
        return new BaseWalk(new PragserShoreBase().base());
    }

    /** It made ready to go. */
    public Outing outing() {
        return walk().outing();
    }
}
