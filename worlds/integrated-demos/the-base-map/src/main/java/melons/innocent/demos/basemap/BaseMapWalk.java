package melons.innocent.demos.basemap;

import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Outing;
import melons.innocent.towers.core.Tower;

import java.io.IOException;

/**
 * The base map, walked and flown over: a basin, a plateau and a river's valley, and what is built on it. It is of
 * no place on the Earth: its spots are said from wherever the sky's clock is set. A walk begins in the air east of
 * the town, looking west over it to the channel and the basin beyond.
 */
public final class BaseMapWalk {

    public static void main(final String[] args) throws IOException {
        new BaseMapWalk().outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        return walk().outing();
    }

    /** The walk of it. */
    public BaseWalk walk() {
        final OnTheBaseMap built = new OnTheBaseMap(new Tower());
        return new BaseWalk(new Base("The base map: a basin, a plateau and a river's valley, and what is built on it",
                "a basin, a plateau and a valley between", built.rim().natural(), built.kinds(), built.composed(),
                built.lettings(), built.furniture(), new Called(), below -> below, "60,-640,235,110"));
    }
}
