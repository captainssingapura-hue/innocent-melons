package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.grounds.walk.Reach;

import java.util.List;
import java.util.Optional;

/**
 * A base opened, and no window yet: all that is on it as one scene, whoever goes about in it on foot, and its place on
 * whatever card is handed to it. What a walk over it is made of, and whoever only pictures or measures it as well.
 *
 * @param base     the base
 * @param besides  what stands on its land besides what is composed on it
 * @param composed what is composed on it, worked out
 * @param setting  its scene, as it is gone about in
 * @param walking  the engines a figure goes about in it by, the bot's first and the robot dog's after
 */
public record Opened(Base base, List<Besides> besides, Composed composed, InScene setting, Engines walking) {

    Opened(final Base base, final List<Besides> besides) {
        this(base, besides, new Composed(base));
    }

    private Opened(final Base base, final List<Besides> besides, final Composed composed) {
        this(base, besides, composed, new InScene(besides.stream().reduce(composed.scene().changes(),
                (all, one) -> one.into(all), (some, others) -> others).scene(), false));
    }

    private Opened(final Base base, final List<Besides> besides, final Composed composed, final InScene setting) {
        this(base, besides, composed, setting, new Engines(setting, () -> List.of(new SurfaceWalk(setting), new
                FourWalk( setting))));
    }

    /** All of it on {@code card}: closed by whoever asked. */
    public Place place(final Card card, final Laid laid) {
        return place(card, laid, new Reach());
    }

    /** The same, what grows on its land drawn as it is out to {@code reach}. */
    public Place place(final Card card, final Laid laid, final Reach reach) {
        final WorksPlace works = new WorksPlace(card, laid, composed, setting, Optional.of(walking), Optional.of(base
                .said()), base.called(), reach);
        Place place = works;
        for (final Besides one : besides) {
            place = one.drawn(card, laid, place, works.gallery(), setting::scene);
        }
        return place;
    }
}
