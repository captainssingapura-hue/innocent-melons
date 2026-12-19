package melons.innocent.maps.aotai.road;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.grounds.roads.Bed;
import melons.innocent.grounds.roads.BedText;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Section;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * The groundworks of the road along the ridge that are specified so far, each written down beside the road's own
 * specification, and the section each is under. Nothing here knows the land.
 */
public record RidgeGroundworks() implements StatelessFunctionalObject {

    /**
     * Where a groundwork is written down, and which stretch its section is of.
     *
     * @param file      the file
     * @param stretch   the stretch, counted from the west from one
     * @param westbound whether that is of the westbound carriageway
     */
    public record Under(String file, int stretch, boolean westbound) {
    }

    /** All of them. */
    public List<Under> all() {
        return List.of(new Under("eastbound-3-at-1166.txt", 3, false));
    }

    /** One of them, as it is written. */
    public Bed bed(final Under under) {
        try (InputStream in = RidgeGroundworks.class.getResourceAsStream("groundwork/" + under.file())) {
            if (in == null) {
                throw new IllegalStateException("no groundwork is written in " + under.file());
            }
            return new BedText().read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + under.file(), failed);
        }
    }

    /** The section of that stretch called {@code name}. */
    public Section section(final Under under, final String name) {
        return new RidgeRoads().trace(under.stretch(), under.westbound()).cut(List.of(), new Owned.Owner.OfRoad(
                RidgeRoads.NAME)).sections().stream().map(Owned::section).filter(one -> one.name().equals(name))
                .findFirst().orElseThrow(() -> new IllegalStateException("the road has no section called " + name));
    }
}
