package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Growing;

import java.util.Map;
import java.util.Optional;

/**
 * A cell of a land's trees on the card: every tree of it, a copy of its sort; and, once it is made, the sheet that
 * wears a bake of them, whose picture is in a room of its own among the place's. Which of the two it is drawn as is
 * said each frame; and wherever its picture has gone, it is its trees.
 */
final class Wooded implements AutoCloseable {

    /** A cell's sheet on the card, and where it stands. */
    record Sheet(Shaped shape, Mat4 stands, int triangles) {
    }

    private final WoodCell cell;
    private final Map<Growing, Copies> trees;
    private final int triangles;
    private final double top;
    private Optional<Sheet> sheet = Optional.empty();
    private Gallery.Room room;
    private boolean asked;
    private boolean wished;
    private boolean needed;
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

    /** Its sheet, where it has one and the picture that wears: with its picture gone, the sheet is let go too. */
    Optional<Sheet> sheet() {
        if (sheet.isPresent() && room.print().isEmpty()) {
            sheet.get().shape().close();
            sheet = Optional.empty();
        }
        return sheet;
    }

    /** Where its picture is, once room has been asked for one. */
    Gallery.Room room() {
        return room;
    }

    void roomed(final Gallery.Room now) {
        this.room = now;
    }

    /** Its sheet is on the card now, or it has none any more. */
    void sheeted(final Optional<Sheet> now) {
        this.sheet = now;
        this.asked = false;
    }

    /** Nothing stands in for its trees any more, nor is asked to: its room is no longer its own. */
    void bared() {
        sheet.ifPresent(one -> one.shape().close());
        sheet = Optional.empty();
        room = null;
        asked = false;
        wished = false;
        needed = false;
        baked = false;
    }

    /** Whether its sheet is being made. */
    boolean asked() {
        return asked;
    }

    void asked(final boolean now) {
        this.asked = now;
    }

    /** Whether its sheet is wanted as soon as may be: it goes by it, and there is room for its picture. */
    boolean wanted() {
        return needed && room.granted();
    }

    /** Whether it would be, by how far off it is. */
    boolean wished() {
        return wished;
    }

    /**
     * Whether it would be drawn as its sheet is said, and whether its trees go by its picture {@code besides}: its
     * picture asked for as much as it is near, or not at all.
     */
    void wished(final boolean now, final boolean besides) {
        this.wished = now;
        this.needed = now || besides;
        if (room != null && needed) {
            room.wanted(away);
        } else if (room != null) {
            room.unwanted();
        }
    }

    /** Whether it is drawn as its sheet in this frame, its picture being still there. */
    boolean baked() {
        return baked && room.print().isPresent();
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
        return baked() ? sheet.orElseThrow().triangles() : triangles;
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
