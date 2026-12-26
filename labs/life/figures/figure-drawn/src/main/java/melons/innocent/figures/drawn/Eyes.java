package melons.innocent.figures.drawn;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;

import java.util.Locale;

/**
 * What a Life robot's eyes are drawn as: sunglasses, unless said otherwise by {@code -Dfigure.eyes=bar}, which
 * brings back the Life unit's own lit eye bar, so the two can be compared.
 *
 * @param said what is said: {@code glasses} or {@code bar}
 */
public record Eyes(String said) {

    /** As {@code -Dfigure.eyes=} says; sunglasses unless said. */
    public Eyes() {
        this(System.getProperty("figure.eyes", "glasses"));
    }

    /** Whether it wears sunglasses; a word that is neither is refused. */
    public boolean glasses() {
        return switch (said.trim().toLowerCase(Locale.ROOT)) {
            case "glasses", "sunglasses" -> true;
            case "bar" -> false;
            default -> throw new IllegalArgumentException("eyes are glasses or bar, not " + said);
        };
    }

    /**
     * Figure {@code figure} of {@code drawn}, which is {@code avatar}, given its eyes: in sunglasses, its own bar left
     * out and the glasses worn in its place, where it wears them and has a bar to take their place from; else as it
     * is.
     */
    public void given(final FigureDrawn drawn, final int figure, final Avatar avatar) {
        if (glasses()) {
            new EyeBar(avatar).middle().ifPresent(middle -> {
                drawn.without(figure, Part.HEAD, Paint.VISOR);
                drawn.wearing(figure, new Sunglasses(avatar, middle).worn());
            });
        }
    }
}
