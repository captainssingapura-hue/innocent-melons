package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.hand.HandPose;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flier;
import com.example.fxsuite.vulkan.flight.Reposed;
import com.example.fxsuite.vulkan.flight.SelfDrawn;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnJets;
import melons.innocent.figures.drawn.Eyes;
import melons.innocent.figures.drawn.FigureDrawn;
import melons.innocent.figures.drawn.Gilt;
import melons.innocent.figures.drawn.Suit;
import melons.innocent.figures.posed.Built;
import melons.innocent.figures.posed.Footwear;
import melons.innocent.figures.posed.Posing;
import melons.innocent.figures.posed.Strolling;
import melons.innocent.physics.existences.Movements;

import java.util.Optional;
import java.util.Set;

/**
 * One of the Life unit's robots as a flight's figure, drawing itself: on its feet by the simple gait
 * ({@link Strolling}), its stride carried on by how far it has walked and each foot on its own ground, its feet
 * <b>not planted</b>; in the air as the walks' bot holds itself; on its jets leaning the way it goes, its legs
 * trailing. It has no jets of its own to be drawn, so on its jets it is drawn in that pose and with no flames.
 *
 * <p>How far through its stride it is, it keeps: as the figure walks on, the stride is carried on by as many turns
 * as the distance walked is at the speed it goes, so a change of speed changes the stride's pace and never jumps it.
 * Nothing else is kept from one picture to the next.
 */
public final class LifeFlier implements SelfDrawn {

    /** Where the eyes are in the head's own frame, standing: before it and a little up from where it turns. */
    private static final double EYES_UP = 7;
    private static final double EYES_AHEAD = 8;

    private final Avatar avatar;
    private final Built built;
    private final Strolling strolling;
    private final Posing posing;
    private final Suit suit;
    private final V3 eyes;
    private final HandRig hands = new HandRig(new HandPose().gripping());
    private Optional<FigureDrawn> drawn = Optional.empty();
    private double stride;
    private double walked = Double.NaN;

    /** {@code avatar}, worn in {@code suit}, in the boots it is made in, if it is. */
    public LifeFlier(final Avatar avatar, final Suit suit) {
        this.avatar = avatar;
        this.suit = suit;
        this.built = new Built(avatar.bound().proportions(), new Footwear(avatar.raised(), avatar.tread()));
        this.strolling = new Strolling(built);
        this.posing = new Posing(built);
        this.eyes = strolling.of(0, 0, 0, 0).place(Part.HEAD, new V3(0, EYES_UP, EYES_AHEAD));
    }

    /** The robot called {@code kind}, shelled or framed, made or read from the shelf; in gold and titanium. */
    public LifeFlier(final String kind) {
        this(new Made(kind).avatar(), new Gilt().suit());
    }

    @Override
    public void carded(final Card card, final Laid laid) {
        final FigureDrawn figure = new FigureDrawn(card, laid);
        new Eyes().given(figure, figure.add(avatar, hands), avatar);
        figure.painted(suit);
        drawn = Optional.of(figure);
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final Flier flier) {
        final Optional<Reposed> reposed = flier.ground().reposed();
        if (reposed.isPresent()) {
            // at rest it holds itself as it rests, where its place is
            final Reposing resting = new Reposing(built.proportions(), reposed.get());
            final Rig rig = resting.rig();
            drawn.ifPresent(figure -> figure.drawn(pass, camera, 0, rig, resting.stands(rig, flier.scale()),
                    flier.headless() ? Set.of(Part.HEAD, Part.NECK) : Set.of()));
            return;
        }
        final Aloft shown = flier.shown();
        final Mat4 stands = new Mat4(shown.feet()).times(new Turned(new Vec3(0, 1, 0), shown.yaw()).matrix())
                .times(new Sized(flier.scale()).matrix());
        drawn.ifPresent(figure -> figure.drawn(pass, camera, 0, rig(flier), stands,
                flier.headless() ? Set.of(Part.HEAD, Part.NECK) : Set.of()));
    }

    /** It as {@code flier} has it, in its own frame at its full size. */
    Rig rig(final Flier flier) {
        final Aloft shown = flier.shown();
        final double turned = Math.toRadians(shown.yaw());
        final Spot going = new Spot(shown.going().x() * Math.cos(turned) - shown.going().z() * Math.sin(turned),
                shown.going().y(), shown.going().x() * Math.sin(turned) + shown.going().z() * Math.cos(turned))
                .times(1 / flier.scale());
        if (!flier.ground().afoot()) {
            return shown.thrust() > 0
                    ? posing.of(new OnJets(going, shown.thrust(), 0, Leg.LEFT), new Hands(), walking())
                    : posing.of(new InTheAir(going, new Spot(0, 0, 0), 0, Leg.LEFT), new Hands(), walking());
        }
        final double speed = Math.hypot(going.across(), going.along());
        final double gone = flier.ground().strode() / flier.scale();
        stride += Double.isNaN(walked) || gone < walked ? 0 : strolling.turns(gone - walked, speed);
        walked = gone;
        final Rig level = strolling.of(stride, speed, 0, 0);
        return strolling.of(stride, speed, rise(flier, level, Part.LEFT_FOOT), rise(flier, level, Part.RIGHT_FOOT));
    }

    /** How much higher the ground is under {@code foot} of {@code level} than under the figure, at its full size. */
    private double rise(final Flier flier, final Rig level, final Part foot) {
        final V3 at = level.frame(foot).at().times(flier.scale());
        final Vec3 world = placed(flier.shown(), at);
        return flier.ground().rise(world.x(), world.z()) / flier.scale();
    }

    /** {@code at}, in the figure's own frame, in the world where {@code shown} has the figure. */
    private Vec3 placed(final Aloft shown, final V3 at) {
        final double sin = Math.sin(Math.toRadians(shown.yaw()));
        final double cos = Math.cos(Math.toRadians(shown.yaw()));
        return new Vec3(shown.feet().x() + cos * at.x() + sin * at.z(), shown.feet().y() + at.y(),
                shown.feet().z() - sin * at.x() + cos * at.z());
    }

    /** The way of going the gait's trunk is read for: walking. */
    private Movements.GenericWalk walking() {
        return new Movements.GenericWalk();
    }

    @Override
    public Vec3 eyes(final Flier flier) {
        return placed(flier.shown(), eyes.times(flier.scale()));
    }

    @Override
    public double head() {
        return eyes.y();
    }

    @Override
    public void uncarded() {
        drawn.ifPresent(FigureDrawn::close);
        drawn = Optional.empty();
    }
}
