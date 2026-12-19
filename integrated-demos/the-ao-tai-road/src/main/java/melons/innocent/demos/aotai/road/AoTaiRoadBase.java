package melons.innocent.demos.aotai.road;

import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.grounds.roads.Bed;
import melons.innocent.grounds.roads.LaidSection;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Laying;
import melons.innocent.maps.aotai.road.RidgeGroundworks;

import java.util.List;

/**
 * The Ao-Tai ridge with the road along it: a variant of the ridge's own base, which is taken as it is and never
 * changed. Of the road there are the sections whose groundwork is specified, each laid on that.
 *
 * @param ridge what it is a variant of
 */
public record AoTaiRoadBase(Base ridge) {

    /** Where a walk of it begins: down the mountain from the first section laid, looking up at it. */
    private static final String START = "3904,-5772,25,14";

    public AoTaiRoadBase() {
        this(new AoTaiBase().base());
    }

    public Base base() {
        return new Base("The Ao-Tai ridge, with the road along it", ridge.said(), ridge.natural(), ridge.kinds(), ridge
                .composed(), ridge.lettings(), ridge.furniture(), ridge.called(), ridge.over(), START, laid());
    }

    private List<Laying> laid() {
        final RidgeGroundworks works = new RidgeGroundworks();
        return works.all().stream().<Laying>map(under -> {
            final Bed bed = works.bed(under);
            return new LaidSection(works.section(under, bed.name()), bed, ridge.called().datum());
        }).toList();
    }
}
