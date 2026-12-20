package melons.innocent.demos.basemap;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.CoreSize;
import melons.innocent.towers.core.Corners;
import melons.innocent.towers.core.Envelope;
import melons.innocent.towers.core.Footprint;
import melons.innocent.towers.core.Intact;
import melons.innocent.towers.core.Status;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Top;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.core.Unglazed;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The town's towers: twelve in three rows from the water's side east, the nearer the water the lower and smaller,
 * each whole (no tower being built), each on its own groundwork of piers at the mean of the land under it. Said one by
 * one, nothing by chance: brick with a cornice and corner stones near the streets, then banded concrete and fins,
 * curtain walls and mirrored glass furthest from the water and tallest; one curtain wall stands abandoned, a tenth of
 * its glass gone. All in centimetres on the map.
 */
record TownTowers(Tower tower) {

    /** A tower's piers grown so many centimetres wider than its columns. */
    private static final double GROWN = 20;

    /** One tower: its name, what is said of it, where its middle stands, and what is given of it. */
    private record One(String name, String said, double across, double along, Map<Attribute, ValueObject> given) {
    }

    /** Every tower, as each is asked to stand. */
    List<Sited.Asked> asked() {
        return all().stream().map(one -> new Sited.Asked(tower.existence(one.name(), one.given()), one.said(),
                one.across(), one.along(), Optional.<Filled>of(new Filled.Pillars(GROWN)))).toList();
    }

    private List<One> all() {
        final Envelope brick = new Envelope.Punched();
        return List.of(
                one("the brick house by the lower street", "six storeys of brick, with a cornice and corner stones",
                        -68_000, -104_000, 4, 4, 6, brick, true),
                one("the brick house by the middle street", "eight storeys of banded concrete, dressed",
                        -59_000, -95_000, 4, 4, 8, new Envelope.Banded(), true),
                one("the brick block by the upper street", "ten storeys of brick", -50_500, -86_000, 5, 4, 10, brick,
                        false),
                one("the banded block", "twelve storeys of banded concrete", -60_000, -104_000, 5, 5, 12,
                        new Envelope.Banded(), false),
                one("the finned block", "fourteen storeys with fins", -51_500, -95_000, 5, 5, 14,
                        new Envelope.Finned(), false),
                abandoned(),
                one("the glass tower on the south side", "eighteen storeys of curtain wall", -52_000, -104_000, 6, 6,
                        18, new Envelope.CurtainWall(), false),
                one("the finned tower", "twenty storeys with fins", -43_500, -95_000, 6, 6, 20,
                        new Envelope.Finned(), false),
                one("the mirrored tower", "sixteen storeys of mirrored glass", -35_000, -86_000, 6, 6, 16,
                        new Envelope.Mirrored(), false),
                one("the tall glass tower", "twenty-four storeys of curtain wall", -44_000, -104_000, 6, 6, 24,
                        new Envelope.CurtainWall(), false),
                one("the tall mirrored tower", "twenty-six storeys of mirrored glass", -35_500, -95_000, 6, 6, 26,
                        new Envelope.Mirrored(), false),
                one("the brick tower at the town's east end", "twenty-two storeys of brick, dressed", -27_000,
                        -86_000, 6, 5, 22, brick, true));
    }

    private One one(final String name, final String said, final double across, final double along, final int wide,
                    final int deep, final int storeys, final Envelope envelope, final boolean dressed) {
        final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(tower.footprint(), new Footprint(wide, deep,
                500), tower.storeys(), new Storeys(storeys, 450, 330), tower.envelope(), envelope, tower.core(),
                wide < 5 ? new CoreSize(800, 800) : new CoreSize(1_000, 1_000)));
        if (dressed) {
            given.put(tower.top(), new Top.Cornice());
            given.put(tower.corners(), new Corners.Stones());
        }
        return new One(name, said, across, along, given);
    }

    private One abandoned() {
        final One one = one("the abandoned glass block", "twelve storeys of curtain wall, a tenth of its glass gone",
                -42_500, -86_000, 5, 5, 12, new Envelope.CurtainWall(), false);
        final Map<Attribute, ValueObject> given = new HashMap<>(one.given());
        given.put(tower.status(), new Status.Scattered(new Status.All(new Intact()), 0.1, 7, new Unglazed()));
        return new One(one.name(), one.said(), one.across(), one.along(), given);
    }
}
