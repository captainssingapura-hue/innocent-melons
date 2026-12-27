package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.FoldedCover;
import melons.innocent.extended.engine.HalfRound;
import melons.innocent.extended.engine.OilTray;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What is outside a diesel, put on the rest of it: on the plate behind its block its oil pump, its air compressor and
 * its fuel pump, each turned by its gear; on its crank its flywheel, and the ring its starter turns that by; and what
 * closes it in: the housing round its flywheel and its gears, its starter on that, the cover over those behind its
 * head, the cover on its block's front, its oil pan and the cover over its valves. Made once and its parts kept.
 */
public final class OutsideParts {

    private final OutsideFigures figures;
    private final GearLayout layout;
    private final Part fuel;
    private final List<Part> turning = new ArrayList<>();
    private final List<Connection> joined = new ArrayList<>();

    /** It, made to {@code figures}, on the rest of the engine, whose gears are where {@code layout} says. */
    OutsideParts(final OutsideFigures figures, final GearLayout layout, final BottomEnd bottom, final TopEnd top,
                 final GearTrain gears) {
        this.figures = figures;
        this.layout = layout;
        this.fuel = driven(gears);
        final Part wheel = figures.wheel().part(called("flywheel"), layout.gears().levels().outer().from());
        final Part ring = figures.wheel().ring(called("starter ring"), layout.gears().levels().outer().from());
        join(gears.crank(), "rear", wheel, "front", Joining.BOLTED);
        join(wheel, "ring", ring, "front", Joining.SEATED);
        turning.addAll(List.of(wheel, ring));
        final RearCase rear = new RearCase(new GearRound(layout), figures.rear());
        final Part housing = rear.housing(called("flywheel housing"));
        join(gears.plate(), "case", housing, "plate", Joining.BOLTED);
        join(housing, "starter", figures.start().part(called("starter"), figures.rear().seat().at(),
                figures.rear().seat().face(), figures.beside()), "flange", Joining.BOLTED);
        join(top.head(), "rear", rear.cover(called("gear cover")), "head", Joining.BOLTED);
        final Part block = bottom.platform().root();
        join(block, "crank, front", front(), "block", Joining.BOLTED);
        join(block, "sump", sump(), "block", Joining.BOLTED);
        join(top.housing(), "top", cover(), "housing", Joining.BOLTED);
    }

