package melons.innocent.demos.roads;

import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.road.sections.RoadMap;

import java.io.IOException;

/**
 * A base with roads on it, walked and flown over, and a map of them beside; or not, {@code -Dmap=false}.
 *
 * @param base  the base
 * @param roads its roads
 * @param title what the map's window is called
 */
public record RoadWalk(Base base, RoadMap roads, String title) {

    public void walked() throws IOException {
        if ("false".equals(System.getProperty("map"))) {
            new BaseWalk(base).walked();
        } else {
            new BaseWalk(base).walked(new RoadWindow(roads, title, base.called().datum()));
        }
    }
}
