package melons.innocent.maps.aotai.road.finding;

import melons.innocent.maps.aotai.road.Landing;
import melons.innocent.maps.aotai.road.Joining;
import melons.innocent.maps.land.Plan;

import java.util.Optional;

/**
 * A stretch the road is to be laid out along: from one ramp to the next, or to the first from where the road begins.
 *
 * @param number which from the west, counted from one
 * @param west   the ramp it goes on from, if there is one
 * @param east   the ramp it comes to, or where the road turns back
 * @param plan   how high it is to be, by the crest: as roughly planned, but for the ramps being where they can stand
 */
record Stretch(int number, Optional<Joining> west, Landing east, Plan plan) {
}
