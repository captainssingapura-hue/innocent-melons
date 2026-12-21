package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.bench.Cast;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.device.Target;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Daylight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The motorcycle and its rider on level ground, a frame at a time, as a bench shows them: the ground, the motorcycle on
 * it and its rider ({@link RiderDrawn}), in the light and under the sky of the time asked; shadows cast on the ground,
 * and by the rider on the motorcycle, when they are asked for. Closed, all of it is gone from the card.
 */
public final class RiderView implements AutoCloseable {

    /** How many pixels wide and tall the sun's picture is, and how much ground it covers, cm. */
    private static final int PIXELS = 4096;
    private static final double SHADED = 600;

    private final Laid laid;
    private final RiderDrawn drawn;
    private final Cast cast;
    private final Shaded shadows;
    private final Vec3 middle;
    private final List<Runnable> closing = new ArrayList<>();

    /** The view of {@code ridden}, on {@code card}, its layouts as {@code laid} says. */
    public RiderView(final Card card, final Laid laid, final BikeRidden ridden) {
        this.laid = laid;
        this.middle = ridden.places(0).seat();
        try {
            this.drawn = new RiderDrawn(card, laid, ridden.built());
            closing.add(drawn::close);
            this.cast = new Cast(card, laid);
            closing.add(cast::close);
            this.shadows = new Shaded(card, laid, PIXELS);
            closing.add(shadows::close);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The ways its shadows can be found, on the card it draws on. */
    public List<Shadowing> offered() {
        return shadows.offered();
    }

    /** {@code avatar}'s pieces sent to the card, to ride from now on, the next of its figures. */
    public void add(final Avatar avatar) {
        drawn.add(avatar);
    }

    /** How many of its figures are on the card. */
    public int count() {
        return drawn.count();
    }

    /**
     * One frame drawn on {@code target}: the motorcycle ridden as {@code ride} says, and its rider if that figure is
     * made; seen by {@code camera} in {@code time}'s light and under its sky; with shadows found {@code by} that way,
     * where {@code shadowed}.
     */
    public void drawn(final Target target, final Ride ride, final Camera camera, final Daylight time,
                      final boolean shadowed, final Shadowing by) {
        final Consumer<Pass> casting = pass -> drawn.drawn(pass, camera, ride);
        final Consumer<Pass> all = pass -> {
            cast.ground(pass, camera);
            casting.accept(pass);
            drawn.seenThrough(pass, camera, ride);
        };
        final Framed framed = new Framed(laid, camera, time.light());
        if (shadowed) {
            shadows.drawn(target, time.sky(), framed, by, new Beam(middle, time.light().sunTowards(), SHADED, SHADED),
                    casting, all);
        } else {
            target.drawn(time.sky(), framed.filling((double) target.width() / target.height()), all);
        }
    }

    /** How many figures it has, and how many triangles they have in all. */
    public String said() {
        return drawn.said();
    }

    @Override
    public void close() {
        closing.reversed().forEach(Runnable::run);
        closing.clear();
    }
}
