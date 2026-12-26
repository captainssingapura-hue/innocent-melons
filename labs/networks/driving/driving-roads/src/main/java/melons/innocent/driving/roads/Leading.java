package melons.innocent.driving.roads;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.driving.navigator.Fix;
import melons.innocent.driving.navigator.Lead;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * What leads a driver along the line they are to take, on the road itself: arrows that go along ahead of the car, three
 * standing ones at the next turn, and where the line ends a ring on the road and a beam of light over it, seen from
 * far off, which fades as the car comes to it. None of it is in the car's way. While the car is off the line there are
 * no arrows ahead of it.
 */
final class Leading implements AutoCloseable {

    private static final Colour PURPLE = new Colour("#7b3fe4");
    private static final Colour NONE = new Colour(0, 0, 0);
    /** How much light they give, of their colour. */
    private static final double LIT = 0.6;
    /** How much shows through the beam from far off; in how many steps it fades, from how far off, in centimetres. */
    private static final double THROUGH = 0.45;
    private static final int FADES = 10;
    private static final double FADING = 10_000;
    /** How wide the beam is from its middle to its side, at least, and for each centimetre it is off; how high. */
    private static final double WIDE = 60;
    private static final double SPREAD = 0.002;
    private static final double HIGH = 30_000;

    private final Supplier<Optional<Lead>> lead;
    private final Supplier<Optional<Fix>> car;
    private final List<AutoCloseable> held = new ArrayList<>();
    private Looked solid;
    private final List<Looked> fading = new ArrayList<>();
    private Shaped arrow;
    private Shaped chevron;
    private Shaped ring;
    private Shaped beam;
    private Optional<Lead> led = Optional.empty();
    private Optional<Standings> standings = Optional.empty();
    private boolean on;

    /** On {@code card}, along the line that {@code lead} says, for the car that {@code car} says the place of. */
    Leading(final Card card, final Laid laid, final Supplier<Optional<Lead>> lead,
            final Supplier<Optional<Fix>> car) {
        this.lead = lead;
        this.car = car;
        final Surface surface = new Surface(PURPLE, List.of(), NONE, 1).glowing(PURPLE.scaled(new Real(LIT)));
        final LedShapes shapes = new LedShapes();
        try {
            solid = kept(new Looked(card, new Look(laid, surface)));
            for (int k = 0; k < FADES; k++) {
                final double shows = 1 - (1 - THROUGH) * (k + 1) / FADES;
                fading.add(kept(new Looked(card, new Look(laid, surface.clear(shows).hazy()))));
            }
            arrow = shaped(card, laid, shapes.arrow());
            chevron = shaped(card, laid, shapes.chevron());
            ring = shaped(card, laid, shapes.ring());
            beam = shaped(card, laid, shapes.beam());
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** Made ready for a frame: the car found along the line, as it is now. */
    void readied() {
        final Optional<Lead> now = lead.get();
        if (now.isEmpty()) {
            led = now;
            standings = Optional.empty();
            return;
        }
        final double before = led.isPresent() && led.get() == now.get() ? standings.map(Standings::along).orElse(0.0)
                : 0;
        led = now;
        final Optional<Double> along = car.get().flatMap(fix -> now.get().along(fix, before));
        on = along.isPresent();
        standings = Optional.of(new Standings(now.get(), along.orElse(before)));
    }

    void drawn(final Pass pass, final Camera camera) {
        standings.ifPresent(where -> {
            if (on) {
                where.arrows().forEach(stands -> solid.drawn(pass, arrow, stands, camera, 1));
            }
            where.chevrons().forEach(stands -> solid.drawn(pass, chevron, stands, camera, 1));
            solid.drawn(pass, ring, where.ring(), camera, 1);
        });
    }

    /** The beam, which is seen through: to be drawn after all that is not. */
    void seenThrough(final Pass pass, final Camera camera) {
        standings.ifPresent(where -> {
            final Lead.Step end = where.lead().at(where.lead().length());
            final double off = Math.hypot(end.x() - camera.eye().x(), end.z() - camera.eye().z());
            final int fade = (int) Math.min(FADES, Math.floor(off / FADING * FADES)) - 1;
            if (fade >= 0) {
                final Mat4 stands = where.beam(Math.max(WIDE, off * SPREAD), HIGH);
                fading.get(fade).drawn(pass, beam, stands, camera, 1);
            }
        });
    }

    /** {@code form} on {@code card}, standing in the way of no light. */
    private Shaped shaped(final Card card, final Laid laid, final Mesh form) {
        return kept(new Shaped(card, laid, form, false));
    }

    private <T extends AutoCloseable> T kept(final T one) {
        held.add(one);
        return one;
    }

    @Override
    public void close() {
        held.reversed().forEach(one -> {
            switch (one) {
                case Shaped form -> form.close();
                case Looked look -> look.close();
                default -> throw new IllegalStateException("holds forms and looks only: " + one);
            }
        });
        held.clear();
    }
}
