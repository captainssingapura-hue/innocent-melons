package melons.innocent.maps.aotai.road;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import melons.innocent.maps.land.Course;
import melons.innocent.maps.land.Layer;
import melons.innocent.maps.land.Plan;
import melons.innocent.maps.land.Profile;
import melons.innocent.maps.land.Sheet;

/**
 * The road's spiral ramps on the map, as large as they are or large enough to be seen: each where along the crest it is
 * planned, the side of the crest not yet settled.
 *
 * @param plan   the road's heights
 * @param crest  what they are planned along
 * @param spiral the ramps' shape
 */
record SpiralRamps(Plan plan, Profile crest, Spiral spiral) implements Layer {

    private static final Color INK = Color.web("#d1480f");
    private static final double LEAST = 7;
    private static final double OVER = 11;

    @Override
    public String name() {
        return "Spiral ramps";
    }

    @Override
    public void draw(final Sheet sheet) {
        for (int k = 1; k < plan.levels().size(); k++) {
            if (plan.turns(k) > 0) {
                ramp(sheet, crest.at(plan.levels().get(k).gone()).at(), plan.turns(k));
            }
        }
    }

    private void ramp(final Sheet sheet, final Course.Point at, final int turns) {
        final double across = sheet.across(at.x());
        final double down = sheet.down(at.z());
        final double round = Math.max(LEAST, spiral.radius() * sheet.at().scale());
        if (!sheet.sees(across, down, round)) {
            return;
        }
        final GraphicsContext g = sheet.on();
        g.setStroke(Color.WHITE);
        g.setLineWidth(6);
        g.strokeOval(across - round, down - round, 2 * round, 2 * round);
        g.setStroke(INK);
        g.setLineWidth(3);
        g.strokeOval(across - round, down - round, 2 * round, 2 * round);
        sheet.write(turns + " turns", across, down - round - OVER, 0, 12, true, INK);
    }
}
