package melons.innocent.powertrain.twelvespeed;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.GearboxParts;
import melons.innocent.powertrain.gearbox.DryClutch;
import melons.innocent.powertrain.gearbox.ShaftBearing;
import melons.innocent.powertrain.gearbox.ToothedRing;
import melons.innocent.powertrain.gearbox.TurnedPart;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's gearbox of twelve gears put together, its clutch on it: every part where it stands with the crank's line
 * at nought and what it is bolted to its engine by at nought along that, ahead more than nought.
 */
public final class TwelveSpeed {

    /** Where it is bolted to its engine, on the crank's line; where its clutch is; and where its flange ends. */
    public static final String ENGINE = "engine";
    public static final String FLYWHEEL = "flywheel";
    public static final String DRIVES = "propeller shaft";
    /** Where its housing is held, the right one or the left one said after it. */
    public static final String HELD = "mount";
    private static final String HOUSING = "clutch housing";
    private static final String CASE = "main case";
    private static final String REAR = "range case";
    private static final String INPUT = "input shaft";
    private static final String LAY = "lay shaft";
    private static final String MAIN = "main shaft";
    private static final String OUTPUT = "output shaft";
    private static final String IDLER = "reverse idler shaft";
    private static final Spot MIDDLE = new Spot(0, 0);
    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final Made PLASTIC = new Made(Material.PLASTIC, false);

    private final GearboxFigures figures;
    private final GearsLaid gears;
    private final Fitted fitted;

    /** It, made to {@code figures}. */
    public TwelveSpeed(final GearboxFigures figures) {
        this.figures = figures;
        this.gears = new GearsLaid(figures, STEEL);
        this.fitted = new Fitted(figures.name());
        cased();
        shafts();
        geared();
        planets();
        clutched();
    }

    /** It, its clutch housing the root. */
    public Platform platform() {
        return fitted.platform("the truck's gearbox");
    }

    /** What it is made to. */
    public GearboxFigures figures() {
        return figures;
    }

    private void cased() {
        final GearboxFigures.Cases cases = figures.cases();
        final CaseEnds cast = new CaseEnds(cases);
        fitted.root(HOUSING, new Shapes(8).joined(List.of(cases.front().form(), cast.belled(), cast.pad(1),
                cast.pad(-1))),
                new GearboxParts.ClutchHousing(), ALUMINIUM);
        fitted.point(HOUSING, ENGINE, at(0));
        final double held = (cases.pads().along().u() + cases.pads().along().v()) / 2;
        fitted.point(HOUSING, HELD + ", right", new Vec3(cases.pads().out().v(), 0, -held));
        fitted.point(HOUSING, HELD + ", left", new Vec3(-cases.pads().out().v(), 0, -held));
        fitted.add(CASE, cases.main().form(), new GearboxParts.GearboxCase(), ALUMINIUM, HOUSING,
                at(cases.main().places().getFirst().at()), Joining.BOLTED);
        fitted.add(REAR, new Shapes(8).joined(List.of(cases.rear().form(), cast.plated())),
                new GearboxParts.RangeCase(), ALUMINIUM, CASE, at(cases.rear().places().getFirst().at()),
                Joining.BOLTED);
        final Vec3 under = new Vec3(0, cases.under(), cases.pan().floor().getLast().u());
        fitted.add("oil pan", cases.pan().part("pan", List.of()).form(), new GearboxParts.GearboxOilPan(), ALUMINIUM,
                CASE, under, Joining.BOLTED);
        final double middle = -(cases.take().u() + cases.take().v()) / 2;
        fitted.add("power take-off cover", cast.cover(middle), new GearboxParts.PowerTakeOffCover(), ALUMINIUM, HOUSING,
                new Vec3(0, cases.under(), middle), Joining.BOLTED);
        fitted.add("shift control", cases.shift().form(), new GearboxParts.ShiftControl(), PLASTIC, HOUSING,
                new Vec3(-cases.shift().side(), 0, -cases.shift().from()), Joining.BOLTED);
    }

    private void shafts() {
        final GearboxFigures.Shafts on = figures.shafts();
        bearing("input shaft bearing", on.front().getFirst(), HOUSING, MIDDLE);
        bearing("lay shaft front bearing", on.front().getLast(), HOUSING, gears.lay());
        bearing("main shaft bearing", on.rear().getFirst(), CASE, MIDDLE);
        bearing("lay shaft rear bearing", on.rear().getLast(), CASE, gears.lay());
        shaft(INPUT, on.input().form(MIDDLE), new GearboxParts.InputShaft(), "input shaft bearing",
                on.front().getFirst(), MIDDLE);
        final GearboxFigures.Rows rows = figures.rows();
        shaft(LAY, new Shapes(8).joined(List.of(on.lay().form(gears.lay()),
                gears.lower(figures.teeth().first(), rows.first(), on.lay()), gears.backLay(on.lay()))),
                new GearboxParts.LayShaft(), "lay shaft front bearing", on.front().getLast(), gears.lay());
        shaft(MAIN, on.main().form(MIDDLE), new GearboxParts.MainShaft(), "main shaft bearing",
                on.rear().getFirst(), MIDDLE);
        fitted.add(IDLER, on.idler().form(gears.idle()), new GearboxParts.LayShaft(), STEEL, CASE,
                at(gears.idle(), on.idler().to()), Joining.SEATED);
    }

    private void bearing(final String name, final ShaftBearing bearing, final String in, final Spot axis) {
        fitted.add(name, bearing.form(axis), new GearboxParts.ShaftBearing(), STEEL, in, at(axis, bearing.from()),
                Joining.SEATED);
    }

