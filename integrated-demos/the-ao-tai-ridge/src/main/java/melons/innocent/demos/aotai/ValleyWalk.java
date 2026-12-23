package melons.innocent.demos.aotai;

import melons.innocent.grounds.works.BaseWalk;

import java.io.IOException;

/** The farmed valley north of the Ao-Tai ridge, walked and flown over: {@code -Daotai.main=ValleyWalk}. */
public final class ValleyWalk {

    private ValleyWalk() {
    }

    public static void main(final String[] args) throws IOException {
        new BaseWalk(new ValleyBase().base()).walked();
    }
}
