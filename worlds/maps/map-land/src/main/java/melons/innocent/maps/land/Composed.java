package melons.innocent.maps.land;

import javafx.scene.paint.Color;
import melons.innocent.grounds.works.Base;

/**
 * What is composed on a base, each marked where it is asked to stand: where, and not yet how large.
 *
 * @param base the base
 */
public record Composed(Base base) implements Layer {

    private static final double METRE = 100;
    private static final double SIZE = 9;
    private static final double OVER = 15;
    private static final Color BUILT = Color.web("#2b4a78");

    @Override
    public String name() {
        return "What is built";
    }

    @Override
    public void draw(final Sheet sheet) {
        base.composed().forEach(one -> {
            final double across = sheet.across(one.across() / METRE);
            final double down = sheet.down(one.along() / METRE);
            if (sheet.sees(across, down, SIZE)) {
                sheet.write(one.said(), across, down - OVER, 0, 12, true, BUILT);
                sheet.on().setFill(BUILT);
                sheet.on().fillRect(across - SIZE / 2, down - SIZE / 2, SIZE, SIZE);
            }
        });
    }
}
