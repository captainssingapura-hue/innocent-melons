package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.hand.HandPose;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.life.body.vulkan.lineup.Paintwork;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.figures.drawn.Eyes;
import melons.innocent.figures.drawn.FigureDrawn;
import melons.innocent.figures.drawn.Suit;
import melons.innocent.figures.drawn.Worn;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.parts.core.Assembled;

import java.util.Set;

/**
 * The motorcycle and its rider on the card, drawn by whatever pass is drawing: the motorcycle as the GLM bench draws
 * it, carried and its parts moved as the ride says; and on it its rider, drawn as any posed Life figure is
 * ({@link FigureDrawn}): each of its pieces moved as its part has moved from as the body was bound to as it sits,
 * then put where it sits on the motorcycle, as large as it stands, carried with it; its fingers closed round the
 * grips; what it wears besides moving with its part. Each figure's pieces sent once, when it is made; its paintwork
 * may be changed at any frame with nothing built again. Closed, all of it is gone from the card.
 */
public final class RiderDrawn implements AutoCloseable {

    private final PlatformDrawn bike;
    private final FigureDrawn riders;
    private final OnShow finished = new OnShow();
    /** How the riders' hands are held: closed round the grips. */
    private final HandRig gripping = new HandRig(new HandPose().gripping());

    /** The motorcycle {@code built}, on {@code card}, its layouts as {@code laid} says; nobody riding it yet. */
    public RiderDrawn(final Card card, final Laid laid, final Assembled built) {
        this.bike = new PlatformDrawn(card, laid, built);
        try {
            this.riders = new FigureDrawn(card, laid);
        } catch (final RuntimeException refused) {
            bike.close();
            throw refused;
        }
    }

    /**
     * {@code avatar}'s pieces sent to the card, to ride from now on, the next of its figures; its fingers' each with
     * its segment, to be moved as the hand is held, closed round the grips; its eyes as {@link Eyes} says.
     */
    public void add(final Avatar avatar) {
        new Eyes().given(riders, riders.add(avatar, gripping), avatar);
    }

    /** {@code also} worn by whoever rides, from now on, besides its own pieces; sent to the card now. */
    public void wearing(final Worn also) {
        riders.wearing(also);
    }

    /** Its riders drawn in {@code work} from now on: what each kind of piece is of, and its colour. */
    public void painted(final Paintwork work) {
        riders.painted(new Suit(work));
    }

    /** Its riders drawn in {@code suit} from now on: its body one way and its limbs, it may be, another. */
    public void painted(final Suit suit) {
        riders.painted(suit);
    }

    /** How many of its figures are on the card. */
    public int count() {
        return riders.count();
    }

    /**
     * What of the motorcycle is solid, by {@code pass} as {@code camera} sees it, as {@code ride} has it; and its
     * rider, if that figure is on the card.
     */
    public void drawn(final Pass pass, final Camera camera, final Ride ride) {
        drawn(pass, camera, ride, Set.of());
    }

    /** The same, the rider's pieces on whatever of it {@code left} names left out: its head, seen from its eyes. */
    public void drawn(final Pass pass, final Camera camera, final Ride ride, final Set<Part> left) {
        bike.drawn(pass, camera, finished, ride.leaned(), ride.steered());
        if (ride.figure() >= 0 && ride.figure() < riders.count()) {
            riders.drawn(pass, camera, ride.figure(), ride.rig(), ride.leaned().times(ride.placed()), left);
        }
    }

    /** What of the motorcycle is seen through, drawn the same way: after everything else. */
    public void seenThrough(final Pass pass, final Camera camera, final Ride ride) {
        bike.seenThrough(pass, camera, finished, ride.leaned(), ride.steered());
    }

    /** How many figures it has, and how many triangles they have in all. */
    public String said() {
        return riders.said();
    }

    @Override
    public void close() {
        riders.close();
        bike.close();
    }
}
