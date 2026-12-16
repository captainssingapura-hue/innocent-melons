package melons.innocent.road.spec;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

/** A lining has a name and a course at least, and a course some height, some length, and a colour that is one. */
class LiningTest {

    private final Lining.Course white = new Lining.Course(200, 300, "#e8e8e2", 0.5);

    @Test
    void whatCanNeverBeRight() {
        assertThrows(IllegalArgumentException.class, () -> new Lining("none", 95, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Lining("", 95, List.of(white)));
        assertThrows(IllegalArgumentException.class, () -> new Lining("low", -1, List.of(white)));
        assertThrows(IllegalArgumentException.class, () -> new Lining.Course(0, 300, "#e8e8e2", 0.5));
        assertThrows(IllegalArgumentException.class, () -> new Lining.Course(200, 0, "#e8e8e2", 0.5));
        assertThrows(IllegalArgumentException.class, () -> new Lining.Course(200, 300, "white", 0.5));
        assertThrows(IllegalArgumentException.class, () -> new Lining.Course(200, 300, "#e8e8e2", 1.5));
    }
}
