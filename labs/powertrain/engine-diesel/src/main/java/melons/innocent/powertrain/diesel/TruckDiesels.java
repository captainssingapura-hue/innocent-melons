package melons.innocent.powertrain.diesel;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.BearingShells;
import melons.innocent.powertrain.parts.Bowl;
import melons.innocent.powertrain.parts.CrankshaftFigures;
import melons.innocent.powertrain.parts.Crown;
import melons.innocent.powertrain.parts.CylinderLiner;
import melons.innocent.powertrain.parts.GudgeonPin;
import melons.innocent.powertrain.parts.MainBearingCap;
import melons.innocent.powertrain.parts.OnCrank;
import melons.innocent.powertrain.parts.PistonFigures;
import melons.innocent.powertrain.parts.RodFigures;

import java.util.List;
import java.util.Map;

/**
 * The diesels a truck may have. So far one: the six of 14.8 litres a long-bonneted sleeper tractor is sold with.
 *
 * <p>Published for it: 139 by 163 mm; rods of 276 mm; pistons 119.5 mm tall, their pins 81.5 under their crowns, 62
 * round and 92 long; main journals 120 mm round and crankpins 100, their shells 39.5 wide; a compression of 18.4; 38
 * large bolts to its head; its rods' caps cracked off them; its liners standing on a step low down. The 173 mm its
 * cylinders are said to be apart is how a figure of its block is read. Its order of firing is a parts seller's. How
 * far its skirt goes under its crank is measured from a drawing. The rest is estimated: how thick its walls and webs
 * are, its liners' step, its bowls' shape.
 *
 * <p>Its crank has four weights, as a later one is listed with, eight before that; twelve bolts behind and eight
 * ahead. Where the four are is worked out: the front half's three throws, a third of a turn apart, pull one end of it
 * one way and the other the other, and a weight at each end of the half set against that is what relieves its middle
 * bearing; the rear half is the front's mirrored, so the whole is balanced.
 */
public record TruckDiesels() {

    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final Made IRON = new Made(Material.IRON, true);
    private static final double BORE = 13.9;
    /** How far round a main journal is, a crankpin, a piston's pin; how thick a bearing's shells are, and how wide. */
    private static final double MAIN = 6;
    private static final double PIN = 5;
    private static final double GUDGEON = 3.1;
    private static final double SHELL = 0.25;
    private static final double SHELLS = 3.95;
    /** How many flat sides what turns in shells is round in, and what goes up and down. */
    private static final int TURNS = 48;
    private static final int SLIDES = 36;
    /** How deep a bowl is, as shares of its deepest, so many shares of its rim out. */
    private static final List<Spot> BOWL = List.of(new Spot(0, 0.3), new Spot(0.2, 0.42), new Spot(0.55, 0.95),
            new Spot(0.7, 1), new Spot(0.86, 0.88), new Spot(0.97, 0.45), new Spot(1, 0));

    /** The six of 14.8 litres. */
    public DieselFigures six() {
        final DieselFigures.Cylinders cylinders = new DieselFigures.Cylinders(BORE, 16.3, 17.3, 27.6, 18.4, 0.12,
                List.of(1, 5, 3, 6, 2, 4), List.of(0.0, 240.0, 120.0, 120.0, 240.0, 0.0));
        return new DieselFigures("Diesel six", cylinders, crank(), bearings(), rod(), piston(cylinders.bowl()),
                new GudgeonPin(9.2, GUDGEON, 1.3, SLIDES, STEEL), new CylinderLiner(BORE / 2, 0.65, 0.3, 16.5, 26.5,
                SLIDES, IRON), casting());
    }

