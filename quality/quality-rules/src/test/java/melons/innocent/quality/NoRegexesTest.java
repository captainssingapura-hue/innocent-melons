package melons.innocent.quality;

import com.homing_labs.cq.lang.java.unit.JavaUnits;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Function;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Whether every way of using a regex is found, wherever in a class it is, and nothing else is taken for one. */
class NoRegexesTest {

    /** Uses none, though it speaks of them, and has a method of its own called as one of those that do. */
    private record Plain(String split) {

        boolean matches(final String text) {
            return "say Pattern.compile and split(',')".contains(text) && split.indexOf(',') < 0 && !text.replace('a',
                    'b').isEmpty();
        }

        boolean asked() {
            return matches("split");
        }
    }

    private record Checks(String name) {

        private Checks {
            if (!name.matches("[a-z]+")) {
                throw new IllegalArgumentException(name);
            }
        }
    }

    private record Splits() {

        String[] words(final String line) {
            return line.split(",");
        }
    }

    private record Hands() {

        Function<CharSequence, Pattern> on() {
            return text -> Pattern.compile(text.toString());
        }
    }

    private record Reads() {

        int one(final String text) {
            return new Scanner(text).nextInt();
        }
    }

    @Test
    void eachWayOfUsingOneIsFoundWhereItIs() {
        final List<String> found = new NoRegexesEnforcer().check(JavaUnits.INSTANCE.of(NoRegexesTest.class, Optional
                .empty())).findings().items().stream().map(RegexUsed.class::cast).map(one -> one.in().substring(one.in()
                        .indexOf('$') + 1) + " " + one.what()).sorted().toList();
        assertEquals(List.of("Checks String::matches", "Hands Pattern::compile", "Reads Scanner::<init>",
                "Reads Scanner::nextInt", "Splits String::split"), found);
    }

    @Test
    void whatOnlySpeaksOfThemUsesNone() {
        assertEquals(true, new Plain("a").asked());
        assertEquals(3, new Splits().words("a,b,c").length);
    }
}
