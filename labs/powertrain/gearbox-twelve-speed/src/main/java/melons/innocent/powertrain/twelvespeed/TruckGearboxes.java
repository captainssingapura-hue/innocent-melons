package melons.innocent.powertrain.twelvespeed;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.gearbox.CastCase;
import melons.innocent.powertrain.gearbox.ClutchFigures;
import melons.innocent.powertrain.gearbox.Girdle;
import melons.innocent.powertrain.gearbox.ShaftBearing;
import melons.innocent.powertrain.gearbox.ShiftBox;
import melons.innocent.powertrain.gearbox.TurnedPart;
import melons.innocent.powertrain.gearbox.TurnedPart.Step;
import melons.innocent.powertrain.parts.GearWheel;
import melons.innocent.powertrain.parts.OilTray;

import java.util.List;
import java.util.Optional;

/**
 * The gearboxes a truck may have. So far one: the twelve gears a long-bonneted sleeper tractor is sold with, shifted by
 * themselves.
 *
 * <p>Published for it: 1199 mm from the engine to its flange; 295 kg dry, and 50 for its clutch; its twelve gears and
 * its four back; one lay shaft; its planets; that air shifts it; and what its castings are of. A parts seller's: 29
 * teeth on a gear that turns with the input shaft or the lay shaft, and 15 and 16 cut on the lay shaft. Off its maker's
 * picture from the side, to a centimetre or two: where its three castings meet, how high and how low each is, its oil
 * pan, the cover under its housing and what shifts it. It is bolted to the standard's size 1, as the engine's housing
 * is. Worked out: all its other teeth, which give each gear to within half a hundredth of what is published. The rest
 * is estimated: how far apart its shafts are, how wide and how thick each thing in it is, and how wide its castings.
 */
public record TruckGearboxes() {

    private static final Made ALUMINIUM = new Made(Material.ALUMINIUM, true);
    private static final Made STEEL = new Made(Material.STEEL, true);
    private static final int ROUND = 48;
    private static final int LARGE = 72;
    private static final double APART = 13.5;
    /** How low the level underside of its cases is, and half how wide it is there. */
    private static final double UNDER = -22.6;
    private static final double HALF = 8.5;
    /** How thick its cases are, and the place in them that each outline is drawn round. */
    private static final double WALL = 0.9;
    private static final Spot INSIDE = new Spot(0, -3);
    /** Where its housing meets its case, and that the rear one. */
    private static final double MEET = 44;
    private static final double REAR = 95;
    /** How far round the gears a sleeve locks are where it does, and what it slides on. */
    private static final double DOG = 5.6;
    private static final int BOLTS = 18;

    /** That of twelve gears. */
    public GearboxFigures twelve() {
        return new GearboxFigures("Truck gearbox", new GearboxTeeth(new GearboxTeeth.Pair(29, 35),
                new GearboxTeeth.Pair(31, 29), new GearboxTeeth.Pair(49, 16), new GearboxTeeth.Pair(38, 21),
                new GearboxTeeth.Pair(51, 15), 21, new GearboxTeeth.Planets(22, 34, 4)),
                new GearboxFigures.Rows(APART, new Spot(25, 29.5), new Spot(36, 40.5), new Spot(47, 52),
                        new Spot(58.5, 64), new Spot(71.2, 75.7), 0.38, 0.3, 0.02, new Spot(DOG, 0.8)),
                shafts(), range(), cases(), clutch());
    }

