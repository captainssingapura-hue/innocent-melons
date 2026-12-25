package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.stores.Battery;
import melons.innocent.extended.stores.BatteryBox;
import melons.innocent.extended.stores.HoldingStraps;
import melons.innocent.extended.stores.Neck;
import melons.innocent.extended.stores.Tank;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.model.DippedBar;
import melons.innocent.frame.model.HungTray;
import melons.innocent.frame.model.RingHanger;
import melons.innocent.frame.model.TankCradle;
import melons.innocent.frame.spec.Crossmember;
import melons.innocent.frame.spec.HungMounts;
import melons.innocent.frame.spec.HungRing;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * What a truck carries to run on: on each side a round tank of diesel in its two cradles, strapped down; on the left
 * behind the front wheel the fluid its exhaust is cleaned with; under the left rail its air, in a long tank and a
 * short; and between the rails behind the cab four batteries in their box. All of it empty but for the batteries.
 *
 * <p>Sellers list for such a truck: a diesel tank 25 in across and 60 long, for 120 gallons, of aluminium an eighth of
 * an inch thick; the fluid's 570 mm long, 375 wide and 599 high, for 23 gallons; an air tank 9.5 in across and 54 long;
 * a box for four batteries 27.25 in wide and 10 high; and batteries of 13 in by 6.75 by 9.5. The short air tank is as
 * long as the brakes' law wants with the other. Where each is, is chosen.
 *
 * @param frame the frame they are on
 */
public record TruckTanks(TruckFrame frame) {

    /** What its parts are called. */
    public static final String DIESEL = "diesel tank";
    public static final String FLUID = "exhaust fluid tank";
    public static final String AIR = "air tank";
    public static final String BOX = "battery box";
    private static final double INCH = 2.54;
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Made STEEL = new Made(Material.STEEL, true);
    /** How long the tanks are. */
    private static final double DIESEL_LONG = 60 * INCH;
    private static final double AIR_LONG = 54 * INCH;
    private static final double AIR_SHORT = 32 * INCH;
    /** The fluid's tank: how long it is, how wide and how high, its cap too, and how much of that is it. */
    private static final Vec3 FLUID_SIZE = new Vec3(37.5, 59.9, 57);
    private static final double CAP = 3.5;
    /** The straps: how thick, and how far off what they are round. */
    private static final double THICK = 0.25;
    private static final double OFF = 0.05;
    /** The room for the pads the fluid's tank stands on, and for the heads of its bracket's bolts behind it. */
    private static final double PAD = 0.3;
    private static final double HEADS = 1.2;
    private static final int COUNT = 4;

    /** Whether there is room for more than the fluid's tank: {@link HungMounts}. */
    private boolean all() {
        return !hung().cradles().isEmpty();
    }

    /** The right diesel tank; the left one is its mirror. */
    public Tank diesel() {
        final HungMounts.Cradle by = hung().cradles().getFirst();
        final double along = (by.along() + hung().cradles().getLast().along()) / 2;
        final Vec3 middle = new Vec3(by.at().out(), by.at().up(), along);
        final Vec3 out = new Vec3(Math.cos(Math.toRadians(48)), Math.sin(Math.toRadians(48)), 0);
        return new Tank(DIESEL, middle, DIESEL_LONG, new Section(2 * by.round(), 2 * by.round(), 2), 4, INCH / 8,
                new Made(Material.ALUMINIUM, true), List.of(new Neck(middle.plus(out.times(by.round()))
                .plus(new Vec3(0, 0, DIESEL_LONG / 2 - 14)), out, 4.6, 4.5, true)));
    }

    /** The right one's two straps. */
    HoldingStraps dieselStraps() {
        final HungMounts.Cradle by = hung().cradles().getFirst();
        final double reach = by.round() + OFF + THICK / 2;
        final double from = by.arc().from() - 7;
        final double to = by.arc().to() + 7 - 360;
        final int steps = 48;
        return new HoldingStraps(DIESEL + " straps", IntStream.rangeClosed(0, steps).mapToObj(k -> Math.toRadians(
                from + (to - from) * k / steps)).map(a -> new Spot(by.at().out() + reach * Math.cos(a), by.at().up()
                + reach * Math.sin(a))).toList(), hung().cradles().stream().map(HungMounts.Cradle::along).toList(), 5,
                THICK, 2.6);
    }

    /** The tank of what the exhaust is cleaned with. */
    public Tank fluid() {
        final double high = FLUID_SIZE.y() - CAP;
        final Vec3 middle = new Vec3(-out(), hung().tray().up() + PAD + high / 2, hung().tray().along());
        return new Tank(FLUID, middle, FLUID_SIZE.z(), new Section(FLUID_SIZE.x(), high, 7), 5, 0.6,
                new Made(Material.PLASTIC, true), List.of(new Neck(middle.plus(new Vec3(-8, high / 2,
                FLUID_SIZE.z() / 2 - 11)), UP, 3.4, CAP, true)));
    }

    /** Its two straps. */
    HoldingStraps fluidStraps() {
        final double far = -out() - FLUID_SIZE.x() / 2 - OFF - THICK / 2;
        final double top = fluid().middle().y() + (FLUID_SIZE.y() - CAP) / 2 + OFF + THICK / 2;
        final double near = -tray().face() - 0.9;
        final List<Spot> over = new Bends(List.of(new Vec3(near, top, 0), new Vec3(far, top, 0),
                new Vec3(far, hung().tray().up() + 2, 0)), 4).course().through().stream()
                .map(p -> new Spot(p.x(), p.y())).toList();
        final double along = hung().tray().along();
        return new HoldingStraps(FLUID + " straps", over, List.of(along + 7, along - 15), 4, THICK, 4);
    }

