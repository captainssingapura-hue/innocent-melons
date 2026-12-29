package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Lettering;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Tint;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Marked areas on the card: each a fence of light on the land round it, and its name over its middle, turned to the
 * eye and as large as keeps it one size in the picture. Laid over the finished picture in the screen's own colours,
 * hidden by whatever stands nearer, never lit, mirrored or in the way of a ray; the same by day and by night. Whoever
 * looks may have them all, their names only, or none.
 */
final class HighlightsDrawn extends Within {

    private static final Vec3 YELLOW = new Vec3(1, 0.85, 0.1);
    private static final double LETTER = 0.013;
    private static final double NEAREST = 2_500;
    /** What of them is drawn, as the dial has it: from this step on no fences, and from this one on nothing. */
    private static final int NAMES = 1;
    private static final int NONE = 2;
    private final Relief land;
    private final List<Highlighted> areas;
    private final Looked light;
    private final List<Shaped> fences = new ArrayList<>();
    private final List<Shaped> names = new ArrayList<>();
    private final Lettering lettering = new Lettering();
    private final Dial shown = new Dial("Marks", List.of("fences and names", "names only", "none"), 0);

    HighlightsDrawn(final Card card, final Laid laid, final Place around, final Relief land,
                    final List<Highlighted> areas) {
        super(around);
        this.land = land;
        this.areas = areas;
        this.light = new Looked(card, new Look(laid, new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0,
                0), 1).glowing(new Tint().colour(), 3_000)));
        for (final Highlighted area : areas) {
            fences.add(new Shaped(card, laid, area.fenced(land), false));
            names.add(new Shaped(card, laid, lettered(area.name().toUpperCase(Locale.ROOT)), false));
        }
    }

    /** The place's own, and what of the marks is drawn. */
    @Override
    public List<Dial> dials() {
        final List<Dial> all = new ArrayList<>(super.dials());
        all.add(shown);
        return all;
    }

    @Override
    public void laidOver(final Pass pass, final Camera camera) {
        super.laidOver(pass, camera);
        final int step = shown.step();
        if (pass.gathers() || step >= NONE) {
            return;
        }
        for (int at = 0; at < areas.size(); at++) {
            final Highlighted area = areas.get(at);
            final Vec3 middle = area.middle(land);
            if (step < NAMES) {
                light.drawn(pass, fences.get(at), new Mat4(middle), camera, 1, YELLOW);
            }
            final Vec3 over = new Vec3(middle.x(), area.highest(land) + 900, middle.z());
            final double high = Math.max(NEAREST, over.minus(camera.eye()).length()) * LETTER;
            final Vec3 right = camera.right().times(high);
            final Vec3 up = camera.up().times(high);
            final Vec3 from = over.minus(right.times(area.name().length() * lettering.set() / 2));
            light.drawn(pass, names.get(at), new Mat4(new double[] {right.x(), up.x(), camera.ahead().x(),
                    from.x(), right.y(), up.y(), camera.ahead().y(), from.y(), right.z(), up.z(),
                    camera.ahead().z(), from.z(), 0, 0, 0, 1}), camera, 1, YELLOW);
        }
    }

    @Override
    public String said() {
        final StringBuilder said = new StringBuilder(super.said());
        for (final Highlighted area : areas) {
            said.append(String.format(Locale.ROOT, "%n%s: marked; the land along its edge %.0f to %.0f m over the"
                    + " map's base", area.name(), area.lowest(land) / 100, area.highest(land) / 100));
        }
        return said.toString();
    }

    /** A line of letters as one mesh, a letter high, from its lower left corner: what cannot be drawn is a gap. */
    private com.example.fxsuite.vulkan.form.Mesh lettered(final String text) {
        final List<Merged.Placed> letters = new ArrayList<>();
        for (int at = 0; at < text.length(); at++) {
            if (text.charAt(at) != ' ' && lettering.has(text.charAt(at))) {
                letters.add(new Merged.Placed(lettering.form(text.charAt(at)), new Mat4(new Vec3(at
                        * lettering.set(), 0, 0))));
            }
        }
        if (letters.isEmpty()) {
            letters.add(new Merged.Placed(lettering.form('.'), new Mat4()));
        }
        return new Merged(letters).mesh();
    }

    @Override
    public void close() {
        fences.forEach(Shaped::close);
        names.forEach(Shaped::close);
        light.close();
        super.close();
    }
}
