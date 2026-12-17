package melons.innocent.beijing.roads;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.BarrierType;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Padding;
import melons.innocent.road.spec.SectionValues;
import melons.innocent.road.standard.Standard;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonDefaults;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.defaults.ByCarrier;
import melons.innocent.road.standard.defaults.Common;
import melons.innocent.road.standard.defaults.Defaults;
import melons.innocent.road.standard.defaults.TypeDefaults;

import java.util.List;
import java.util.Map;

/**
 * What Beijing has along its roads where nobody says anything nearer, and the standards its roads are built to: it has
 * none of its own here yet.
 */
public record BeijingDefaults() implements StatelessFunctionalObject {

    /** What the land is covered with in the city, and the ground between the two ways of a road. */
    public static final Padding.Cover LAND = Padding.Cover.PAVED;
    private static final Padding PAVING = new Padding("paving", List.of(new Padding.Layer(LAND, 0, 0, true)));

    /** The standards. */
    public Standards standards() {
        return new Standards(List.of(new CommonStandard()));
    }

    /** What stands along a road's edges: along a street on the ground, nothing. */
    public Defaults<BarrierType> barriers() {
        return new Defaults<>(new SectionValues<>(), Map.of(), List.of(new Edges(new CommonStandard())),
                new CommonDefaults().barriers());
    }

    /** What the ground between two ways is laid with. */
    public Defaults<Padding> paddings() {
        final Padding none = new Padding("none", List.of());
        return new Defaults<>(new SectionValues<>(), Map.of(), List.of(), new Common<>(PAVING, none, none, none));
    }

    /** What is along the edges of each class of road. */
    private record Edges(Standard<CommonRoad> standard) implements TypeDefaults<CommonRoad, BarrierType> {

        @Override
        public ByCarrier<BarrierType> of(final CommonRoad asked) {
            return switch (asked) {
                case CommonRoad.Street _, CommonRoad.Lane _ -> new ByCarrier<>(Map.of(CarrierType.EARTH,
                        BarrierType.NONE));
                case CommonRoad.Expressway _, CommonRoad.Highway _, CommonRoad.Slip _, CommonRoad.Path _ ->
                        new ByCarrier<>();
            };
        }
    }
}
