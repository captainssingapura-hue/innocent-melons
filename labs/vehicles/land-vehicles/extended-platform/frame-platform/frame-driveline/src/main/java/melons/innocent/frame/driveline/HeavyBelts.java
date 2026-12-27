package melons.innocent.frame.driveline;

import melons.innocent.frame.axles.InFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.ArrayList;
import java.util.List;

/**
 * All that is on the heavy pickup's engine's front and turned from its crank, by two belts, as that engine is sold
 * with: one for the alternator, the water pump and the steering pump, and a short one behind it for the air
 * conditioning's compressor alone.
 *
 * @param engine the engine, where it is
 */
public record HeavyBelts(EngineInFrame engine) {

    /** What the second belt is called; the first is as the light pickup's. */
    public static final String CLIMATE = "compressor belt";
    static final String STEERING = "steering pump pulley";

    /** Where the belt furthest ahead runs. */
    BeltLayout main() {
        return new PickupBelts().heavy();
    }

    /** And the compressor's, behind it. */
    BeltLayout climate() {
        return new PickupBelts().climate();
    }

    /** The water pump, the engine's end of both radiator hoses, its pulley turning the fan too. */
    WaterPump pump() {
        return new WaterPump(engine.ahead(), main(), new PickupPumps().heavy());
    }

    HeavyAccessories held() {
        return new HeavyAccessories(engine.ahead(), main(), climate());
    }

    /** How its parts are joined to the engine {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final Part crankshaft = made.named(engine.engine().name() + " crankshaft");
        final Part crank = new CrankPulley(engine.ahead(), List.of(main(), climate()))
                .part(crankshaft.point("main 1").at());
        final Part block = made.named(engine.engine().name() + " block");
        final Part pump = pump().part();
        final Part pumping = new OnTheFront(engine.ahead(), main())
                .driving(BeltDriven.PUMP, main().pump(), pump().size().ahead());
        final List<Connection> joined = new ArrayList<>(List.of(bolted(crankshaft, "main 1", crank, "crank"),
                bolted(block, "crank, front", pump, "cover"),
                bolted(pump, "idler", held().upperIdler(pump().size().foot()), "foot"), turning(pump, pumping)));
        joined.addAll(left(block));
        joined.addAll(right(block));
        final Part belt = held().main().belt(BeltDriven.BELT, BeltLayout.What.CRANK, BeltLayout.What.PUMP);
        joined.add(round(crank, "belt", belt, BeltLayout.What.CRANK));
        joined.add(round(pumping, "belt", belt, BeltLayout.What.PUMP));
        joined.add(round(crank, "belt 2", held().climate().belt(CLIMATE, BeltLayout.What.CRANK),
                BeltLayout.What.CRANK));
        return joined;
    }

    private List<Connection> left(final Part block) {
        final HeavyAccessories held = held();
        final Part bracket = held.leftBracket();
        final Part alternator = held.alternator();
        final Part steering = held.steeringPump();
        return List.of(bolted(block, "crank, front", bracket, "cover"), bolted(bracket, "held", alternator, "held"),
                bolted(bracket, "held 2", steering, "held"), bolted(bracket, "small", held.idler(), "foot"),
                turning(alternator, held.main().driving(BeltDriven.ALTERNATOR, main().alternator(),
                        HeavyAccessories.NOSE)),
                turning(steering, held.main().driving(STEERING, main().of(BeltLayout.What.STEERING),
                        HeavyAccessories.NOSE)));
    }

    private List<Connection> right(final Part block) {
        final HeavyAccessories held = held();
        final Part bracket = held.rightBracket();
        final Part compressor = held.compressor();
        final Part tensioner = held.tensioner();
        return List.of(bolted(block, "crank, front", bracket, "cover"), bolted(bracket, "held", compressor, "held"),
                bolted(bracket, "small", tensioner, "foot"),
                turning(compressor, held.climate().driving(BeltDriven.COMPRESSOR, climate().compressor(),
                        HeavyAccessories.CLIMATE_NOSE)),
                turning(tensioner, held.main().driving(BeltDriven.TENSIONER, main().of(BeltLayout.What.TENSIONER),
                        HeavyAccessories.ARM).as(new AccessoryParts.IdlerPulley())));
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
