package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;

import java.util.Map;
import java.util.Optional;

/**
 * A cell of a land's trees on the card: every tree of it, a copy of its sort; and, once it is made, the sheet that
 * wears a bake of them, with the slot of the stack its pictures are in. Which of the two it is drawn as is said each
 * frame.
 */
final class Wooded implements AutoCloseable {

    /** A cell's sheet on the card: where it stands, and which slot of the stack its pictures are in. */
    record Sheet(Shaped shape, Mat4 stands, int slot, int triangles) {
    }

    private final WoodCell cell;
    private final Map<Growing, Copies> trees;
    private final int triangles;
    private final double top;
    private Optional<Sheet> sheet = Optional.empty();
    private boolean asked;
    private boolean wanted;
    private boolean baked;
    private double away;
    private long worn;

    /** {@code trees} standing in {@code cell}, of so many triangles in all, the highest foot of any at {@code top}. */
    Wooded(final WoodCell cell, final Map<Growing, Copies> trees, final int triangles, final double top) {
        this.cell = cell;
        this.trees = trees;
        this.triangles = triangles;
        this.top = top;
    }

    WoodCell cell() {
        return cell;
    }

    Map<Growing, Copies> trees() {
        return trees;
    }

    Optional<Sheet> sheet() {
        return sheet;
    }

    /** Its sheet is on the card now, or it has none any more. */
    void sheeted(final Optional<Sheet> now) {
        this.sheet = now;
        this.asked = false;
    }

    /** Whether its sheet is being made. */
    boolean asked() {
        return asked;
    }

    void asked(final boolean now) {
        this.asked = now;
    }

    /** Whether it is to be drawn as its sheet as soon as it has one. */
    boolean wanted() {
        return wanted;
    }

    void wanted(final boolean now) {
        this.wanted = now;
    }

    /** Whether it is drawn as its sheet in this frame. */
    boolean baked() {
        return baked;
    }

    void baked(final boolean now, final long frame) {
        this.baked = now;
        this.worn = now ? frame : worn;
    }

    /** The last frame it was drawn as its sheet in. */
    long worn() {
        return worn;
    }

    /** How many triangles it is now drawn in. */
    int triangles() {
        return baked ? sheet.orElseThrow().triangles() : triangles;
    }

    /** Reckons how far {@code eye} is from the nearest of it: over the ground, and up from its highest foot. */
    void seenFrom(final Vec3 eye) {
        final double x = eye.x() - Math.clamp(eye.x(), cell.across(), cell.across() + WoodCell.SIZE);
        final double z = eye.z() - Math.clamp(eye.z(), cell.along(), cell.along() + WoodCell.SIZE);
        this.away = Math.hypot(Math.hypot(x, z), Math.max(0, eye.y() - top));
    }

    double away() {
        return away;
    }

    /** How far {@code eye} is from over its middle, over the ground. */
    double from(final Vec3 eye) {
        return Math.hypot(eye.x() - cell.middle(), eye.z() - cell.beyond());
    }

    @Override
    public void close() {
        sheet.ifPresent(one -> one.shape().close());
        sheet = Optional.empty();
        trees.values().forEach(Copies::close);
    }
}
