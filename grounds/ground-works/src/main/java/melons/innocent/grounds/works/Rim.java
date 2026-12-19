package melons.innocent.grounds.works;

import melons.innocent.grounds.core.Relief;
import melons.innocent.towers.core.CoreSize;
import melons.innocent.towers.core.Corners;
import melons.innocent.towers.core.Envelope;
import melons.innocent.towers.core.Footprint;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Top;
import melons.innocent.towers.core.Tower;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The base map with its first building: a low brick house on the rim of the plateau, where the land begins to fall
 * away, on a groundwork of piers down to the solid layer.
 */
public record Rim(Relief natural, Tower tower) {

    static final String HOUSE = "the house on the rim";

    public Rim() {
        this(new Relief(), new Tower());
    }

    public Sited sited() {
        return new Sited(natural, tower, List.of(asked()));
    }

    /** The house, as it is asked to stand: what a base composes it by. */
    public Sited.Asked asked() {
        return new Sited.Asked(tower.existence(HOUSE, Map.of(tower.footprint(),
                new Footprint(4, 4, 500), tower.storeys(), new Storeys(4, 450, 390), tower.core(), new CoreSize(800,
                        800), tower.envelope(), new Envelope.Punched(), tower.top(), new Top.Cornice(),
                tower.corners(), new Corners.Stones())), "four storeys of brick, looking out over the scarp", 55_000,
                122_000, Optional.of(new Filled.Pillars(20)));
    }
}
