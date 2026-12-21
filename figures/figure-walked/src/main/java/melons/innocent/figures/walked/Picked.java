package melons.innocent.figures.walked;

import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.onfoot.OwnFigure;

import java.util.Locale;
import java.util.Optional;

/**
 * Which figure a walk is walked as, by a word: {@code shelled} or {@code framed}, one of the Life unit's robots,
 * drawing itself; or {@code bot}, the walks' own bot of boxes, which needs nothing of this.
 *
 * @param word which, as a walk's option says it
 */
public record Picked(String word) {

    /** As {@code -Dfigure=} says: the shelled robot unless said. */
    public Picked() {
        this(System.getProperty("figure", "shelled"));
    }

    /** The figure picked for a walk on the core's walker; none, for the walks' own bot. */
    public Optional<OwnFigure> figure() {
        return robot() ? Optional.of(new LifeFigure(word)) : Optional.empty();
    }

    /** The figure picked for a flight that may go on foot, by the simple gait; none, for the walks' own bot. */
    public Optional<SelfDrawn> flier() {
        return robot() ? Optional.of(new LifeFlier(word)) : Optional.empty();
    }

    /** Whether one of the Life unit's robots is picked; a word that is no figure is refused. */
    private boolean robot() {
        return switch (word.trim().toLowerCase(Locale.ROOT)) {
            case "bot" -> false;
            case "shelled", "framed" -> true;
            default -> throw new IllegalArgumentException("a figure is shelled, framed or bot, not " + word);
        };
    }
}
