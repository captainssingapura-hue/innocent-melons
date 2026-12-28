package melons.innocent.powertrain.petrol.front;

import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.Held;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.List;

/**
 * What the one belt turns beside the block, and what holds it there: a bracket each side, bolted to the
 * timing cover; on the right one the alternator, behind it, and an idler; on the left the air conditioning's compressor
 * and the tensioner. The pulleys on them are their own ({@link OnTheFront#driving}).
 *
 * @param ahead  what carries them to the engine's front
 * @param layout where the belt runs
 */
public record OneBeltAccessories(Carrying ahead, BeltLayout layout) {

    static final String ALTERNATOR = "alternator";
    static final String COMPRESSOR = "air conditioning compressor";
    static final String TENSIONER = "belt tensioner";
    static final String IDLER = "lower idler pulley";
    static final String UPPER_IDLER = "upper idler pulley";
    /** How far ahead what turns goes into the alternator and the compressor; and into the tensioner's arm. */
    static final double NOSE = 5.85;
    static final double ARM = 6.95;
    /** The brackets' plates: from how far ahead to how far. */
    private static final double BACK = 3.25;
    private static final double FACE = 4.25;
    /** Where the tensioner's arm swings from. */
    private static final Spot SWUNG = new Spot(-20.5, 7);

    private Held held() {
        return new Held(new OnTheFront(ahead, layout), BACK, FACE);
    }

    /** A bracket: the right one, or the left. */
    Part bracket(final boolean right) {
        final int side = right ? 1 : -1;
        final BeltLayout.Turned big = right ? layout.alternator() : layout.compressor();
        final BeltLayout.Turned small = layout.of(right ? BeltLayout.What.IDLER : BeltLayout.What.TENSIONER);
        return held().bracket(right ? "alternator bracket" : "compressor bracket", List.of(big.at()),
                List.of(small.at()), List.of(new Held.Bolt(new Spot(side * 8.5, 7.5), BACK),
                        new Held.Bolt(new Spot(side * 12.5, 9.5), BACK)));
    }

    /** The alternator, but for its pulley. */
    public Part alternator() {
        return held().driven(ALTERNATOR, layout.alternator().at(), new Held.Body(6.2, 11.5, NOSE))
                .as(new AccessoryParts.BeltAlternator());
    }

    /** The compressor, but for its pulley. */
    public Part compressor() {
        return held().driven(COMPRESSOR, layout.compressor().at(), new Held.Body(5.7, 13.5, NOSE))
                .as(new AccessoryParts.ClimateCompressor());
    }

    /** The idler between the crank and the alternator, on its bolt. */
    Part idler() {
        return held().rolling(IDLER, layout.of(BeltLayout.What.IDLER), FACE);
    }

    /** The idler beside the water pump, on the pump's own foot, {@code foot} ahead. */
    Part upperIdler(final double foot) {
        return held().rolling(UPPER_IDLER, layout.of(BeltLayout.What.UPPER_IDLER), foot);
    }

    Part tensioner() {
        final BeltLayout.Turned turned = layout.of(BeltLayout.What.TENSIONER);
        return held().tensioner(TENSIONER, turned, turned.at(), SWUNG, ARM - 1 - FACE);
    }
}
