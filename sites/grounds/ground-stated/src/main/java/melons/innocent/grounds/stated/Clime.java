package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Ice;
import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.YearSoFar;

/**
 * What the month that is stated comes to over a land, at every height.
 *
 * @param snow   how deep snow lies
 * @param fallen how much of that has just fallen, and lies on whatever stands too
 * @param soFar  how warm and how cold the year has been, for what grows
 * @param ice    how thick ice is on still water
 */
record Clime(Snow snow, Snow fallen, YearSoFar soFar, Ice ice) {
}
