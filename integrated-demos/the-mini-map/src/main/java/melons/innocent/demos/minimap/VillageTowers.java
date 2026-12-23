package melons.innocent.demos.minimap;

import com.example.fxsuite.texture.materials.Materials;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Garden;
import melons.innocent.grounds.core.GardenSize;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Shaping;
import melons.innocent.grounds.roofs.Installed;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.walk.Laid;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.towers.core.CoreSize;
import melons.innocent.towers.core.Corners;
import melons.innocent.towers.core.Envelope;
import melons.innocent.towers.core.Footprint;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Top;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Three towers in the fields south of the road and east of the shops: four storeys of banded concrete, eight of brick
 * with a garden on the roof, and twelve of mirrored glass. The first two stand on earthworks paved round them, at the
 * highest the land comes there; the last on piers alone, its foot at the mean of the land.
 */
record VillageTowers(Relief natural, Tower tower) {

    static final String GARDEN = "the roof garden";
    static final String UNDER_IT = "the brick tower";
    private static final double BAY = 500;
    private static final double GROWN = 20;
    private static final double PAVED = 200;
    private static final double LOOKED = 100;

    /** One of them: what is given of it, where its middle is, and what it stands on. */
    private record One(String name, String said, double across, double along, Footprint wide,
                       Map<Attribute, ValueObject> given, Filled filled) {

        private Oblong ground() {
            return new Oblong(across, along, wide.across() * BAY / 2 + PAVED, wide.along() * BAY / 2 + PAVED);
        }
    }

    private List<One> all() {
        final Filled paved = new Filled.Earth(GROWN, PAVED, new Cover(new Materials.DressedStone()), 0, 0);
        final Map<Attribute, ValueObject> dressed = Map.of(tower.top(), new Top.Cornice(), tower.corners(),
                new Corners.Stones());
        return List.of(one("the banded tower", "four storeys of banded concrete", -14_500, 3_500, new Footprint(4, 4,
                        BAY), 4, new Envelope.Banded(), Map.of(), paved),
                one(UNDER_IT, "eight storeys of brick, a garden on its roof", -9_500, 3_600, new Footprint(5, 6, BAY),
                        8, new Envelope.Punched(), dressed, paved),
                one("the mirrored tower", "twelve storeys of mirrored glass", -4_500, 4_200, new Footprint(5, 5, BAY),
                        12, new Envelope.Mirrored(), Map.of(), new Filled.Pillars(GROWN)));
    }

    private One one(final String name, final String said, final double across, final double along, final Footprint wide,
                    final int storeys, final Envelope envelope, final Map<Attribute, ValueObject> more,
                    final Filled filled) {
        final Map<Attribute, ValueObject> given = new HashMap<>(Map.of(tower.footprint(), wide, tower.storeys(),
                new Storeys(storeys, 450, 330), tower.envelope(), envelope, tower.core(), new CoreSize(800, 800)));
        given.putAll(more);
        return new One(name, said, across, along, wide, given, filled);
    }

    List<Oblong> ground() {
        return all().stream().map(One::ground).toList();
    }

    List<Sited.Asked> asked() {
        return all().stream().map(one -> new Sited.Asked(tower.existence(one.name(), one.given()), one.said(), one
                .across(), one.along(), Optional.of(one.filled()), one.filled() instanceof Filled.Earth
                        ? OptionalDouble.of(highest(one.ground())) : OptionalDouble.empty())).toList();
    }

    private double highest(final Oblong ground) {
        return Math.ceil(ground.spots(LOOKED).stream().mapToDouble(spot -> natural.high(spot.across(), spot.along()))
                .max().orElseThrow());
    }

    /** The garden on the brick tower's roof: its ground alone, a hill and a pond's basin, in its enclosure. */
    Installed garden() {
        final Garden garden = new Garden();
        final One under = all().stream().filter(one -> one.name().equals(UNDER_IT)).findFirst().orElseThrow();
        return new Installed(new Laid(List.of(new Laid.Stood(garden, garden.existence(GARDEN, Map.of(garden.size(),
                new GardenSize(2_700, 2_200), garden.shaping(), new Shaping(180, 100, garden.usual().mounds()), garden
                        .holding(), new Holding.Enclosed(20, 25, 30))), "on a roof", new Spot(0, 0, 0)))), new Stand(
                                tower, new Matrix(tower, List.of(new Matrix.Stood(tower.existence(UNDER_IT, under
                                        .given()), "roofs", under.said(), 0, 0)))));
    }
}
