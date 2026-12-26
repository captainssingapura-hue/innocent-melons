package melons.innocent.maps.testroads;

import melons.innocent.grounds.works.under.SupportingText;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The groundworks that are written down for level land hold all of the roads up, and are what is found there still. */
@Tag("slow")
class TestRoadsTest {

    @Test
    void theyMatchTheRoadsAndAllOfThoseAreSupported() {
        assertEquals(List.of(), new TestRoads().laid().problems());
    }

    @Test
    void whatIsWrittenIsWhatIsFound() {
        assertEquals(new SupportingText().all(new Finding().text()), new TestRoads().works());
    }
}
