package melons.innocent.maps.offroad;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.roads.LaidMap;
import melons.innocent.grounds.roads.Surfacing;
import melons.innocent.grounds.roads.finding.RoadGroundworks;
import melons.innocent.grounds.works.under.Supporting;
import melons.innocent.grounds.works.under.SupportingText;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.Rules;

import hue.captains.singapura.tao.ontology.Scalar;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One of the park's tracks laid on its land: a road of one section that comes back to where it began, on the
 * groundworks that are written down for it.
 *
 * @param section  the whole of it
 * @param asked    the class of road it is
 * @param rules    what roads of that class are built to
 * @param dressed  what it has besides its pavement
 * @param surfaced what it is surfaced with
 * @param land     the land as it lies
 * @param datum    what is added to a height of that to say how high it is over the field, in centimetres
 * @param works    where its groundworks are written down, beside this
 */
record Track(PlainSection section, Requirement asked, Rules rules, Dressing dressed, Surfacing surfaced, Relief land,
             double datum, String works) implements Scalar {

    private static final double METRE = 100;

    /** It as a map of roads: the one. */
    private RoadMap map() {
        return new RoadMap(List.of(new Road(section.name(), asked)), List.of(), List.of(new Owned(section,
                new Owned.Owner.OfRoad(section.name()))));
    }

    /** What is to be under it, found on the land as it lies, to be written down. */
    List<Supporting> found() {
        return new RoadGroundworks(map(), dressed, land, datum, Map.of(asked, surfaced), rules.limits().bank()
                .or(0.0) / METRE).found();
    }

    /** What is under it, as it is written. */
    private List<Supporting> written() {
        try (InputStream in = Optional.ofNullable(Track.class.getResourceAsStream(works)).orElseThrow(() ->
                new IllegalStateException("nothing is written down: " + works))) {
            return new SupportingText().all(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + works, failed);
        }
    }

    /** It on that. */
    LaidMap laid() {
        return new LaidMap(map(), written(), dressed, datum, Map.of(asked, surfaced));
    }
}