    /** How its parts are joined, to each other and to the rest of the engine. */
    public List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return joined.stream().anyMatch(on -> on.carried() == part && !part.is(new EngineParts.AccessoryGear()));
    }

    /** Whether {@code part} is one of those that turn with the crank. */
    public boolean moves(final Part part) {
        return turning.stream().anyMatch(p -> p == part);
    }

    /** What presses its fuel. */
    Part fuel() {
        return fuel;
    }

    /** What its gears drive, each on their plate, its gear on its shaft; the fuel pump. */
    private Part driven(final GearTrain gears) {
        final OutsideFigures.Driven made = figures.driven();
        final GearFigures.Levels levels = layout.gears().levels();
        final Part plate = gears.plate();
        final Vec3 ahead = new Vec3(0, 0, 1);
        final double thick = layout.gears().plate().thick();
        final Part oil = made.oil().part(called("oil pump"), plate.point("oil pump").at(), made.deep(),
                -thick - levels.outer().to(), -thick - levels.outer().from() + made.past());
        final Part air = made.air().part(called("air compressor"), plate.point("compressor").at(), ahead,
                left(made.leaning()), -levels.middle().to(), made.past() - levels.middle().from());
        final Part pump = made.fuel().part(called("fuel pump"), plate.point("fuel pump").at(), ahead,
                left(made.tilt()), -levels.middle().to(), made.past() - levels.middle().from());
        join(plate, "oil pump", oil, "foot", Joining.BOLTED);
        join(plate, "compressor", air, "foot", Joining.BOLTED);
        join(plate, "fuel pump", pump, "foot", Joining.BOLTED);
        join(oil, "gear", gears.oil(), "front", Joining.HINGE);
        join(air, "gear", gears.compressor(), "front", Joining.HINGE);
        join(pump, "gear", gears.fuel(), "front", Joining.HINGE);
        return pump;
    }

    /** What closes its block ahead: as wide as that, holed for the crank's nose, a lip round the hole. */
    private Part front() {
        final OutsideFigures.Front cover = figures.front();
        final Casting.Sides sides = layout.plan().figures().casting().sides();
        final double face = layout.plan().figures().length();
        final List<Spot> right = List.of(new Spot(sides.skirt(), -sides.foot()),
                new Spot(sides.skirt(), sides.shoulder()), new Spot(sides.half(), sides.neck()),
                new Spot(sides.half(), cover.high()));
        final List<Spot> outline = new ArrayList<>(right);
        right.reversed().forEach(s -> outline.add(new Spot(-s.u(), s.v())));
        final int round = figures.wheel().round();
        final Mesh form = new Shapes(round).joined(List.of(new Plate(outline,
                List.of(new Outlines(round).circle(new Spot(0, 0), cover.hole())),
                new Vec3(0, 0, face + cover.thick() / 2), new Vec3(1, 0, 0), HeadPlan.UP, cover.thick()).mesh(),
                new Sleeve(new Vec3(0, 0, face + cover.thick() + cover.lip().v() / 2), HeadPlan.ALONG,
                        cover.lip().v(), cover.hole() + cover.lip().u(), cover.hole(), round).mesh()));
        return new Part(called("front cover"), Group.COVERS, false,
                List.of(new Point("block", new Vec3(0, 0, face))), form, cover.made())
                .as(new EngineParts.FrontCover());
    }

    private Part sump() {
        final DieselFigures engine = layout.plan().figures();
        final Casting.Sides sides = engine.casting().sides();
        final Casting.Rail rail = engine.casting().rail();
        return new OilTray(2 * sides.skirt(), -sides.foot(), figures.sump().floor(), figures.sump().thick(),
                Optional.of(new OilTray.Rim(rail.out(), figures.sump().rim(), new BlockWalls(engine).bolts(),
                        rail.hole())), figures.sump().made()).part(called("oil pan"),
                List.of(new Point("block", new Vec3(0, -sides.foot(), engine.length() / 2))));
    }

    /** What closes its head, on the camshafts' housing and round what of them goes on out to their gears. */
    private Part cover() {
        final OutsideFigures.Cover cover = figures.cover();
        final double half = layout.plan().top().housing().half() + cover.thick();
        final double foot = layout.camshaft(true).at().v();
        final double end = layout.plan().figures().length();
        final double top = foot + cover.high();
        final List<Spot> section = List.of(new Spot(half, foot), new Spot(half, foot + cover.straight()),
                new Spot(half - cover.lean(), top), new Spot(cover.lean() - half, top),
                new Spot(-half, foot + cover.straight()), new Spot(-half, foot));
        final List<Spot> behind = new ArrayList<>(section);
        for (final boolean in : List.of(true, false)) {
            final double at = layout.camshaft(in).at().u();
            new HalfRound(layout.plan().top().cams().journal().u() + cover.thick()).over().reversed()
                    .forEach(s -> behind.add(new Spot(at + s.u(), foot + s.v())));
        }
        final FoldedCover.Filler filler = new FoldedCover.Filler(new Spot(-half / 2, top), cover.along(),
                cover.filler().u(), cover.filler().v());
        return new Part(called("cylinder head cover"), Group.COVERS, false,
                List.of(new Point("housing", new Vec3(0, foot, end / 2))),
                new FoldedCover(section, behind, 0, end, cover.thick(), Optional.of(filler)).mesh(new Upright(), 24),
                cover.made()).as(new EngineParts.HeadCover());
    }

    /** What is drawn across and up as the engine stands. */
    private record Upright() implements FoldedCover.Laid {
        @Override
        public Vec3 at(final Spot spot, final double along) {
            return new Vec3(spot.u(), spot.v(), along);
        }

        @Override
        public Vec3 way(final Spot spot) {
            return new Vec3(spot.u(), spot.v(), 0);
        }
    }

    /** {@code degrees} from straight up, to the left. */
    private Vec3 left(final double degrees) {
        final double turn = Math.toRadians(degrees);
        return new Vec3(-Math.sin(turn), Math.cos(turn), 0);
    }

    private String called(final String what) {
        return layout.plan().figures().name() + " " + what;
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
