package melons.innocent.demos.roads.ride;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.life.body.vulkan.lineup.AvatarMaker;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.life.body.wear.Boots;
import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import melons.innocent.parts.core.PartAt;
import melons.innocent.glm.rider.BikeRidden;
import melons.innocent.glm.rider.Ride;
import melons.innocent.glm.rider.RiderDrawn;
import melons.innocent.glm.rider.Seated;
import melons.innocent.glm.rider.Turnings;
import melons.innocent.figures.drawn.Worn;

/**
 * The rider on board: one of the avatar bench's robots, the shelled one unless {@code -Dride.figure=framed}, in its
 * riding boots, sat on the motorcycle by the rider's own module, its hands on the grips as the bars turn and its feet
 * on the pegs. Its figure is dear to make the first time and is kept baked on the Life unit's shelf, where it is read
 * from in a moment after; it is made or read on a thread of its own as the ride begins, and it is sat once at every
 * five degrees of the bars on another ({@link Turnings}), and held between them at each frame, which costs some
 * microseconds. Until both are done it is not drawn, and says what it waits for. An emoji is worn on its back
 * ({@link Emblem}), in a colour that stands out from its shell as the cover now is.
 */
final class Aboard {

    /** How far apart the turns of the bars it is sat at are, degrees. */
    private static final double APART = 5;
    private static final double BILLION = 1e9;
    /** How long a film waits for its rider at most, in thousand-millionths of a second: five minutes. */
    private static final long LONGEST = 300_000_000_000L;

    private final Cover cover;
    private final BikeRidden bike = new BikeRidden();
    private final AtomicReference<String> waiting = new AtomicReference<>("THE RIDER IS BEING MADE");
    private final AtomicReference<Avatar> made = new AtomicReference<>();
    private final AtomicReference<Optional<Worn>> worn = new AtomicReference<>();
    private final AtomicReference<Turnings> turnings = new AtomicReference<>();
    private final Rig standing = new Rig(Proportions.MODEL, Pose.REST, false);
    /** Whether the run is filmed, and so waits for its rider. */
    private final boolean filmed = !System.getProperty("bench.film", "").isBlank();
    private boolean put;
    /** Whether anyone is on board: in a run of several, the motorcycle may stand with nobody on it. */
    private boolean ridden = true;

    /** The rider on board, covered as {@code cover} says; made and sat from now, on threads of its own. */
    Aboard(final Cover cover) {
        this.cover = cover;
        final long began = System.nanoTime();
        final Thread making = new Thread(() -> make(began), "the rider made");
        making.setDaemon(true);
        making.start();
        final Thread sitting = new Thread(() -> {
            turnings.set(new Turnings(bike, new Seated(), 188, Boots.INSTANCE.under(), APART));
            System.out.printf(Locale.ROOT, "the rider sat at %d turns of the bars in %.2f s%n",
                    turnings.get().sat().size(), (System.nanoTime() - began) / BILLION);
        }, "the rider sat");
        sitting.setDaemon(true);
        sitting.start();
    }

    /** The figure made, or read from the shelf, each step said; and the emoji laid on its back. */
    private void make(final long began) {
        final String asked = System.getProperty("ride.figure", "shelled") + "-robot";
        try {
            new AvatarMaker().made(step -> waiting.set("THE RIDER IS BEING MADE: " + step.toUpperCase(Locale.ROOT)),
                    avatar -> {
                        if (avatar.kind().name().equals(asked)) {
                            worn.set(worn(avatar));
                            made.set(avatar);
                        }
                    });
            System.out.printf(Locale.ROOT, "the rider made in %.2f s%n", (System.nanoTime() - began) / BILLION);
        } catch (final RuntimeException failed) {
            waiting.set("THE RIDER COULD NOT BE MADE: " + failed.getMessage());
        }
    }

    /** What {@code avatar} wears: the emoji on its back, where it sits well; said, and how well it sits. */
    private Optional<Worn> worn(final Avatar avatar) {
        return new Emblem().on(avatar).map(sits -> {
            System.out.printf(Locale.ROOT, "the emblem sits %.1f cm to the right and %.1f cm up its back, %.1f to %.1f"
                    + " cm off it%n", sits.across(), sits.up(), sits.least(), sits.most());
            return new Worn(Part.ABDOMEN, sits.sheet(), this::standingOut);
        });
    }

    /** What it waits for, in words; nothing once it rides. */
    String waits() {
        return made.get() != null && turnings.get() != null ? "" : turnings.get() == null && made.get() != null
                ? "THE RIDER IS BEING SEATED" : waiting.get();
    }

    /**
     * Its figure and its emoji put on the card, once made; to be called before a frame, never within one. A film,
     * drawn at the run's own time and not the clock's, waits for it here, so its rider is on board from the first
     * frame it is ready for to the last, the same each time it is made.
     */
    void readied(final RiderDrawn drawn) {
        final long began = System.nanoTime();
        while (filmed && waits().startsWith("THE RIDER IS BEING") && System.nanoTime() - began < LONGEST) {
            Thread.onSpinWait();
        }
        if (!put && made.get() != null) {
            drawn.add(made.get());
            worn.get().ifPresent(drawn::wearing);
            put = true;
        }
        drawn.painted(cover.suit());
    }

    /**
     * The motorcycle as the ride has it, {@code carried} where it is and each part {@code moved} within it, its bars
     * turned {@code bars} degrees: ridden, once it is made and sat and is on board.
     */
    Ride ride(final Mat4 carried, final Function<PartAt, Mat4> moved, final double bars) {
        final Turnings sat = turnings.get();
        return put && sat != null && cover.aboard() && ridden ? new Ride(carried, moved, 0, sat.rig(bars),
                sat.seating().placed()) : new Ride(carried, moved, -1, standing, new Mat4());
    }

    /** Whether anyone is on board from now on: where nobody is, the motorcycle is drawn standing bare. */
    void ridden(final boolean aboard) {
        ridden = aboard;
    }

    /**
     * The rider as it is seated on the motorcycle {@code carried} and {@code moved} so, its bars turned {@code bars}
     * degrees, whether it is drawn on board or not: for the cameras that follow it. None until it is sat.
     */
    Optional<Ride> seated(final Mat4 carried, final Function<PartAt, Mat4> moved, final double bars) {
        return Optional.ofNullable(turnings.get()).map(sat -> new Ride(carried, moved, 0, sat.rig(bars),
                sat.seating().placed()));
    }

    /**
     * What stands out from the shell as {@code work} covers it: a deep melon green on a light shell or bright metal,
     * a near white on a dark one or on dark metal and rubber.
     */
    private Paintwork.Coat standingOut(final Paintwork work) {
        final Paintwork.Coat shell = work.of(Paint.SHELL);
        final Vec3 c = shell.colour();
        final boolean light = shell.painted() ? 0.2126 * c.x() + 0.7152 * c.y() + 0.0722 * c.z() > 0.4
                : !(shell.material() instanceof Materials.Gunmetal || shell.material() instanceof Materials.Rubber);
        return new Paintwork.Coat(new Materials.GlossPaint(), light ? new Vec3(0.12, 0.42, 0.2)
                : new Vec3(0.95, 0.94, 0.9));
    }
}
