package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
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
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Summits;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Signs standing over a land's peaks, on the card: over each summit that {@link Peaks} knows or is analysing, a
 * thin post and two lines of letters of their own light, turned to the eye and as large as keeps them one size
 * in the picture however far off. While a summit is analysed its sign says so, in red, with the height the land
 * has it at; once known, its name and the height its name is known by, in green, or, where nothing fits it, the
 * land's own height alone, in amber. They are aids, no part of the land: laid over the finished picture in the
 * screen's own colours, hidden by whatever stands nearer, never lit, measured, mirrored or in the way of a ray; the
 * same by day and by night. A slider in the walk's window says over what height peaks are looked for, metres over the
 * sea; {@code -Dpeaks.over=} says where it begins, and {@code -Dpeaks.most=} how many signs are drawn at most,
 * the highest first.
 */
public final class PeakSigns implements AutoCloseable {

    /**
     * How high a letter is, of how far off its sign is; and the nearest a sign is taken to be, centimetres, so
     * that standing on a summit its sign is a small one overhead and does not fill the picture.
     */
    private static final double LETTER = 0.011;
    private static final double NEAREST = 2_500;
    /** How many lines of letters are put on the card before one picture, so no picture waits long for them. */
    private static final int A_PICTURE = 2;

    private final Card card;
    private final Laid laid;
    private final Peaks peaks;
    private final double datum;
    private final Dial over;
    private final Looked light;
    private final Shaped post;
    private final Lettering lettering = new Lettering();
    private final Map<String, Shaped> written = new HashMap<>();
    private final int most = Integer.getInteger("peaks.most", 24);
    private List<Peaks.Sign> shown = List.of();

    /** Signs for {@code peaks}, on a land whose height nothing is {@code datum} centimetres over the sea. */
    public PeakSigns(final Card card, final Laid laid, final Peaks peaks, final double datum, final double top) {
        this.card = card;
        this.laid = laid;
        this.peaks = peaks;
        this.datum = datum;
        final double low = Math.floor(datum / 10_000) * 100;
        final double high = Math.ceil((datum + top) / 10_000) * 100;
        this.over = new Dial("Peaks named over, metres over the sea", low, high, Double.parseDouble(
                System.getProperty("peaks.over", Double.toString(Math.round((low + high) / 200) * 100))));
        // laid over the finished picture, its glow is the colour it is told as a screen shows it, whatever its strength
        this.light = new Looked(card, new Look(laid, new Surface(new Colour(0, 0, 0), List.of(), new Colour(0, 0,
                0), 1).glowing(new Tint().colour(), 3_000)));
        this.post = new Shaped(card, laid, new Cuboid(1, 1, 1).formed(), false);
        for (int dots = 0; dots < 4; dots++) {
            written.put("ANALYSING" + ".".repeat(dots), lettered("ANALYSING" + ".".repeat(dots)));
        }
    }

    public Dial dial() {
        return over;
    }

    /** Told where the eye is before each picture: the peaks are looked for from there, on threads of their own. */
    public void from(final Vec3 eye) {
        peaks.from(new Spot(eye.x(), eye.y(), eye.z()), over.value() * 100 - datum);
        // whatever a sign says now is put on the card here, outside any drawing, and kept
        shown = peaks.signs();
        shown = shown.subList(0, Math.min(most, shown.size()));
        int made = 0;
        for (final Peaks.Sign sign : shown) {
            final Said said = said(sign);
            for (final String line : List.of(said.upper(), said.lower())) {
                if (!line.isBlank() && !written.containsKey(line) && made < A_PICTURE) {
                    written.put(line, lettered(line));
                    made++;
                }
            }
        }
    }

    /** What a sign says: its upper line, its lower line, and its colour. */
    record Said(String upper, String lower, Vec3 colour) {
    }

    Said said(final Peaks.Sign sign) {
        final String ours = String.format(Locale.ROOT, "%.0f M", (sign.summit().high() + datum) / 100);
        if (sign.analysing()) {
            return new Said("ANALYSING" + ".".repeat((int) (sign.since() * 3) % 4), ours, new Vec3(1, 0.22, 0.16));
        }
        if (sign.named().isEmpty()) {
            return new Said("", ours, new Vec3(1, 0.78, 0.3));
        }
        final String known = sign.named().get().metres().isPresent() ? String.format(Locale.ROOT, "%.0f M",
                sign.named().get().metres().getAsDouble()) : ours;
        return new Said(sign.named().get().name(), known, new Vec3(0.35, 1, 0.45));
    }

    /** The signs, drawn as {@code camera} sees them, over the finished picture. Nothing, where gathered for rays. */
    public void drawn(final Pass pass, final Camera camera) {
        if (pass.gathers()) {
            return;
        }
        for (final Peaks.Sign sign : shown) {
            final Vec3 top = new Vec3(sign.summit().across(), sign.summit().high(), sign.summit().along());
            final double high = Math.max(NEAREST, top.minus(camera.eye()).length()) * LETTER;
            final Said said = said(sign);
            final Vec3 foot = top.plus(new Vec3(0, 2.2 * high, 0));
            light.drawn(pass, post, new Mat4(new double[] {high * 0.08, 0, 0, top.x(), 0, 2 * high, 0, top.y()
                    + 1.1 * high, 0, 0, high * 0.08, top.z(), 0, 0, 0, 1}), camera, 1, said.colour());
            line(pass, camera, said.lower(), foot, high, said.colour());
            line(pass, camera, said.upper(), foot.plus(camera.up().times(1.45 * high)), high, said.colour());
        }
    }

    /** One line of letters, its middle over {@code foot}, {@code high} tall, square to the way the eye looks. */
    private void line(final Pass pass, final Camera camera, final String text, final Vec3 foot, final double high,
                      final Vec3 colour) {
        final Shaped letters = written.get(text);
        if (text.isBlank() || letters == null) {
            return;
        }
        final Vec3 right = camera.right().times(high);
        final Vec3 up = camera.up().times(high);
        final Vec3 ahead = camera.ahead();
        final Vec3 from = foot.minus(right.times(text.length() * lettering.set() / 2));
        light.drawn(pass, letters, new Mat4(new double[] {right.x(), up.x(),
                ahead.x(), from.x(), right.y(), up.y(), ahead.y(), from.y(), right.z(), up.z(), ahead.z(), from.z(),
                0, 0, 0, 1}), camera, 1, colour);
    }

    /** A line of letters as one mesh, a letter high, from its lower left corner: what cannot be drawn is a gap. */
    private Shaped lettered(final String text) {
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
        return new Shaped(card, laid, new Merged(letters).mesh(), false);
    }

    @Override
    public void close() {
        peaks.close();
        written.values().forEach(Shaped::close);
        post.close();
        light.close();
    }
}
