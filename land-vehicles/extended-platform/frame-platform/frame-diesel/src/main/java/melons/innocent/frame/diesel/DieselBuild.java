package melons.innocent.frame.diesel;

/**
 * All a truck's diesel is made to, so far.
 *
 * @param bottom    its bottom end, and how large all of it is
 * @param top       its head and what works its valves
 * @param gears     its gears
 * @param outside   what is outside it
 * @param breathing what its air, its burnt gas and its fuel go through
 * @param belts     what it turns by belts
 */
public record DieselBuild(DieselFigures bottom, TopFigures top, GearFigures gears, OutsideFigures outside,
                          BreathingFigures breathing, BeltFigures belts) {
}
