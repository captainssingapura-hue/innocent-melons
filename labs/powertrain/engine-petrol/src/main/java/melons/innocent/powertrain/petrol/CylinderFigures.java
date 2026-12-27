package melons.innocent.powertrain.petrol;

import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.powertrain.parts.ConnectingRod;
import melons.innocent.powertrain.parts.Crown;
import melons.innocent.powertrain.parts.GudgeonPin;
import melons.innocent.powertrain.parts.Piston;
import melons.innocent.powertrain.parts.PistonFigures;
import melons.innocent.powertrain.parts.RodFigures;

import java.util.List;

/**
 * What moves in each of an engine's cylinders is made to ({@link Piston}, {@link ConnectingRod}, {@link GudgeonPin}),
 * mostly shares of its bore: in titanium, bare, a pushrod engine's in steel and its pistons in aluminium. A piston has
 * its three rings on it and a slipper's skirt, its crown flat, or, a pushrod engine's, dished as its compression asks;
 * a rod's big end is drawn with its cap on it.
 *
 * @param figures the engine's figures
 */
record CylinderFigures(EngineFigures figures) {

    private static final int ROUND = 24;
    /** How deep a piston's crown is; where its rings sit under its top; how far its skirt reaches under its pin. */
    private static final double CROWN = 2.4;
    private static final List<Double> RINGS = List.of(0.5, 1.0, 1.5);
    private static final double SKIRT = 2.6;
    /** How far out a dished crown's dish reaches, of the piston's radius. */
    private static final double DISH = 0.8;
    /** How deep the middle of its crown is, from its top, over the rod's small end; its wall goes on down. */
    private static final double THIN = 1.55;
    /** How far a slipper skirt reaches along the crank either side, of the bore's radius; in how many steps round. */
    private static final double SLIPPER = 0.6;
    private static final int SLIPPER_STEPS = 6;
    /** How long a gudgeon pin's bosses reach over, of the bore; how thick a ring round a pin is. */
    private static final double BOSSES = 0.62;
    private static final double EYE = 0.55;

    /** How near the crank's axis a piston comes, up its bore, at the bottom of its stroke: its skirt's foot. */
    double reach() {
        return figures.rod() - figures.stroke() / 2 - SKIRT;
    }

    /** Its rods. */
    RodFigures rod() {
        final CrankFigures crank = new CrankFigures(figures);
        final double wide = crank.rodWide();
        return new RodFigures(new RodFigures.Beam(crank.pin() + 0.6, crank.gudgeon() + 0.4, 2.0, 2.0, wide, 0.5, 0.45,
                2), new RodFigures.Whole(wide, crank.pin() + 0.8, crank.pin(), crank.pin() + 0.9, 0.35,
                crank.pin() + 0.5, 0.4), new RodFigures.Eye(wide, crank.gudgeon() + EYE, crank.gudgeon()), ROUND,
                forged());
    }

    /** Its pistons. */
    PistonFigures piston() {
        final CrankFigures crank = new CrankFigures(figures);
        final double r = figures.bore() / 2;
        final double bosses = figures.bore() * BOSSES;
        final double boss = (bosses - crank.rodWide()) / 2 - 0.1;
        final Made made = new Made(figures.pushrod().isPresent() ? Material.ALUMINIUM : figures.forged(), true);
        return new PistonFigures(figures.crown(), crown(),
                RINGS.stream().map(down -> new PistonFigures.Ring("ring", down, 0.18, r - 0.01, r - 0.3)).toList(),
                false, new PistonFigures.Skirt(CROWN, figures.crown() - CROWN + SKIRT, r - 0.08, r - 0.4, SLIPPER,
                SLIPPER_STEPS, false), new PistonFigures.Bosses(bosses / 2 - boss / 2, boss, crank.gudgeon() + EYE,
                crank.gudgeon(), List.of()), ROUND, made, made);
    }

    /** Its pistons' pins. */
    GudgeonPin gudgeon() {
        final double round = new CrankFigures(figures).gudgeon();
        return new GudgeonPin(figures.bore() * BOSSES - 0.2, round, round * 0.55, ROUND, forged());
    }

    private Crown crown() {
        final double r = figures.bore() / 2 - 0.05;
        return figures.pushrod().isEmpty() ? new Crown.Flat(r, CROWN)
                : new Crown.Dished(r, r * DISH, dish(), THIN, CROWN);
    }

    /** How deep its pistons' crowns are dished: nought, but in a pushrod engine. */
    double dish() {
        final double round = (figures.bore() / 2 - 0.05) * DISH;
        return figures.pushrod().map(p -> p.dish(figures.displacement() / figures.cylinders()) / (Math.PI * round
                * round)).orElse(0.0);
    }

    private Made forged() {
        return new Made(figures.forged(), true);
    }
}
