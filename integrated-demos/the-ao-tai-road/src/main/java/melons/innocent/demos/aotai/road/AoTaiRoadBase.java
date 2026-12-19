package melons.innocent.demos.aotai.road;

import melons.innocent.demos.aotai.AoTaiBase;
import melons.innocent.grounds.works.Base;

/**
 * The Ao-Tai ridge with the road along it: a variant of the ridge's own base, which is taken as it is and never
 * changed. Nothing is added to it yet but its title.
 *
 * @param ridge what it is a variant of
 */
public record AoTaiRoadBase(Base ridge) {

    public AoTaiRoadBase() {
        this(new AoTaiBase().base());
    }

    public Base base() {
        return new Base("The Ao-Tai ridge, with the road along it", ridge.said(), ridge.natural(), ridge.kinds(), ridge
                .composed(), ridge.lettings(), ridge.called(), ridge.over(), ridge.start());
    }
}
