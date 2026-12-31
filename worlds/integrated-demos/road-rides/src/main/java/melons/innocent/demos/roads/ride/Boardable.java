package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Sheet;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * Any vehicle or aircraft that stands somewhere to be got into, driven or flown, and left again: by the same engines,
 * keys and controller as where nobody goes on foot ({@link RoughDriven}). Left, it stands at once where it is, its
 * engine shut down and its rotors running down. It can be left only where it has come down and hardly goes.
 */
final class Boardable implements Mount {

    private static final double CM = 100;
    /** How near its body it is at hand, and how far over or under what it stands on, in centimetres. */
    private static final double REACH = 250;
    private static final double OVER = 250;
    /** What of it begins higher than this over the ground, in metres, is over the head of who walks up to it. */
    private static final double HEADS = 2;
    /** A wing lower than this, in metres, is between one who stands under it and what sees them from behind. */
    private static final double HIDES = 3.2;
    /** How far beside it one is set down, and how much higher or lower than it that may be, in centimetres. */
    private static final double BESIDE = 80;
    private static final double LEVEL = 200;
    /** How far behind it, and to its left, whoever is to come to it begins, in centimetres. */
    private static final double BEHIND = 500;
    private static final double ASIDE = 250;
    /** Higher than this over what is under it, in metres, it flies. */
    private static final double FLIES = 1;

    private String name;
    private final RoughDriven run;
    private final InScene setting;
    private boolean in;

    /** {@code run}, called {@code name}, in {@code setting}, with nobody in it. */
    Boardable(final String name, final RoughDriven run, final InScene setting) {
        this.name = name;
        this.run = run;
        this.setting = setting;
    }

    /**
     * {@code other} from now on, in this one's place and as it stands or is gone about in; no longer in the scene, by
     * {@code parked}, till it is told that it stands there.
     */
    void becomes(final Fleet.Called other, final Parked parked) {
        parked.told(this, false);
        name = other.name();
        run.becomes(other.car());
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Roaming roaming() {
        return run;
    }

    @Override
    public Frame lies() {
        return frame(run.shown(1));
    }

    private Frame frame(final RoughShown shown) {
        return new Frame(new Spot(shown.at().x(), shown.at().y(), shown.at().z()), shown.turned());
    }

    @Override
    public Vec3 at() {
        return run.shown(1).at();
    }

    @Override
    public double heading() {
        return run.shown(1).heading();
    }

    /** Nothing, with nobody in it. */
    @Override
    public double speed() {
        return in ? run.goes().running().going().speed() : 0;
    }

    /** Its boxes that one who walks up to it comes to: not its wings, nor what is over their head. */
    private List<Block> low() {
        final List<Block> all = run.car().sheet().blocks();
        final List<Block> low = all.stream().filter(block -> block.sort() != Block.Sort.WING && block.least().up()
                < HEADS).toList();
        return low.isEmpty() ? all : low;
    }

    @Override
    public double off(final Vec3 feet) {
        final Spot own = lies().inward(new Spot(feet.x(), feet.y(), feet.z()));
        final double off = low().stream().mapToDouble(block -> Math.hypot(outside(own.across(), block.least().across(),
                block.most().across()), outside(own.along(), block.least().along(), block.most().along()))).min()
                .orElseThrow();
        return off <= REACH && Math.abs(own.up()) <= OVER ? off : Double.POSITIVE_INFINITY;
    }

    private double outside(final double at, final double least, final double most) {
        return Math.max(0, Math.max(least * CM - at, at - most * CM));
    }

    /** On the left of where it is driven from, or on its right, before it or behind it, wherever there is room. */
    @Override
    public Vec3 beside(final double over) {
        final double along = run.car().eyes().ahead().z();
        final double left = low().stream().mapToDouble(block -> block.least().across()).min().orElseThrow() * CM;
        final double right = low().stream().mapToDouble(block -> block.most().across()).max().orElseThrow() * CM;
        final double back = low().stream().mapToDouble(block -> block.least().along()).min().orElseThrow() * CM;
        final double front = low().stream().mapToDouble(block -> block.most().along()).max().orElseThrow() * CM;
        final List<Vec3> all = Stream.of(open(left - BESIDE, along), open(right + BESIDE, along), new
                Spot(0, 0, front + BESIDE), new Spot(0, 0, back - BESIDE)).map(spot -> down(spot, over)).toList();
        return all.stream().filter(this::room).findFirst().orElse(all.getFirst());
    }

    /** So far to its right and along, but on ahead of any wing of its low over that. */
    private Spot open(final double across, final double along) {
        return new Spot(across, 0, run.car().sheet().blocks().stream().filter(block -> block.sort() == Block.Sort.WING
                && block.least().up() < HIDES && outside(across, block.least().across(), block.most().across()) == 0 &&
                        outside(along, block.least() .along(), block.most().along()) < BESIDE).mapToDouble(block ->
                                block.most().along() * CM + BESIDE).max().orElse(along));
    }

    /** Behind it and to its left, {@code over} what is there: from where one sees it before coming to it. */
    Vec3 toward(final double over) {
        final double back = run.car().sheet().least().along() + run.car().trailing().map(trails -> trails.it().sheet()
                .least().along()).orElse(0.0);
        return down(new Spot(-ASIDE, 0, back * CM - BEHIND), over);
    }

    private Vec3 down(final Spot own, final double over) {
        final Spot spot = lies().outward(own);
        final double on = run.under(new Vec3(spot.across(), Math.max(spot.up(), at().y()) + LEVEL, spot.along()));
        return new Vec3(spot.across(), on + over, spot.along());
    }

    private boolean room(final Vec3 feet) {
        return Math.abs(feet.y() - at().y()) < LEVEL && setting.barring(setting.figure(new Spot(feet.x(), feet.y(),
                feet.z()))).isEmpty();
    }

    @Override
    public void held(final boolean now, final boolean heard) {
        in = now;
        run.held(now, heard);
    }

    @Override
    public String keeps() {
        return run.high() > FLIES ? "LAND AND STOP TO GET OUT" : Mount.super.keeps();
    }

    @Override
    public void rests() {
        run.rests();
    }

    /** Its sheet's boxes, and those of what it draws as that stands behind it. */
    @Override
    public Umbrella standing() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        boxes(parts, "", run.car().sheet(), new Frame());
        run.car().trailing().ifPresent(trails -> run.shown(1).behind().ifPresent(behind -> boxes(parts, "behind: ",
                trails.it().sheet(), lies().within(frame(behind)))));
        return new Made(parts);
    }

    private void boxes(final Map<String, Umbrella.Fitted> parts, final String before, final Sheet sheet, final Frame
                       at) {
        sheet.blocks().forEach(block -> parts.put(before + block.name(), new Umbrella.Fitted(at, new Plain(block
                .bounds()))));
    }

    @Override
    public void drawn(final Pass pass, final Camera camera, final double blend) {
        run.solid(pass, camera, blend);
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera, final double blend) {
        run.seenThrough(pass, camera, blend);
    }
}
