package melons.innocent.grounds.climate;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a year has given what grows, up to the middle of a month, at every height: how warm it has been since its
 * coldest time, and how cold since leaves began to go, both in degree-days. Leaves begin to go six weeks after the
 * warmest time of the year, by the days growing shorter, and are gone, if they go, by the coldest.
 *
 * @param going  whether it is between those two
 * @param warmth how much warmer than 5 degrees the days have been, all together, since the last coldest time
 * @param cold   how much colder than 15 they have been since leaves began to go; else in all of the winter past
 * @param frost  how much colder than 5 they have been over the same time: what grass and herbs go by, which outlast
 *               leaves where a winter is mild
 */
public record YearSoFar(boolean going, ByHeight warmth, ByHeight cold, ByHeight frost) implements Scalar {
}
