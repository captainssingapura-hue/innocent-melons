package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * What may be set of how land goes from one level to the other, as dials for a window to show: the same for however
 * many pictures of it are drawn beside each other, each of which reads them as it is readied. To begin with as a run
 * says: {@code -Dlevels.ratio=}, {@code levels.boundary=}, {@code levels.start=} and {@code levels.width=} in metres,
 * {@code levels.eased=}, {@code levels.rays=drawn|fine|plain} and {@code levels.easing=} in centimetres.
 */
public final class Setting {

    private static final double FURTHEST = 300;
    /** How far a point is eased the way it faces before a ray is sent from it, in centimetres, on every map. */
    private static final double USUAL = 0.5;

    private final List<Integer> ratios = List.of(2, 4, 8, 16);
    private final List<Boundary> boundaries = new Boundaries().all();
    private final Dial ratio;
    private final Dial boundary;
    private final Dial start;
    private final Dial width;
    private final Dial ramp;
    private final Dial rays;
    private final Dial easing;
    private final AtomicReference<Optional<Camera>> held = new AtomicReference<>(Optional.empty());

    /** Which of a land's meshes rays are asked of. */
    public enum Rays {

        /** Whatever is drawn: the plainer level's where it is, and elsewhere the fine mesh as it is kept, not slid. */
        DRAWN("What is drawn, the fine land not slid"),
        FINE("The finest everywhere"),
        PLAIN("The plainer level everywhere");

        private final String said;

        Rays(final String said) {
            this.said = said;
        }
    }

    public Setting() {
        this(Integer.getInteger("levels.ratio", 4), new Boundaries().named(System.getProperty("levels.boundary",
                "circle")), new Band(new Said().number("levels.start", 40), new Said().number("levels.width", 60),
                        !"false".equals(System.getProperty("levels.eased"))), Rays.valueOf(System.getProperty(
                                "levels.rays", "drawn").toUpperCase(Locale.ROOT)));
    }

    /** One as said to begin with. */
    public Setting(final int ratio, final Boundary boundary, final Band band, final Rays rays) {
        this.ratio = new Dial("The plainer level's patches", ratios.stream().map(one -> one + " times as large")
                .toList(), ratios.indexOf(ratio));
        this.boundary = new Dial("The boundary", boundaries.stream().map(Boundary::said).toList(), boundaries.stream()
                .map(Boundary::name).toList().indexOf(boundary.name()));
        this.start = new Dial("The band begins, metres off", 0, FURTHEST, band.start());
        this.width = new Dial("How wide it is, metres", 0, FURTHEST, band.width());
        this.ramp = new Dial("Across it", List.of("evenly", "eased at both ends"), band.eased() ? 1 : 0);
        this.rays = new Dial("Shadows by rays are asked of", List.of(Rays.values()).stream().map(one -> one.said)
                .toList(), rays.ordinal());
        this.easing = new Dial("A ray sets off so many centimetres off the ground", USUAL, 200, new Said().number(
                "levels.easing", USUAL));
    }

    private record Said() {

        private double number(final String option, final double otherwise) {
            return Double.parseDouble(System.getProperty(option, Double.toString(otherwise)));
        }
    }

    /** Its dials, in the order a window shows them. */
    public List<Dial> dials() {
        return List.of(ratio, boundary, start, width, ramp, rays, easing);
    }

    /** How many times as large the plainer level's patches are. */
    public int ratio() {
        return ratios.get(ratio.step());
    }

    public Boundary boundary() {
        return boundaries.get(boundary.step());
    }

    public Band band() {
        return new Band(start.value(), width.value(), ramp.step() == 1);
    }

    public Rays rays() {
        return Rays.values()[rays.step()];
    }

    /** How far off the ground a ray toward the sun sets off, in centimetres: for whoever draws the frame. */
    public double easing() {
        return easing.value();
    }

    /**
     * The land at the levels it has seen from {@code from}, wherever it is looked at from: so what a step of the eye
     * changes in the land alone is seen, the picture being of one view. Nothing, and it goes by whoever looks.
     */
    public void held(final Optional<Camera> from) {
        held.set(from);
    }

    /** Whose levels the land is drawn at, {@code looking} being who looks. */
    Camera by(final Camera looking) {
        return held.get().orElse(looking);
    }

    /** It, in a line. */
    public String said() {
        return String.format(Locale.ENGLISH, "%d times as large, %s, from %.0f m over %.0f m %s", ratio(), boundary()
                .name(), start.value(), width.value(), ramp.step() == 1 ? "eased" : "evenly");
    }
}
