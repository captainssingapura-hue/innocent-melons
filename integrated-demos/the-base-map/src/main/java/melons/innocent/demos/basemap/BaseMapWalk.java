package melons.innocent.demos.basemap;

import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.towers.core.Tower;

import java.io.IOException;
import java.util.List;

/**
 * The base map, walked and flown over: a basin, a plateau and a river's valley, and what is built on it. It is of
 * no place on the Earth: its spots are said from wherever the sky's clock is set.
 */
public final class BaseMapWalk {

    private BaseMapWalk() {
    }

    public static void main(final String[] args) throws IOException {
        final Tower tower = new Tower();
        final OnTheBaseMap built = new OnTheBaseMap(tower);
        new BaseWalk(new Base("The base map: a basin, a plateau and a river's valley, and what is built on it",
                "a basin, a plateau and a valley between", built.rim().natural(), List.of(tower), built.composed(),
                new Called(), below -> below, "640,1225,270,12")).walked();
    }
}
