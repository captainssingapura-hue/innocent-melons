package melons.innocent.earth.studies;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The studies are whole: nothing in one is named twice, and nothing lies outside what it says it covers. */
class StudiesTest {

    private final List<Study> all = new Studies().all();

    @Test
    void nothingIsNamedTwice() {
        for (final Study study : all) {
            for (final Stream<String> names : List.of(study.regions().stream().map(Region::name), study.borders()
                    .stream().map(Border::name), study.places().stream().map(Place::name))) {
                final List<String> said = names.toList();
                assertEquals(said.size(), said.stream().distinct().count(), study.name() + ": " + said);
            }
        }
        assertEquals(all.size(), all.stream().map(Study::name).distinct().count());
    }

    @Test
    void everythingIsWhereTheStudySaysItIs() {
        for (final Study study : all) {
            Stream.of(study.borders().stream().flatMap(border -> border.line().stream()), study.regions().stream()
                    .flatMap(region -> region.seeds().stream()), study.places().stream().map(Place::spot)).flatMap(
                    spots -> spots).forEach(spot -> assertTrue(spot.km(study.middle()) < 0.75 * study.wide(), study
                    .name() + " does not reach " + spot));
        }
    }

    /** A landform only in places is not also said to be typical, and each region has some that are. */
    @Test
    void aLandformIsTypicalOrInPlaces() {
        all.stream().flatMap(study -> study.regions().stream()).forEach(region -> {
            assertTrue(region.inPlaces().stream().noneMatch(region.typical()::contains), region.name());
            assertTrue(!region.typical().isEmpty(), region.name());
        });
    }

    /** Landforms are said in plain words, and not by the short signs a study may be written down with first. */
    @Test
    void aLandformIsSaidInWords() {
        all.stream().flatMap(study -> study.regions().stream()).forEach(region -> Stream.concat(region.typical()
                .stream(), region.inPlaces().stream()).forEach(form -> assertTrue(form.length() > 3 && !form.equals(
                form.toUpperCase(Locale.ROOT)), region.name() + ": " + form)));
    }

    /** A border that is not sharp says over how far, and one that is says nothing. */
    @Test
    void onlyAGradualBorderIsWide() {
        all.stream().flatMap(study -> study.borders().stream()).forEach(border -> assertEquals(border.follows()
                == Follows.GRADUAL, border.over() > 0, border.name()));
    }
}