    private GearboxFigures.Shafts shafts() {
        final TurnedPart input = new TurnedPart(-8.5, List.of(new Step(-5, 1.5), new Step(4, 2.54), new Step(20, 2.45),
                new Step(22.5, 3), new Step(24.8, 3.8), new Step(30.5, 3.3), new Step(35, DOG), new Step(38.5, 3.3),
                new Step(41.4, 3.3, 1.7)), ROUND);
        final TurnedPart lay = new TurnedPart(20, List.of(new Step(22.5, 2.6), new Step(24.9, 3.6), new Step(31, 3.2),
                new Step(35.9, 3.6), new Step(42, 3.2), new Step(46.9, 3.6), new Step(53, 3.2), new Step(58.5, 2.7),
                new Step(64, 2), new Step(71.2, 2.6), new Step(75.7, 1.9), new Step(88, 2.7), new Step(91.5, 2.3)),
                ROUND);
        final TurnedPart main = new TurnedPart(38.7, List.of(new Step(41.6, 1.6), new Step(42, 3.3), new Step(46, DOG),
                new Step(52.3, 3.3), new Step(58.2, 3.9), new Step(65, 3.3), new Step(70, DOG), new Step(76, 3.3),
                new Step(88, 3.9), new Step(91.5, 3.25), new Step(96.4, 2.8), new Step(102, 2.3)), ROUND);
        return new GearboxFigures.Shafts(input, lay, main, new TurnedPart(70.6, List.of(new Step(76.3, 1.4),
                new Step(88, 1.9)), ROUND),
                List.of(sleeve(32.7), sleeve(44), sleeve(67.5)),
                List.of(new ShaftBearing(5.6, 3, 20, 22.5), new ShaftBearing(4.8, 2.6, 20, 22.5)),
                List.of(new ShaftBearing(6.6, 3.25, 88, 91.5), new ShaftBearing(5, 2.3, 88, 91.5)));
    }

    /** What slides on a shaft about {@code middle}, a groove round it for what slides it. */
    private TurnedPart sleeve(final double middle) {
        final double in = DOG + 0.03;
        return new TurnedPart(middle - 1.5, List.of(new Step(middle - 0.55, 7.4, in), new Step(middle + 0.55, 6.5, in),
                new Step(middle + 1.5, 7.4, in)), ROUND);
    }

    private GearboxFigures.Range range() {
        final double end = 119.9;
        final GearWheel flange = new GearWheel(List.of(), List.of(
                new GearWheel.Disc(-117.9, -113.8, 5.2, 3.2, Optional.empty()),
                new GearWheel.Disc(-end, -117.9, 7.5, 3.2, Optional.of(new GearWheel.Holes(8, 6.35, 0.6)))), LARGE,
                STEEL);
        return new GearboxFigures.Range(0.29, new Spot(96.5, 102), 14.4, new TurnedPart(102, List.of(
                new Step(104.1, 14.4, 13.5), new Step(104.9, 14.4, 8.25)), LARGE),
                new TurnedPart(94.7, List.of(new Step(96.2, 10.9, 4)), LARGE), 1.5,
                new TurnedPart(102.3, List.of(new Step(103.8, 10.9), new Step(105.8, 4.4), new Step(107.7, 8.2),
                        new Step(110.5, 4.4), new Step(113.5, 4), new Step(119, 3.2)), LARGE),
                new TurnedPart(105.1, List.of(new Step(106.2, 10, 8.23), new Step(107.2, 9.2, 8.23),
                        new Step(108.3, 10, 8.23)), LARGE), new ShaftBearing(6.6, 4, 110.5, 113.5), flange, end);
    }

    /** What its cases go round but for the bell: its shafts, the idler, and over them what slides its sleeves. */
    private Girdle body() {
        return new Girdle(new Spot(0, 0), 12).with(new Spot(HALF - 1, 13), 6.5).with(new Spot(1 - HALF, 13), 6.5)
                .with(new Spot(HALF, UNDER + 5.4), 5.4).with(new Spot(-HALF, UNDER + 5.4), 5.4);
    }

