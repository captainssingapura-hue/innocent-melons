package melons.innocent.demos.basemap;

import melons.innocent.grounds.works.Rim;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * What is built on the base map: a house of four storeys on the plateau's rim, on its groundwork. To build more
 * there, add to this list; each thing asked is set on the land where it says, the land cut for it.
 */
public record OnTheBaseMap(Rim rim) {

    public OnTheBaseMap(final Tower tower) {
        this(new Rim(new Rim().natural(), tower));
    }

    public List<Sited.Asked> composed() {
        return List.of(rim.asked());
    }
}
