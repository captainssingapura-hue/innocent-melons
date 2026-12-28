package melons.innocent.frame.truck.spec;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.frame.existences.FrameParts;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * What a truck's tanks and its batteries are carried by: two cradles out from each rail for a round tank of diesel; on
 * the left behind the front wheel a tray for the fluid its exhaust is cleaned with; rings under the left rail for its
 * air tanks; and for its batteries' box two bars across between the rails behind the cab, or, where a body lies on
 * those, another tray on the left. In centimetres.
 *
 * <p>A seller's tank for such a truck is 25 in across and 60 long; and another's box for four batteries is said to be
 * behind the cab, in the frame. Where along the frame each is, and what shape its bracket, is chosen: the diesel close
 * behind where the exhaust's pipe goes in under the rail, and so on the left, as far back.
 *
 * @param cradles  what holds the diesel tanks, said as on the right, the front one first
 * @param rings    what holds the air tanks, two for each, from the front
 * @param tray     what holds the fluid's tank
 * @param beside   what holds the batteries' box, where that is beside a rail
 * @param bearers  where the bars under the batteries' box are along the frame, the front one first
 */
public record HungMounts(List<Cradle> cradles, List<HungRing> rings, Tray tray, Optional<Tray> beside,
                         List<Double> bearers) {

    /** The least far behind the front axle the first driven one is for all of it to have room. */
    private static final double LONG = 500;
    /** How far the bars under the batteries are from the middle of their box, and how much room that wants. */
    private static final double BEARER = 24;
    private static final double ROOM = 120;

    public HungMounts {
        cradles = List.copyOf(cradles);
        rings = List.copyOf(rings);
        bearers = List.copyOf(bearers);
    }

    /**
     * The long tractor's: its first driven axle at {@code axle}, its crossmembers {@code across}, from the front; its
     * batteries between the first two if that is {@code open} above, else behind the left tank. A shorter one has but
     * the fluid's tray: its own tanks are not worked out.
     */
    public HungMounts(final double axle, final List<Double> across, final boolean open) {
        this(-axle < LONG ? List.of() : List.of(new Cradle("front", -252), new Cradle("rear", -344)),
                -axle < LONG ? List.of() : List.of(new AirRing("front long", -215).ring(),
                        new AirRing("rear long", -302).ring(), new AirRing("front short", -360).ring(),
                        new AirRing("rear short", -405).ring()),
                new Tray("exhaust fluid tank bracket", new FrameParts.ExhaustFluidTankBracket(), -123.5, 44, 38, 82,
                        97.5),
                -axle < LONG || open ? Optional.empty() : Optional.of(new Tray("battery tray",
                        new FrameParts.BatteryTray(), -452, 74, 70, 82, 97.5)),
                -axle < LONG || !open || across.get(0) - across.get(1) < ROOM ? List.of()
                        : List.of((across.get(0) + across.get(1)) / 2 + BEARER,
                                (across.get(0) + across.get(1)) / 2 - BEARER));
    }

    /** Its trays. */
    public List<Tray> trays() {
        return Stream.concat(Stream.of(tray), beside.stream()).toList();
    }

    /**
     * What a round tank beside a rail lies in: ribs down from the rail and round under the tank, a strip on them.
     *
     * @param name  what it is called
     * @param along where its middle is along the frame
     * @param at    where the tank's middle is, out and over the ground
     * @param round how far round the tank is
     * @param top   how high it reaches up the rail's web
     * @param low   how far down that its foot on the web's line reaches
     * @param wide  how wide it is along the frame
     * @param arc   how far round the tank it goes
     */
    public record Cradle(String name, double along, ExhaustMounts.Place at, double round, double top, double low,
                         double wide, Arc arc) {

        /** The long tractor's, for a tank 25 in across. */
        Cradle(final String which, final double along) {
            this(which + " diesel tank bracket", along, new ExhaustMounts.Place(80.6, 70), 31.75, 98, 62, 10,
                    new Arc(150, 310));
        }
    }

    /** Where the ring round an air tank 9.5 in across is. */
    private record AirRing(String which, double along) {

        private HungRing ring() {
            return new HungRing(which + " air tank bracket", new FrameParts.AirTankBracket(), -1, along,
                    new ExhaustMounts.Place(29.8, 60), 12.065, 96, new ExhaustMounts.Foot(6, 39));
        }
    }

    /**
     * How far round something is gone, seen from behind on the right: in degrees, nought out to the side and ninety up.
     *
     * @param from where it begins, by the rail
     * @param to   where it ends, having gone round under
     */
    public record Arc(double from, double to) {
    }

    /**
     * A plate down from the left rail's web with a tray out from its foot.
     *
     * @param name   what it is called
     * @param kind   what kind of part it is
     * @param along  where its middle is along the frame
     * @param length how long it is along that
     * @param up     how high the tray's top is over the ground
     * @param out    how far out it reaches
     * @param top    how high the plate's top is
     */
    public record Tray(String name, Leaf<?> kind, double along, double length, double up, double out, double top) {
    }
}
