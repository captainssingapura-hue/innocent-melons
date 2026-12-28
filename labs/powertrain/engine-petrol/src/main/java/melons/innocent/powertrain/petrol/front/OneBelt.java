package melons.innocent.powertrain.petrol.front;

import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.List;
import java.util.function.Function;

/**
 * All that is on a petrol engine's front and turned from its crank by one belt: a pulley on the crank's nose, the belt
 * round it, the alternator, the water pump and the air conditioning's compressor, three pulleys that press on its
 * back, and what holds them, bolted to the timing cover. With a second belt for the compressor it is {@link TwoBelts}.
 *
 * @param ahead  what carries it to the engine's front, wherever that is
 * @param engine what the engine is called
 */
public record OneBelt(Carrying ahead, String engine) {

    /** What the belt is called. */
    public static final String BELT = "accessory belt";
    /** What else of it turns is called. */
    public static final String CRANK = CrankPulley.NAME;
    public static final String PUMP = "water pump pulley";
    public static final String ALTERNATOR = "alternator pulley";
    public static final String COMPRESSOR = "compressor pulley";
    public static final String TENSIONER = "tensioner pulley";

    /** Where the belt runs. */
    public BeltLayout layout() {
        return new BeltRuns().one();
    }

    /** The water pump, the engine's end of both radiator hoses. */
    public WaterPump pump() {
        return new WaterPump(ahead, layout(), new PumpSizes().one());
    }

    /** What of it turns {@code with} the crank. */
    public List<Spinning> turning(final String with) {
        final BeltTurning belt = new BeltTurning(ahead, layout(), with);
        return List.of(belt.of(CRANK, BeltLayout.What.CRANK),
                belt.of(OneBeltAccessories.IDLER, BeltLayout.What.IDLER),
                belt.of(ALTERNATOR, BeltLayout.What.ALTERNATOR),
                belt.of(OneBeltAccessories.UPPER_IDLER, BeltLayout.What.UPPER_IDLER),
                belt.of(PUMP, BeltLayout.What.PUMP), belt.of(COMPRESSOR, BeltLayout.What.COMPRESSOR),
                belt.of(TENSIONER, BeltLayout.What.TENSIONER));
    }

    /** How its parts are joined to the engine's, {@code made} saying which goes by a name, and to each other. */
    public List<Connection> joined(final Function<String, Part> made) {
        final OneBeltAccessories held = new OneBeltAccessories(ahead, layout());
        final Part cover = made.apply(engine + " timing cover");
        final Part crankshaft = made.apply(engine + " crankshaft");
        final Part crank = new CrankPulley(ahead, List.of(layout())).part(crankshaft.point("main 1").at());
        final Part right = held.bracket(true);
        final Part left = held.bracket(false);
        final Part pump = pump().part();
        final OnTheFront front = new OnTheFront(ahead, layout());
        final Part belt = front.belt(BELT, BeltLayout.What.CRANK, BeltLayout.What.PUMP);
        final Part pumping = front.driving(PUMP, layout().pump(), pump().size().ahead());
        final Part alternator = held.alternator();
        final Part compressor = held.compressor();
        final Part tensioner = held.tensioner();
        return List.of(bolted(crankshaft, "main 1", crank, "crank"), bolted(cover, "crank", right, "cover"),
                bolted(cover, "crank", left, "cover"), bolted(cover, "crank", pump, "cover"),
                bolted(right, "held", alternator, "held"), bolted(right, "small", held.idler(), "foot"),
                bolted(left, "held", compressor, "held"), bolted(left, "small", tensioner, "foot"),
                bolted(pump, "idler", held.upperIdler(pump().size().foot()), "foot"),
                turning(alternator, front.driving(ALTERNATOR, layout().alternator(), OneBeltAccessories.NOSE)),
                turning(compressor, front.driving(COMPRESSOR, layout().compressor(), OneBeltAccessories.NOSE)),
                turning(tensioner, front.driving(TENSIONER, layout().of(BeltLayout.What.TENSIONER),
                        OneBeltAccessories.ARM).as(new AccessoryParts.IdlerPulley())),
                turning(pump, pumping),
                new Connection(BELT + " on the crank's pulley", crank, "belt", belt, BeltLayout.What.CRANK.name(),
                        Joining.SEATED),
                new Connection(BELT + " on the water pump's", pumping, "belt", belt, BeltLayout.What.PUMP.name(),
                        Joining.SEATED));
    }

    private Connection bolted(final Part to, final String at, final Part part, final String on) {
        return new Connection(part.name() + " on the " + to.name(), to, at, part, on, Joining.BOLTED);
    }

    private Connection turning(final Part in, final Part pulley) {
        return new Connection(pulley.name() + " in the " + in.name(), in, "shaft", pulley, "shaft", Joining.HINGE);
    }
}