    private void shaft(final String name, final Mesh form, final Leaf<?> kind,
                       final String in, final ShaftBearing bearing, final Spot axis) {
        fitted.add(name, form, kind, STEEL, in, at(axis, (bearing.from() + bearing.to()) / 2), Joining.HINGE);
    }

    private void geared() {
        final GearboxTeeth teeth = figures.teeth();
        final GearboxFigures.Rows rows = figures.rows();
        final TurnedPart input = figures.shafts().input();
        final TurnedPart main = figures.shafts().main();
        final TurnedPart lay = figures.shafts().lay();
        free("slower splitter gear", gears.upper(teeth.slow(), rows.slow(), input, GearsLaid.Dogs.BEHIND), INPUT,
                rows.slow());
        free("quicker splitter gear", gears.upper(teeth.quick(), rows.quick(), input, GearsLaid.Dogs.BOTH), INPUT,
                rows.quick());
        free("middle gear", gears.upper(teeth.second(), rows.second(), main, GearsLaid.Dogs.AHEAD), MAIN,
                rows.second());
        free("low gear", gears.upper(teeth.first(), rows.first(), main, GearsLaid.Dogs.BEHIND), MAIN, rows.first());
        free("reverse gear", gears.backMain(main), MAIN, rows.reverse());
        fixed("slower splitter gear, lay", gears.lower(teeth.slow(), rows.slow(), lay), rows.slow());
        fixed("quicker splitter gear, lay", gears.lower(teeth.quick(), rows.quick(), lay), rows.quick());
        fixed("middle gear, lay", gears.lower(teeth.second(), rows.second(), lay), rows.second());
        fitted.add("reverse idler gear", gears.idler(figures.shafts().idler()), new GearboxParts.ReverseIdlerGear(),
                STEEL, IDLER, at(gears.idle(), rows.reverse().u()), Joining.HINGE);
        final List<TurnedPart> sleeves = figures.shafts().sleeves();
        sleeve("splitter sleeve", sleeves.get(0), INPUT);
        sleeve("middle sleeve", sleeves.get(1), MAIN);
        sleeve("low and reverse sleeve", sleeves.get(2), MAIN);
    }

    private void free(final String name, final Mesh form, final String on, final Spot along) {
        fitted.add(name, form, new GearboxParts.ShaftGear(), STEEL, on, at(along.u()), Joining.HINGE);
    }

    private void fixed(final String name, final Mesh form, final Spot along) {
        fitted.add(name, form, new GearboxParts.ShaftGear(), STEEL, LAY, at(gears.lay(), along.u()), Joining.SEATED);
    }

    private void sleeve(final String name, final TurnedPart sleeve, final String on) {
        fitted.add(name, sleeve.form(MIDDLE), new GearboxParts.ShiftSleeve(), STEEL, on, at(sleeve.from()),
                Joining.SPLINED);
    }

    private void planets() {
        final GearboxFigures.Range range = figures.range();
        final TurnedPart main = figures.shafts().main();
        fitted.add("sun gear", gears.sun(main), new GearboxParts.SunGear(), STEEL, MAIN, at(range.teeth().u()),
                Joining.SPLINED);
        bearing("output shaft bearing", range.bearing(), REAR, MIDDLE);
        final List<Mesh> carrier = new ArrayList<>(gears.pins());
        carrier.add(range.carrier().form(MIDDLE));
        carrier.add(range.output().form(MIDDLE));
        shaft(OUTPUT, new Shapes(8).joined(carrier), new GearboxParts.OutputShaft(), "output shaft bearing",
                range.bearing(), MIDDLE);
        for (int i = 0; i < figures.teeth().planets().count(); i++) {
            fitted.add("planet gear " + (i + 1), gears.planet(i), new GearboxParts.PlanetGear(), STEEL, OUTPUT,
                    at(gears.orbit(i), range.teeth().u()), Joining.HINGE);
        }
        final ToothedRing ring = new ToothedRing(figures.teeth().planets().ring(), range.module(),
                figures.rows().slack(), range.ring());
        fitted.add("ring gear", new Shapes(8).joined(List.of(ring.form(range.teeth().u(), range.teeth().v(),
                gears.ringTurned()), range.back().form(MIDDLE))), new GearboxParts.RingGear(), STEEL, "planet gear 1",
                at(gears.orbit(0), range.teeth().v()), Joining.SEATED);
        sleeve("range sleeve", range.sleeve(), OUTPUT);
        fitted.add("output flange", range.flange().form(MIDDLE), new GearboxParts.OutputFlange(), STEEL, OUTPUT,
                at(range.bearing().to()), Joining.SPLINED);
        fitted.point("output flange", DRIVES, at(range.end()));
    }

    private void clutched() {
        final GearboxFigures.Clutch clutch = figures.clutch();
        final DryClutch made = new DryClutch(clutch.size(), clutch.face(), 72);
        fitted.add("clutch release", clutch.release().form(MIDDLE), new GearboxParts.ClutchRelease(), ALUMINIUM,
                HOUSING, at(clutch.release().to()), Joining.BOLTED);
        fitted.add("clutch disc", made.disc(), new GearboxParts.ClutchDisc(), STEEL, INPUT,
                at(clutch.face() + clutch.size().along().v()), Joining.SPLINED);
        fitted.add("clutch pressure plate", made.pressing(), new GearboxParts.ClutchPressurePlate(), IRON,
                "clutch disc", at(clutch.face() + clutch.size().thick()), Joining.SEATED);
        fitted.point("clutch pressure plate", FLYWHEEL, at(clutch.face()));
    }

    /** The place {@code along} behind the engine, on the crank's line, or on {@code axis}. */
    private Vec3 at(final double along) {
        return at(MIDDLE, along);
    }

    private Vec3 at(final Spot axis, final double along) {
        return new Vec3(axis.u(), axis.v(), -along);
    }
}