    private DieselFigures.Crank crank() {
        return new DieselFigures.Crank(MAIN, PIN, 4.9, new CrankshaftFigures.Cheeks(1.1, MAIN + 0.9, TURNS),
                new DieselFigures.Balance(Map.ofEntries(weight(0, 158), weight(5, 322), weight(6, 322),
                        weight(11, 158))), 4.8, new OnCrank.Bolted(2, 5, 4.8, 8, 3.3, 0.72), 8.2,
                new OnCrank.Bolted(-2.4, 0, 8.2, 12, 6.4, 0.72), TURNS, STEEL);
    }

    /** The weight on web {@code web}, {@code past} degrees past straight up at rest, the way the crank turns. */
    private Map.Entry<Integer, CrankshaftFigures.Weight> weight(final int web, final double past) {
        return Map.entry(web, new CrankshaftFigures.Weight(-Math.toRadians(past), 55, 14.2, 10));
    }

    private DieselFigures.Bearings bearings() {
        final double main = MAIN + SHELL;
        return new DieselFigures.Bearings(new BearingShells(SHELLS, main, MAIN, TURNS, STEEL),
                new BearingShells(SHELLS, PIN + SHELL, PIN, TURNS, STEEL),
                new MainBearingCap(main, main + 5.15, SHELLS, 9.2, 11, 1,
                        new MainBearingCap.Heads(1.4, 1.6, 0.4), IRON));
    }

    private RodFigures rod() {
        final double hole = PIN + SHELL;
        return new RodFigures(new RodFigures.Beam(hole + 1.6, 3.65, 7.4, 5.4, 3.4, 0.9, 0.9, 1),
                new RodFigures.Parted(4.6, hole, 6.9, 2.4, 3.9, 1.9, 6.1, 0.8, 1.1, 0.4),
                new RodFigures.Eye(4.2, 4.0, GUDGEON), TURNS, STEEL);
    }

    /** Its pistons, their bowls holding {@code bowl}. */
    private PistonFigures piston(final double bowl) {
        final double r = BORE / 2;
        final double pin = 8.15;
        final double side = 4.5;
        final double under = 3.4;
        final double skirt = r - 0.01;
        final double inside = skirt - 0.5;
        final double boss = 2.3;
        return new PistonFigures(pin, new Crown.Bowled(r - 0.05, new Bowl(4.9, bowl, BOWL), under, side, 1,
                new Spot(0.01, 0.1)), List.of(ring("fire ring", 1.075, 0.33), ring("compression ring", 2.15, 0.28),
                ring("oil ring", 3.125, 0.33)), true, new PistonFigures.Skirt(side, 11.95 - side, skirt, inside,
                2 * boss / inside, 10, true), new PistonFigures.Bosses(1.5 * boss, boss, 0, GUDGEON,
                wall(Math.sqrt(inside * inside - 4 * boss * boss), pin - under, pin - 11.95)), SLIDES, STEEL, IRON);
    }

    private PistonFigures.Ring ring(final String called, final double down, final double high) {
        return new PistonFigures.Ring(called, down, high, BORE / 2, BORE / 2 - 0.55);
    }

    /** What holds a piston's pin and its skirt: {@code wide} either side to its skirt, from {@code top} to a foot. */
    private List<Spot> wall(final double wide, final double top, final double foot) {
        final double low = foot + 2.1;
        return List.of(new Spot(wide, low), new Spot(wide, top), new Spot(-wide, top), new Spot(-wide, low),
                new Spot(-2.5, foot), new Spot(2.5, foot));
    }

    private Casting casting() {
        return new Casting(new Casting.Sides(13.2, 18.35, 15.5, 0.9, 8, 21), new Casting.Floors(2, 3, 1),
                new Casting.Webs(2, 11), 2.4, new Casting.HeadBolts(0.8, 1.4, 12, 1.9, 3.6),
                new Casting.Water(0.8, 6.2), new Casting.Rail(2.2, 1.4, 9, 0.45), new Casting.Rib(1, 1.2, 3),
                new Casting.Pad(75, -0.45, 9.5, 7.95, 1.4, 1.8, 0.8, new Spot(5.5, 4)), IRON);
    }
}