    /** The air tanks, the long one first. */
    public List<Tank> air() {
        return all() ? List.of(air("long ", 0, AIR_LONG), air("short ", 2, AIR_SHORT)) : List.of();
    }

    private Tank air(final String which, final int first, final double length) {
        final HungRing by = hung().rings().get(first);
        final Vec3 middle = new Vec3(by.side() * by.at().out(), by.at().up(), (by.along() + hung().rings()
                .get(first + 1).along()) / 2);
        final Vec3 end = new Vec3(0, 0, length / 2);
        return new Tank(which + AIR, middle, length, new Section(2 * by.round(), 2 * by.round(), 2), 5, 0.25, STEEL,
                List.of(new Neck(middle.minus(UP.times(by.round())), UP.times(-1), 0.9, 1.6, false),
                        new Neck(middle.plus(end), end, 1.3, 1.4, false),
                        new Neck(middle.minus(end), end.times(-1), 1.3, 1.4, false)));
    }

    /** The batteries' box, and they in it. */
    public BatteryBox box() {
        final List<Crossmember> by = bearers();
        return new BatteryBox(BOX, new Vec3(0, frame.middle() + by.getFirst().high() / 2 + OFF,
                (by.getFirst().along() + by.getLast().along()) / 2), COUNT, new Battery.Size(), 0.25, 0.15);
    }

    /** How all of it is joined to the truck {@code made} so far. */
    List<Connection> joined(final Platform made) {
        final InFrame in = new InFrame(made);
        final List<Connection> joined = new ArrayList<>(fluidJoined(in));
        if (all()) {
            joined.addAll(dieselJoined(in));
            for (int k = 0; k < air().size(); k++) {
                joined.addAll(airJoined(in, air().get(k), hung().rings().subList(2 * k, 2 * k + 2)));
            }
        }
        if (!bearers().isEmpty()) {
            joined.addAll(boxJoined(in));
        }
        return joined;
    }

    private List<Connection> dieselJoined(final InFrame in) {
        final Map<String, Vec3> under = new LinkedHashMap<>();
        final Map<String, Vec3> over = new LinkedHashMap<>();
        for (final HungMounts.Cradle by : hung().cradles()) {
            under.put(by.name(), new Vec3(by.at().out(), by.at().up() - by.round(), by.along()));
            over.put(by.name(), new Vec3(by.at().out(), by.at().up() + by.round(), by.along()));
        }
        final Part tank = diesel().part(new ServiceParts.FuelTank(), true, under);
        final Part straps = dieselStraps().part(new ServiceParts.FuelTankStraps(), true, over);
        final List<Connection> joined = new ArrayList<>();
        for (final HungMounts.Cradle by : hung().cradles()) {
            joined.add(on(in.named(by.name()), TankCradle.TANK, tank, by.name(), Joining.SEATED));
            joined.add(on(in.named(by.name()), TankCradle.STRAP, straps, by.name(), Joining.BOLTED));
        }
        return joined;
    }

    private List<Connection> fluidJoined(final InFrame in) {
        final Part tray = in.named(hung().tray().name());
        final Vec3 foot = tray.point(HungTray.TANK).at();
        final Part tank = fluid().part(new ServiceParts.ExhaustFluidTank(), false,
                Collections.singletonMap("foot", foot));
        final Part straps = fluidStraps().part(new ServiceParts.ExhaustFluidTankStraps(), false,
                Collections.singletonMap("tray", foot));
        return List.of(on(tray, HungTray.TANK, tank, "foot", Joining.SEATED),
                on(tray, HungTray.TANK, straps, "tray", Joining.BOLTED));
    }

    private List<Connection> airJoined(final InFrame in, final Tank tank, final List<HungRing> rings) {
        final Map<String, Vec3> held = new LinkedHashMap<>();
        rings.forEach(r -> held.put(r.name(), new Vec3(tank.middle().x(), tank.middle().y(), r.along())));
        final Part part = tank.part(new ServiceParts.AirTank(), false, held);
        return rings.stream().map(r -> on(in.named(r.name()), RingHanger.HELD, part, r.name(), Joining.SEATED))
                .toList();
    }

    private List<Connection> boxJoined(final InFrame in) {
        final BatteryBox box = box();
        final Map<String, Vec3> held = new LinkedHashMap<>();
        bearers().forEach(b -> held.put(b.name(), new Vec3(0, frame.middle() + b.high() / 2, b.along())));
        final Part part = box.part(held);
        final List<Connection> joined = new ArrayList<>();
        bearers().forEach(b -> joined.add(on(in.named(b.name()), DippedBar.REST, part, b.name(), Joining.BOLTED)));
        for (final Battery battery : box.batteries()) {
            final Part made = battery.part();
            joined.add(on(part, battery.name(), made, Battery.FOOT, Joining.SEATED));
            joined.add(on(made, Battery.PLATES, battery.inside(), Battery.FOOT, Joining.SEATED));
        }
        joined.add(on(part, BatteryBox.LID, box.lidPart(), BatteryBox.LID, Joining.SEATED));
        return joined;
    }

    private Connection on(final Part carrier, final String at, final Part carried, final String to,
                          final Joining how) {
        return new Connection(carried.name() + " on the " + carrier.name(), carrier, at, carried, to, how);
    }

    /** How far out the middle of the fluid's tank is: against its bracket's plate. */
    private double out() {
        return tray().face() + HEADS + FLUID_SIZE.x() / 2;
    }

    private HungTray tray() {
        return new HungTray(frame, hung().tray());
    }

    private List<Crossmember> bearers() {
        return frame.dipped().stream().filter(b -> hung().bearers().contains(b.along())).toList();
    }

    private HungMounts hung() {
        return frame.hung();
    }
}
