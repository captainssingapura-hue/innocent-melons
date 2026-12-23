package melons.innocent.demos.minimap;

import melons.innocent.demos.aotai.ValleyBase;
import melons.innocent.grounds.real.Cut;
import melons.innocent.grounds.real.Mapped;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.villages.Village;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.shophouses.core.ShopHouse;

import java.util.List;

/**
 * Two square kilometres of the valley north of the Ao-Tai ridge with everything on them: its largest village, beside
 * the river the map calls 桃川河, fields all round, a wooded hill behind, and in the middle of the village a small
 * paved centre with its shops. Its description is a cut and nothing
 * more, so a smaller piece of it is another cut.
 *
 * @param cut which piece of the valley it is
 */
public record MiniMap(Cut cut) {

    /** How many halvings finer than its points the land is made near the eye. */
    private static final int FINE = 5;

    /** 2 km by 1 km, the village a little south and west of its middle. */
    public MiniMap() {
        this(new Cut(new ValleyBase().place(), "A village of the Qinling and its fields", -750, 250, 2_000, 1_000));
    }

    /** The piece as the map it is opened as. */
    public BaseWalk walk() {
        final RealLand land = cut.land(FINE);
        final Centre centre = new Centre(land.relief(), new ShopHouse());
        final Village village = new Village(land.relief(), List.of(centre.ground()));
        final RealLand lived = new RealLand(land.place(), land.heights(), village.cleared(land.shape()), land
                .lakes());
        final Base base = new Mapped(lived).base(cut.name() + ", 2 km by 1 km", List.of(centre.kind()), List.of(centre
                .asked()), centre.lettings(), centre.lamps(), "-190,-330,0,45");
        return new BaseWalk(base, List.of(village, centre.cars()));
    }
}
