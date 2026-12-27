package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.Held;
import melons.innocent.powertrain.belts.PumpSize;
import melons.innocent.powertrain.parts.GearWheel;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * What the diesels a truck may have ({@link TruckDiesels}) turn by belts.
 *
 * <p>As those who sell parts for the six of 14.8 litres say: one belt of eight ribs for its alternator, the cab's
 * compressor and its water pump, and one of ten for its fan, each with a tensioner of its own. Measured from the
 * maker's own drawings of its two sides, against its flywheel's housing: its water pump is on the left, 37 cm over
 * the crank and beside the block, and its pulley 13 across; what its alternator is bolted to is on the right, 33 up,
 * and what its compressor is, 10 up; the fan's belt's tensioner is on the right, 22 up; the damper is as large as
 * sellers say one of its two sizes is, 14 1/8 in, and 4 cm thick. From parts sellers: the belts, 2691 and 1635 mm
 * long; the other size of that damper, 8 3/8 in, taken to be the pulley with it; an alternator of 21.7 lb; a pump of
 * about 11. The compressor itself is drawn higher than what it is bolted to, and the fan low, for the engine to go
 * low in a frame. How far out from the block each is, how large the rest of the pulleys are and where the idlers are
 * is chosen so the belts come to those lengths. The damper is drawn solid; what is loose inside it is not.
 */
