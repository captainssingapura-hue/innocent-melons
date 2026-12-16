package melons.innocent.math.exactness;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.DoubleUnaryOperator;
import java.util.stream.DoubleStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is not exact found, called or only named, and nothing said of what is; and a program run each way. */
class InexactTest {

    /** Code of both kinds. */
    static final class Both {

        double called(final double x) {
            return Math.sin(x) + StrictMath.sin(x) + Math.sqrt(x) + Math.max(x, 1);
        }

        DoubleUnaryOperator named() {
            return Math::cos;
        }

        double summed(final double... all) {
            return DoubleStream.of(all).sum() + DoubleStream.of(all).max().orElse(0);
        }

        Set<String> unordered(final Map<String, String> all) {
            return Map.copyOf(all).keySet();
        }
    }

    /** Says something. */
    static final class Saying {

        public static void main(final String[] args) {
            System.out.println(StrictMath.sin(1) + " " + System.getProperty("java.class.path").isEmpty());
        }
    }

    @Test
    void theInexactFoundCalledOrNamedAndNothingElse() {
        final List<String> found = new Inexact().in(InexactTest.class).stream().filter(call -> call.contains("$Both."))
                .map(call -> call.substring(call.indexOf("$Both.") + 6)).toList();
        assertEquals(List.of("called calls java/lang/Math.sin", "named calls java/lang/Math.cos",
                "summed calls java/util/stream/DoubleStream.sum", "unordered calls java/util/Map.copyOf"), found);
    }

    @Test
    void aProgramRunEachWay() {
        final Map<String, String> said = new EachWay().said(Saying.class);
        assertEquals(5, said.size());
        assertEquals(1, said.values().stream().distinct().count(), said.toString());
        assertTrue(said.containsValue(StrictMath.sin(1) + " false"), said.toString());
    }
}
