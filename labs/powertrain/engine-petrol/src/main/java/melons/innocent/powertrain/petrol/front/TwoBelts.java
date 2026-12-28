package melons.innocent.powertrain.petrol.front;

import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * All that is on a petrol engine's front and turned from its crank by two belts, as the pushrod V8 is sold with: one
 * for the alternator, the water pump and the steering pump, and a short one behind it for the air conditioning's
 * compressor alone.
 *
 * @param ahead  what carries it to the engine's front, wherever that is
 * @param engine what the engine is called
 */
public record TwoBelts(Carrying ahead, String engine) {

    /** What the second belt is called; the first is as {@link OneBelt}'s. */
    public static final String CLIMATE = "compressor belt";
    public static final String STEERING = "steering pump pulley";

    /** Where the belt furthest ahead runs. */
    public BeltLayout main() {
        return new BeltRuns().main();
    }

    /** And the compressor's, behind it. */
    public BeltLayout climate() {
        return new BeltRuns().climate();
    }

    /** The water pump, the engine's end of both radiator hoses, its pulley turning the fan too. */
    public WaterPump pump() {
        return new WaterPump(ahead, main(), new PumpSizes().two());
    }

    /** What they turn, and what holds it. */
    public TwoBeltAccessories held() {
        return new TwoBeltAccessories(ahead, main(), climate());
    }

    /** The line its water pump's pulley turns about, and a fan on that. */
    public Hinge pumping() {
        return new BeltTurning(ahead, main(), "").about(BeltLayout.What.PUMP);
    }

    /** What of it turns {@code with} the crank. */
    public List<Spinning> turning(final String with) {
        final BeltTurning main = new BeltTurning(ahead, main(), with);
        return List.of(main.of(OneBelt.CRANK, BeltLayout.What.CRANK),
                main.of(OneBelt.TENSIONER, BeltLayout.What.TENSIONER), main.of(OneBelt.PUMP, BeltLayout.What.PUMP),
                main.of(OneBeltAccessories.UPPER_IDLER, BeltLayout.What.UPPER_IDLER),
                main.of(OneBelt.ALTERNATOR, BeltLayout.What.ALTERNATOR),
                main.of(OneBeltAccessories.IDLER, BeltLayout.What.IDLER),
                main.of(STEERING, BeltLayout.What.STEERING),
                new BeltTurning(ahead, climate(), with).of(OneBelt.COMPRESSOR, BeltLayout.What.COMPRESSOR));
    }

    /** How its parts are joined to the engine's, {@code made} saying which goes by a name, and to each other. */
    public List<Connection> joined(final Function<String, Part> made) {
        final Part crankshaft = made.apply(engine + " crankshaft");
        final Part crank = new CrankPulley(ahead, List.of(main(), climate()))
                .part(crankshaft.point("main 1").at());
        final Part block = made.apply(engine + " block");
        final Part pump = pump().part();
        final Part pumping = new OnTheFront(ahead, main())
                .driving(OneBelt.PUMP, main().pump(), pump().size().ahead());
        final List<Connection> joined = new ArrayList<>(List.of(bolted(crankshaft, "main 1", crank, "crank"),
                bolted(block, "crank, front", pump, "cover"),
                bolted(pump, "idler", held().upperIdler(pump().size().foot()), "foot"), turning(pump, pumping)));
        joined.addAll(left(block));
        joined.addAll(right(block));
        final Part belt = held().main().belt(OneBelt.BELT, BeltLayout.What.CRANK, BeltLayout.What.PUMP);
        joined.add(round(crank, "belt", belt, BeltLayout.What.CRANK));
        joined.add(round(pumping, "belt", belt, BeltLayout.What.PUMP));
        joined.add(round(crank, "belt 2", held().climate().belt(CLIMATE, BeltLayout.What.CRANK),
                BeltLayout.What.CRANK));
        return joined;
    }

    private List<Connection> left(final Part block) {
        final TwoBeltAccessories held = held();
        final Part bracket = held.leftBracket();
        final Part alternator = held.alternator();
        final Part steering = held.steeringPump();
        return List.of(bolted(block, "crank, front", bracket, "cover"), bolted(bracket, "held", alternator, "held"),
                bolted(bracket, "held 2", steering, "held"), bolted(bracket, "small", held.idler(), "foot"),
                turning(alternator, held.main().driving(OneBelt.ALTERNATOR, main().alternator(),
                        TwoBeltAccessories.NOSE)),
                turning(steering, held.main().driving(STEERING, main().of(BeltLayout.What.STEERING),
                        TwoBeltAccessories.NOSE)));
    }

    private List<Connection> right(final Part block) {
        final TwoBeltAccessories held = held();
        final Part bracket = held.rightBracket();
        final Part compressor = held.compressor();
        final Part tensioner = held.tensioner();
        return List.of(bolted(block, "crank, front", bracket, "cover"), bolted(bracket, "held", compressor, "held"),
                bolted(bracket, "small", tensioner, "foot"),
                turning(compressor, held.climate().driving(OneBelt.COMPRESSOR, climate().compressor(),
                        TwoBeltAccessories.CLIMATE_NOSE)),
                turning(tensioner, held.main().driving(OneBelt.TENSIONER, main().of(BeltLayout.What.TENSIONER),
                        TwoBeltAccessories.ARM).as(new AccessoryParts.IdlerPulley())));
    }

    private Connection bolted(final Part to, final String at, final Part part, final String on) {
        return new Connection(part.name() + " on the " + to.name(), to, at, part, on, Joining.BOLTED);
    }

    private Connection turning(final Part in, final Part pulley) {
        return new Connection(pulley.name() + " in the " + in.name(), in, "shaft", pulley, "shaft", Joining.HINGE);
    }

    private Connection round(final Part pulley, final String at, final Part belt, final BeltLayout.What what) {
        return new Connection(belt.name() + " round the " + pulley.name(), pulley, at, belt, what.name(),
                Joining.SEATED);
    }
}
