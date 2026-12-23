package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.belts.RibbedBelt;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.glm.core.Carrying;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * All that is on the engine's front and turned from its crank: a pulley on the crank's nose, one belt round it, the
 * alternator, the water pump and the air conditioning's compressor, three pulleys that press on its back, and what
 * holds them, bolted to the timing cover.
 *
 * @param engine the engine, where it is
 */
public record BeltDriven(EngineInFrame engine) {

    /** What the belt is called. */
    public static final String BELT = "accessory belt";
    private static final double NOSE = 5;

    /** Where the belt runs. */
    BeltLayout layout() {
        return new BeltLayout();
    }

    /** The water pump, the engine's end of both radiator hoses. */
    WaterPump pump() {
        return new WaterPump(engine.ahead(), layout());
    }

    /** How its parts are joined to the engine {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final Accessories held = new Accessories(engine.ahead(), layout());
        final Part cover = made.named(engine.engine().name() + " timing cover");
        final Part crankshaft = made.named(engine.engine().name() + " crankshaft");
        final Part crank = crank(crankshaft.point("main 1").at());
        final Part right = held.bracket(true);
        final Part left = held.bracket(false);
        final Part pump = pump().part();
        final Part belt = belt();
        return List.of(bolted(crankshaft, "main 1", crank, "crank"), bolted(cover, "crank", right, "cover"),
                bolted(cover, "crank", left, "cover"), bolted(cover, "crank", pump, "cover"),
                bolted(right, "held", held.alternator(), "held"), bolted(right, "small", held.idler(), "foot"),
                bolted(left, "held", held.compressor(), "held"), bolted(left, "small", held.tensioner(), "foot"),
                bolted(pump, "idler", held.upperIdler(WaterPump.FOOT), "foot"),
                new Connection(BELT + " on the crank's pulley", crank, "belt", belt, "crank", Joining.SEATED),
                new Connection(BELT + " on the water pump's", pump, "belt", belt, "pump", Joining.SEATED));
    }

    private Connection bolted(final Part to, final String at, final Part part, final String on) {
        return new Connection(part.name() + " on the " + to.name(), to, at, part, on, Joining.BOLTED);
    }

    /** The crank's pulley, held on its nose, {@code main} where the first of its bearings is. */
    private Part crank(final Vec3 main) {
        final Carrying ahead = engine.ahead();
        final OnTheFront front = new OnTheFront(ahead);
        final double back = main.minus(ahead.at(new Vec3(0, 0, 0))).dot(ahead.way(OnTheFront.AHEAD));
        final Vec3 middle = front.at(layout().crank().at(), BeltLayout.AHEAD);
        final Vec3 nose = new Vec3(0, 0, NOSE + 0.03);
        final Shapes shapes = new Shapes(32);
        return front.part("crank pulley", Material.STEEL, true, front.named("crank", new Vec3(0, 0, back), "belt",
                middle), shapes.joined(List.of(shapes.drum(nose, middle.plus(new Vec3(0, 0, 0.8)), 3.6),
                front.pulley(layout().crank(), 2.9))));
    }

    private Part belt() {
        final OnTheFront front = new OnTheFront(engine.ahead());
        return front.part(BELT, Material.RUBBER, true, front.named("crank", front.at(layout().crank().at(),
                BeltLayout.AHEAD), "pump", front.at(layout().pump().at(), BeltLayout.AHEAD)),
                new RibbedBelt(layout().line(), BeltLayout.WIDE, BeltLayout.THICK).mesh(BeltLayout.AHEAD));
    }
}
