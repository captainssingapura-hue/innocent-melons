package melons.innocent.demos.minimap;

import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.demos.roads.ride.Ridable;
import melons.innocent.demos.roads.ride.Works;
import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.villages.Oblong;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Sited;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.towers.core.Tower;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Two square kilometres of the valley north of the Ao-Tai ridge with everything on them: its largest village, beside
 * the river the map calls 桃川河, fields all round and a wooded hill behind; the village's one road from end to end of
 * it, two rows of shops across that from each other in its middle, three towers with a garden on one's roof, and a
 * pitch. Its land's description is a cut and nothing more, so a smaller piece of it is another cut.
 *
 * @param cut which piece of the valley it is
 */
public record MiniMap(Cut cut) {

    /** How many halvings finer than its points the land is made near the eye. */
    private static final int FINE = 5;
    /** How fast the road is gone along at most by whoever rides it by themselves, in km/h, and how often round. */
    private static final double FASTEST = 40;
    private static final int ROUNDS = 3;

    /**
     * All that is put on the land, worked out: what it is walked as; its road, as machines go along it and as it is
     * laid; and the ground that each thing on it takes, where no house stands and nothing grows.
     */
    public record Whole(BaseWalk walk, Ridable road, LaidMap laid, Map<String, List<Oblong>> ground) {
    }

    /** 2 km by 1 km, the village a little south and west of its middle. */
    public MiniMap() {
        this(new Cut(new ValleyBase().place(), "A village of the Qinling and its fields", -750, 250, 2_000, 1_000));
    }

    /** The piece as the map it is opened as. */
    public BaseWalk walk() {
        return whole().walk();
    }

    /** That, and its road. */
    public Whole whole() {
        final RealLand land = cut.land(FINE);
        final double datum = 100 * land.heights().base();
        final Centre centre = new Centre(land.relief(), new ShopHouse());
        final VillageTowers towers = new VillageTowers(land.relief(), new Tower());
        final VillagePitch pitch = new VillagePitch();
        final LaidMap road = new VillageRoad(land.relief(), centre.road(), datum).laid();
        final Map<String, List<Oblong>> ground = Map.of("the shops", centre.ground(), "the towers", towers.ground(),
                "the pitch", List.of(pitch.ground()), "the road", new RoadGround(road.map()).all());
        final Village village = new Village(land.relief(), ground.values().stream().flatMap(List::stream).toList());
        final RealLand lived = new RealLand(land.place(), land.heights(), village.cleared(land.shape()), land
                .lakes());
        final List<Sited.Asked> composed = new ArrayList<>(centre.asked());
        composed.addAll(towers.asked());
        final List<Laying> laid = new ArrayList<>(road.laid());
        laid.add(pitch.laid());
        final Base base = new Mapped(lived).base(cut.name() + ", 2 km by 1 km", List.of(centre.kind(), towers.tower()),
                composed, centre.lettings(), centre.lamps(), "-230,-330,0,45");
        return new Whole(new BaseWalk(new Base(base.title(), base.said(), base.natural(), base.kinds(), base.composed(),
                base.lettings(), base.furniture(), base.called(), base.over(), base.start(), laid), List.of(village,
                        towers.garden())), ridable(road), road, ground);
    }

    /** The road as a machine goes along it: round and round it, for it comes back into itself. */
    private Ridable ridable(final LaidMap road) {
        final MapWorks map = new MapWorks(road.map());
        final List<MapWorks.Course.Step> once = map.courses(VillageRoad.NAME).getFirst().steps();
        final List<MapWorks.Course.Step> steps = new ArrayList<>();
        for (int round = 0; round < ROUNDS; round++) {
            steps.addAll(once);
        }
        return new Ridable(map, new MapWorks.Course(steps), new Works(road.works()), road.datum(), FASTEST);
    }
}