public record TruckBelts() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final int ROUND = 72;
    /** How far apart a belt's ribs are, and how much wider than the belt its pulleys are. */
    private static final double RIB = 0.356;
    private static final double SPARE = 0.55;
    /** How far round the first belt's crank pulley is, and the fan's belt's; how far ahead each belt's middle is. */
    private static final double INNER = 10.64;
    private static final double OUTER = 16;
    private static final double INNER_AT = 6.2;
    private static final double OUTER_AT = 14.6;
    /** The first belt's tensioner's arm swings from here, on the water pump's foot. */
    private static final Spot SWUNG = new Spot(-19, 26);

    /** The six of 14.8 litres's. */
    public BeltFigures six() {
        return new BeltFigures(inner(), outer(), nose(), new BeltFigures.Bracket(1.7, 2.9,
                new Held.Bracing(4.8, 3.1, 2.2, 1.8, 0.85, 1.4), List.of(new Held.Bolt(new Spot(11.3, 29), 0),
                new Held.Bolt(new Spot(14, 13), 1.6), new Held.Bolt(new Spot(16, 5), 1.6))),
                new BeltFigures.Bracket(9.6, 10.8, new Held.Bracing(5, 3.1, 2.2, 1.8, 0.85, 1.4), List.of(
                        new Held.Bolt(new Spot(6, 29), 0), new Held.Bolt(new Spot(-6, 29), 0),
                        new Held.Bolt(new Spot(9, 38.5), 0), new Held.Bolt(new Spot(-9, 38.5), 0))),
                new Held.Body(8.4, 17.5, 4.3), new Held.Body(6.3, 20, 4.3), new Held.Body(4.6, 4.5, 12.4), pump(),
                new BeltFigures.Arm(SWUNG, 0.5), new BeltFigures.Arm(new Spot(13, 36), 0.6));
    }

    private BeltLayout inner() {
        return belt(8, INNER_AT, List.of(turned(BeltLayout.What.CRANK, new Spot(0, 0), INNER),
                turned(BeltLayout.What.COMPRESSOR, new Spot(33, 17.5), 6.3),
                pressing(BeltLayout.What.IDLER, new Spot(21, 24.5), 3.6),
                turned(BeltLayout.What.ALTERNATOR, new Spot(31, 33.4), 3.4),
                pressing(BeltLayout.What.UPPER_IDLER, new Spot(0, 18), 3.8),
                turned(BeltLayout.What.PUMP, new Spot(-30, 37), 6.65),
                pressing(BeltLayout.What.TENSIONER, new Spot(-14, 17), 3.8)));
    }

    private BeltLayout outer() {
        return belt(10, OUTER_AT, List.of(turned(BeltLayout.What.CRANK, new Spot(0, 0), OUTER),
                pressing(BeltLayout.What.TENSIONER, new Spot(17.5, 22), 3.8),
                turned(BeltLayout.What.FAN, new Spot(0, 32.5), 14.77)));
    }

    private BeltLayout belt(final int ribs, final double ahead, final List<BeltLayout.Turned> all) {
        return new BeltLayout(ribs * RIB, ribs * RIB + SPARE, ahead, all);
    }

    private BeltLayout.Turned turned(final BeltLayout.What what, final Spot at, final double round) {
        return new BeltLayout.Turned(what, at, round, false);
    }

    private BeltLayout.Turned pressing(final BeltLayout.What what, final Spot at, final double round) {
        return new BeltLayout.Turned(what, at, round, true);
    }

    /** What is on the crank's nose: a cup with a rim, a heavy ring on a web in that, and a cup again. */
    private BeltFigures.Nose nose() {
        final List<Double> at = List.of(5.0, 6.2, 7.6);
        final double rim = INNER - 0.75;
        final List<GearWheel.Disc> pulley = rimmed(inner(), 0.75);
        pulley.add(new GearWheel.Disc(at.getFirst(), at.get(1), rim, 2.2, bolts()));
        final List<GearWheel.Disc> damper = List.of(new GearWheel.Disc(at.get(1), at.get(2), rim - 0.4, 2.2, bolts()),
                new GearWheel.Disc(at.get(2), 8.4, rim - 0.4, 8.2, Optional.empty()),
                new GearWheel.Disc(8.4, 12.4, 17.94, 8.2, Optional.empty()));
        final List<GearWheel.Disc> fan = rimmed(outer(), 0.8);
        final double face = OUTER_AT - outer().rim() / 2;
        fan.addAll(List.of(new GearWheel.Disc(at.get(2), 8.8, 7.6, 2.2, bolts()),
                new GearWheel.Disc(8.8, face, 7.6, 6.6, Optional.empty()),
                new GearWheel.Disc(face, face + 1, OUTER - 0.8, 6.6, Optional.empty())));
        return new BeltFigures.Nose(new GearWheel(List.of(), pulley, ROUND, IRON),
                new GearWheel(List.of(), damper, ROUND, STEEL), new GearWheel(List.of(), fan, ROUND, IRON), at);
    }

    private Optional<GearWheel.Holes> bolts() {
        return Optional.of(new GearWheel.Holes(8, 3.3, 0.72));
    }

    /** The rim {@code belt}'s crank pulley has, {@code thick}, with a lip either side. */
    private List<GearWheel.Disc> rimmed(final BeltLayout belt, final double thick) {
        final double round = belt.crank().round();
        final double from = belt.ahead() - belt.rim() / 2;
        final double to = belt.ahead() + belt.rim() / 2;
        return new ArrayList<>(List.of(new GearWheel.Disc(from, to, round, round - thick, Optional.empty()),
                new GearWheel.Disc(from, from + 0.15, round + 0.4, round, Optional.empty()),
                new GearWheel.Disc(to - 0.15, to, round + 0.4, round, Optional.empty())));
    }

    /** Beside the block's left: water comes in under it, and leaves it through the block's side. */
    private PumpSize pump() {
        return new PumpSize(1.7, 2.9, 4.3, 3.15, List.of(new Vec3(-30, 37, -6), new Vec3(-20, 37, -6),
                new Vec3(-13.2, 37, -6)), List.of(new Vec3(-30, 35, -6), new Vec3(-30, 28, -6), new Vec3(-30, 22, -6)),
                4, List.of(new Spot(-11.5, 36.3), new Spot(-15, 11)), List.of(
                        new Held.Bolt(new Spot(-11.5, 36.3), 0), new Held.Bolt(new Spot(-15, 11), 1.6)), SWUNG,
                Optional.of(new PumpSize.Body(6.1, -9)));
    }
}
