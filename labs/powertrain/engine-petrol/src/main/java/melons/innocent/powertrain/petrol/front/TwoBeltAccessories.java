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
 * What two belts turn beside their engine, and what holds it there: on the left a bracket for the
 * alternator, high, and the steering pump under it, with an idler between them; on the right one for the air
 * conditioning's compressor and the tensioner, that reaches through the compressor's own belt. Each is bolted to the
 * block and to the head behind it. All of it chosen.
 *
 * @param main    where the belt furthest ahead runs, in what frame
 * @param climate and the compressor's own
 */
public record TwoBeltAccessories(OnTheFront main, OnTheFront climate) {

    static final String STEERING = "power steering pump";
    /** How far ahead what turns goes into the alternator and the steering pump; the compressor; the tensioner's arm. */
    static final double NOSE = 12.4;
    static final double CLIMATE_NOSE = 9.3;
    static final double ARM = 13.3;
    /** The brackets' plates: from how far ahead to how far, the left one and the right. */
    private static final double LEFT = 7.9;
    private static final double LEFT_FACE = 9.2;
    private static final double RIGHT = 7.1;
    private static final double RIGHT_FACE = 8.3;
    /** Where the tensioner's arm swings from, between the two sides of the compressor's belt. */
    private static final Spot SWUNG = new Spot(15.5, 7.5);
    /** How far ahead the heads end: the left one is further back. */
    private static final double LEFT_HEAD = -2.4;

    TwoBeltAccessories(final Carrying ahead, final BeltLayout main, final BeltLayout climate) {
        this(new OnTheFront(ahead, main), new OnTheFront(ahead, climate));
    }

    private Held left() {
        return new Held(main, LEFT, LEFT_FACE);
    }

    private Held right() {
        return new Held(climate, RIGHT, RIGHT_FACE);
    }

    private BeltLayout.Turned steering() {
        return main.layout().of(BeltLayout.What.STEERING);
    }

    Part leftBracket() {
        return left().bracket("alternator bracket", List.of(main.layout().alternator().at(), steering().at()),
                List.of(main.layout().of(BeltLayout.What.IDLER).at()),
                List.of(new Held.Bolt(new Spot(-16.2, 13), 0), new Held.Bolt(new Spot(-21.5, 21.5), LEFT_HEAD)));
    }

    Part rightBracket() {
        return right().bracket("compressor bracket", List.of(climate.layout().compressor().at()), List.of(SWUNG),
                List.of(new Held.Bolt(new Spot(16.2, 13), 0), new Held.Bolt(new Spot(21.5, 21.5), 0)));
    }

    public Part alternator() {
        return left().driven(OneBeltAccessories.ALTERNATOR, main.layout().alternator().at(),
                new Held.Body(6.8, 11, NOSE)).as(new AccessoryParts.BeltAlternator());
    }

    Part steeringPump() {
        return left().driven(STEERING, steering().at(), new Held.Body(5.4, 9.5, NOSE))
                .as(new AccessoryParts.PowerSteeringPump());
    }

    public Part compressor() {
        return right().driven(OneBeltAccessories.COMPRESSOR, climate.layout().compressor().at(),
                new Held.Body(5.9, 13, CLIMATE_NOSE)).as(new AccessoryParts.ClimateCompressor());
    }

    Part idler() {
        return left().rolling(OneBeltAccessories.IDLER, main.layout().of(BeltLayout.What.IDLER), LEFT_FACE);
    }

    /** The idler beside the water pump, on the pump's own foot, {@code foot} ahead. */
    Part upperIdler(final double foot) {
        return left().rolling(OneBeltAccessories.UPPER_IDLER, main.layout().of(BeltLayout.What.UPPER_IDLER), foot);
    }

    Part tensioner() {
        return new Held(main, RIGHT, RIGHT_FACE).tensioner(OneBeltAccessories.TENSIONER,
                main.layout().of(BeltLayout.What.TENSIONER), SWUNG, SWUNG, ARM - 1 - RIGHT_FACE);
    }
}
