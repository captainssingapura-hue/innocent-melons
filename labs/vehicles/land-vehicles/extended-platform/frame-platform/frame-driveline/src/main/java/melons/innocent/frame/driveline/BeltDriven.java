package melons.innocent.frame.driveline;

import melons.innocent.frame.axles.InFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.AccessoryParts;

import java.util.List;

/**
 * All that is on the light pickup's engine's front and turned from its crank: a pulley on the crank's nose, one belt
 * round it, the alternator, the water pump and the air conditioning's compressor, three pulleys that press on its
 * back, and what holds them, bolted to the timing cover. The heavy one's are {@link HeavyBelts}.
 *
 * @param engine the engine, where it is
 */
public record BeltDriven(EngineInFrame engine) {

    /** What the belt is called. */
    public static final String BELT = "accessory belt";
    /** What else of it turns is called. */
    static final String CRANK = CrankPulley.NAME;
    static final String PUMP = "water pump pulley";
    static final String ALTERNATOR = "alternator pulley";
    static final String COMPRESSOR = "compressor pulley";
    static final String TENSIONER = "tensioner pulley";

    /** Where the belt runs. */
    BeltLayout layout() {
        return new PickupBelts().light();
    }

    /** The water pump, the engine's end of both radiator hoses. */
    WaterPump pump() {
        return new WaterPump(engine.ahead(), layout(), new PickupPumps().light());
    }

    /** How its parts are joined to the engine {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final Accessories held = new Accessories(engine.ahead(), layout());
        final Part cover = made.named(engine.engine().name() + " timing cover");
        final Part crankshaft = made.named(engine.engine().name() + " crankshaft");
        final Part crank = new CrankPulley(engine.ahead(), List.of(layout())).part(crankshaft.point("main 1").at());
        final Part right = held.bracket(true);
        final Part left = held.bracket(false);
        final Part pump = pump().part();
        final OnTheFront front = new OnTheFront(engine.ahead(), layout());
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
                turning(alternator, front.driving(ALTERNATOR, layout().alternator(), Accessories.NOSE)),
                turning(compressor, front.driving(COMPRESSOR, layout().compressor(), Accessories.NOSE)),
                turning(tensioner, front.driving(TENSIONER, layout().of(BeltLayout.What.TENSIONER), Accessories.ARM)
                        .as(new AccessoryParts.IdlerPulley())),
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
