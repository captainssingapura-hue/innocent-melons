package melons.innocent.core.driving.balance;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The balance engine holds to the user's paper's figures of its section 9, at the paper's own 500 ticks a second. */
class PaperFiguresTest {

    @Test
    void everyFigureOfThePaperIsMetAtFiveHundredTicksASecondWithinAHundredth() {
        final Map<String, Figures.Figure> all = new Figures(500).all();
        final Map<String, Figures.Figure> ours = new Figures(120).all();
        System.out.println(String.format(Locale.ROOT, "%-48s %9s %10s %10s", "figure", "paper", "500 Hz", "120 Hz"));
        all.forEach((name, figure) -> System.out.println(String.format(Locale.ROOT, "%-48s %9.3f %10.4f %10.4f%s",
                name, figure.paper(), figure.ours(), ours.get(name).ours(), figure.held() ? "" : "  NOT MET")));
        all.forEach((name, figure) -> assertTrue(figure.held(), name + ": the paper says " + figure.paper()
                + ", the engine " + figure.ours()));
    }

    @Test
    void atTheEnginesOwnHundredAndTwentyTicksASecondNoFigureIsOutByMoreThanThreeInAHundredOrTwoTicks() {
        // how long a thing lasts is told by when it begins and ends, each no finer than a tick: two ticks at 120 a second
        new Figures(120).all().forEach((name, figure) -> assertTrue(Math.abs(figure.ours() - figure.paper())
                <= Math.max(0.03 * Math.abs(figure.paper()), name.contains("duration") ? 2.0 / 120 + 1e-9
                        : Math.pow(10, -figure.places())), name + ": the paper says "
                + figure.paper() + ", at 120 a second the engine " + figure.ours()));
    }
}
