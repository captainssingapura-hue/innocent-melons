package melons.innocent.demos.sepang;

import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;

/** The country round Sepang, walked and flown over. */
public final class SepangWalk {

    public static void main(final String[] args) throws IOException {
        new SepangWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return new BaseWalk(new SepangBase().base()).outing();
    }
}