    private GearboxFigures.Cases cases() {
        final Spot middle = new Spot(0, 0);
        final Spot lay = new Spot(0, -APART);
        final Girdle body = body();
        final Girdle back = body.with(middle, 17);
        final CastCase.Bolts bolts = new CastCase.Bolts(BOLTS, 0.75, 0.5);
        final CastCase front = new CastCase(List.of(new CastCase.Place(0, new Girdle(middle, 25.85)),
                new CastCase.Place(13, new Girdle(middle, 25.2)), new CastCase.Place(19.5, body),
                new CastCase.Place(MEET, body)), INSIDE, WALL, List.of(
                new CastCase.Rim(42.8, MEET, 1.5, bolts)), List.of(new CastCase.Wall(20, 22.5, List.of(
                new Girdle.Round(middle, 5.6), new Girdle.Round(lay, 4.8)))), LARGE);
        final CastCase.Bolts none = new CastCase.Bolts();
        final CastCase main = new CastCase(List.of(new CastCase.Place(MEET, body), new CastCase.Place(91.5, body),
                new CastCase.Place(93.6, back), new CastCase.Place(REAR, back)), INSIDE, WALL, List.of(
                new CastCase.Rim(MEET, 45.2, 1.5, bolts), new CastCase.Rim(50, 50.7, 0.8, none),
                new CastCase.Rim(55, 55.7, 0.8, none), new CastCase.Rim(60, 60.7, 0.8, none),
                new CastCase.Rim(85, 85.7, 0.8, none), new CastCase.Rim(93.8, REAR, 1.5, bolts)),
                List.of(new CastCase.Wall(88, 91.5, List.of(new Girdle.Round(middle, 6.6), new Girdle.Round(lay, 5)))),
                LARGE);
        final CastCase rear = new CastCase(List.of(new CastCase.Place(REAR, new Girdle(middle, 16.2)),
                new CastCase.Place(108.8, new Girdle(middle, 16.2)), new CastCase.Place(110.3, new Girdle(middle, 8.3)),
                new CastCase.Place(114, new Girdle(middle, 8.3))), middle, WALL, List.of(),
                List.of(new CastCase.Wall(110.5, 113.5, List.of(new Girdle.Round(middle, 6.6)))), LARGE);
        final OilTray pan = new OilTray(2 * HALF - 2, UNDER, List.of(new Spot(-81.5, 7.4), new Spot(-63, 7.4)), 0.5,
                Optional.of(new OilTray.Rim(1, 0.9, List.of(-80.0, -74.8, -69.7, -64.5), 0.35)), ALUMINIUM);
        return new GearboxFigures.Cases(front, main, rear, new GearboxFigures.Plated(back,
                new CastCase.Rim(REAR, 96.2, 1.5, bolts)), pan, UNDER, new Spot(25.5, 39.5), new Spot(15, 1.2),
                new ShiftBox(23, 41.5, new Spot(-5, 16), 14.05, 1.6, 4.2, new Spot(1.4, 3.4), true),
                new GearboxFigures.Pads(new Spot(3, 13), new Spot(24.6, 28), 8));
    }

    /** That of 17 inches, a finger's width less, for the flywheel's bolts to be outside it. */
    private GearboxFigures.Clutch clutch() {
        final ClutchFigures size = new ClutchFigures(new Spot(20.95, 12.5), 1, new Spot(4, 2.54), new Spot(-2.2, 4),
                new Spot(11, 0.4), new Spot(-1.4, 2.4), new Spot(7.5, 1.6), 8, new ClutchFigures.Cover(
                new Spot(22.7, 21.15), new Spot(21.9, 0.5), 22.1, 0.5, 7.2, 14.5), new ClutchFigures.Press(
                new Spot(20.9, 12.4), 3.2, new Spot(17.8, 1.1), 0.4, new Spot(19.5, 4.6), 18));
        return new GearboxFigures.Clutch(size, -3.03, new TurnedPart(2.75, List.of(new Step(4.8, 6.2, 4.4),
                new Step(13, 7.5, 3.4), new Step(19, 4.4, 3.4), new Step(20, 9.6, 3.4)), ROUND));
    }
}
