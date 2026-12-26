package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.hand.HandPose;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.OwnFigure;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.Upright;
import melons.innocent.figures.drawn.Eyes;
import melons.innocent.figures.drawn.FigureDrawn;
import melons.innocent.figures.drawn.Gilt;
import melons.innocent.figures.drawn.Suit;
import melons.innocent.figures.posed.Built;
import melons.innocent.figures.posed.Footwear;
import melons.innocent.figures.posed.Posing;

import java.util.Optional;
import java.util.Set;

/**
 * One of the Life unit's robots as a walk's own figure: holding whatever posture the core's walker is in
 * ({@link Posing}), drawn as a posed Life figure is ({@link FigureDrawn}), in its suit. It is as big as its body
 * and its boots make it, and the walker is walked so. Its hands are closed, as fists or round what they hold.
 *
 * <p>It is made, or read from the Life unit's shelf where it is baked there, when it is made, which takes under a
 * second from the shelf; it is put on the card when the walk opens the card, and taken off when the walk ends.
 */
public final class LifeFigure implements OwnFigure {

    /** Where the palm is in the hand's own frame, as the figure's measures have it. */
    private static final double PALM = -7;

    private final Avatar avatar;
    private final Posing posing;
    private final Suit suit;
    private final HandRig hands = new HandRig(new HandPose().gripping());
    private Optional<FigureDrawn> drawn = Optional.empty();

    /** {@code avatar}, worn in {@code suit}, in the boots it is made in, if it is. */
    public LifeFigure(final Avatar avatar, final Suit suit) {
        this.avatar = avatar;
        this.suit = suit;
        this.posing = new Posing(new Built(avatar.bound().proportions(), new Footwear(avatar.raised(),
                avatar.tread())));
    }

    /** The robot called {@code kind}, shelled or framed, made or read from the shelf; in gold and titanium. */
    public LifeFigure(final String kind) {
        this(new Made(kind).avatar(), new Gilt().suit());
    }

    /** How it holds a posture. */
    public Posing posing() {
        return posing;
    }

    @Override
    public Biped sizes() {
        return posing.built().sizes();
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        final FigureDrawn figure = new FigureDrawn(card, laid);
        new Eyes().given(figure, figure.add(avatar, hands), avatar);
        figure.painted(suit);
        drawn = Optional.of(figure);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Mat4 stands, final Upright posture,
                      final Hands held, final Leaf<?> going, final boolean headless) {
        drawn.ifPresent(figure -> figure.drawn(pass, camera, 0, posing.of(posture, held, going), stands,
                headless ? Set.of(Part.NECK, Part.HEAD) : Set.of()));
    }

    @Override
    public Vec3 palm(final Upright posture, final Hands held, final Leaf<?> going, final Leg side) {
        final Rig rig = posing.of(posture, held, going);
        final V3 palm = rig.place(side == Leg.LEFT ? Part.LEFT_HAND : Part.RIGHT_HAND, new V3(0, PALM, 0));
        return new Vec3(palm.x(), palm.y(), palm.z());
    }

    @Override
    public void uncarded() {
        drawn.ifPresent(FigureDrawn::close);
        drawn = Optional.empty();
    }
}
