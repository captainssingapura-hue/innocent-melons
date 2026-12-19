package melons.innocent.demos.everest;

import melons.innocent.grounds.real.Camp;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.Tower;

import java.util.List;

/**
 * What is built on Mount Everest: a tower of glass at the base camp. To build more there, add to this list; each
 * thing asked is set on the land where it says, the land cut for it.
 */
public record OnEverest(Camp camp) {

    public OnEverest(final RealLand real, final Tower tower) {
        this(new Camp(real, tower));
    }

    public List<Sited.Asked> composed() {
        return List.of(camp.asked());
    }
}
