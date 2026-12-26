package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.defaults.ByCarrier;
import melons.innocent.road.standard.defaults.Defaults;
import melons.innocent.road.standard.defaults.TypeDefaults;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What Singapore has along its roads where nobody says anything nearer, and the standards its roads are built to. */
public record SingaporeDefaults() implements StatelessFunctionalObject {

    /** Rain trees, wherever there are 2 m of grass for one: how far apart was judged from the same pictures. */
    private static final Padding.Trees RAIN_TREES = new Padding.Trees("rain tree", 1_800, 200, 1_500);
    /**
     * Between the two ways of an expressway: bougainvillea along either's rail, and grass from the one to the other.
     * As seen along the East Coast Parkway and others in 2025; how wide and how high the hedges are was judged by eye.
     */
    private static final Padding PLANTED = new Padding("planted", List.of(
            new Padding.Layer(Padding.Cover.FLOWERS, 80, 90, false),
            new Padding.Layer(Padding.Cover.GRASS, 100, 0, true, Optional.of(RAIN_TREES)),
            new Padding.Layer(Padding.Cover.FLOWERS, 80, 90, false)));

    /** The standards: its own, and for what that does not know the common one. */
    public Standards standards() {
        return new Standards(List.of(new CommonStandard(), new SingaporeStandard()));
    }

    /** What the ground between two ways is laid with. */
    public Defaults<Padding> paddings() {
        return new Defaults<>(new SectionValues<>(), Map.of(), List.of(new Between(new SingaporeStandard())),
                new CommonDefaults().paddings());
    }

    /** What is between two ways of each class of road. */
    private record Between(Standard<CommonRoad> standard) implements TypeDefaults<CommonRoad, Padding> {

        @Override
        public ByCarrier<Padding> of(final CommonRoad asked) {
            return switch (asked) {
                case CommonRoad.Expressway _ -> new ByCarrier<>(Map.of(CarrierType.EARTH, PLANTED));
                case CommonRoad.Highway _, CommonRoad.Street _, CommonRoad.Slip _, CommonRoad.Lane _,
                     CommonRoad.Path _ -> new ByCarrier<>();
            };
        }
    }
}
