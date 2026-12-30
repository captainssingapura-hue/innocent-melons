package melons.innocent.plants.bench;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * What the bench has standing: one tree, upright and unturned, as grown; or a patch of trees as a wood has them, so
 * many along each side, {@value #APART} centimetres apart, each a little off its place in the rows, turned any way
 * and a little bigger or smaller, the same every time; or an area of forest with an outline of its own, which
 * {@link Area} plants. Centimetres.
 */
public enum Subject {
    TREE("One tree"),
    PATCH("A patch of trees"),
    AREA("An area of forest"),
    /** Five trees so close that each of their crowns is among the next one's. */
    CLUMP("A clump of overlapping trees"),
    /** Whatever kinds are chosen: something white with something dark behind it. */
    PAIR("A white birch before an oak"),
    /** No tree at all: each leaf designed, as made, made plainer and as its proxy, at its own size. */
    LEAVES("Leaves by themselves"),
    /** One tree with every leaf on it: an oak's leaves, whatever kind the tree is, until each kind has its own. */
    IN_LEAF("One tree in leaf");

    /** How far apart a patch's trees stand, in its rows; and how much room is left between two side by side. */
    private static final double APART = 625;
    private static final double ROOM = 700;
    /** How far across one tree is taken to be. */
    private static final double ONE = 1_700;
    private static final double ASTRAY = 0.3;
    private static final double SMALLEST = 0.85;
    private static final double BIGGEST = 1.1;
    private static final double FULL = 360;
    private static final long CHANCE = 20261124L;

    private final String title;

    Subject(final String title) {
        this.title = title;
    }

    /** What it is called in the bench's window. */
    public String title() {
        return title;
    }

    /** How far apart two of it stand side by side, middle to middle, {@code rows} along a patch's side. */
    public double apart(final int rows) {
        return (this == TREE || this == IN_LEAF || this == CLUMP || this == PAIR ? ONE : rows * APART) + ROOM;
    }

    /**
     * It, of {@code kinds}, standing round {@code middle} on the ground, {@code rows} trees along a patch's side,
     * each tree held at {@code held} if any.
     */
    public List<WoodDrawn.Planted> planted(final Kinds kinds, final Vec3 middle, final Optional<Stage> held,
                                           final int rows) {
        if (this == LEAVES) {
            return List.of();
        }
        if (this == TREE || this == IN_LEAF) {
            return List.of(new WoodDrawn.Planted(kinds.first(), new Mat4(middle), 1, held));
        }
        if (this == CLUMP || this == PAIR) {
            return close(kinds, middle, held);
        }
        final Random chance = new Random(CHANCE);
        final double square = rows * APART;
        final List<WoodDrawn.Planted> planted = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            for (int along = 0; along < rows; along++) {
                final Vec3 at = middle.plus(new Vec3((along + 0.5) * APART - square / 2
                        + (chance.nextDouble() * 2 - 1) * ASTRAY * APART, 0, (row + 0.5) * APART - square / 2
                        + (chance.nextDouble() * 2 - 1) * ASTRAY * APART));
                final double times = SMALLEST + chance.nextDouble() * (BIGGEST - SMALLEST);
                final Mat4 placed = new Mat4(at).times(new Turned(new Vec3(0, 1, 0), chance.nextDouble() * FULL)
                        .matrix()).times(new Sized(times).matrix());
                planted.add(new WoodDrawn.Planted(kinds.any(chance), placed, times, held));
            }
        }
        return planted;
    }

    /** Trees standing among each other: a clump's five, or the birch and, behind it as the bench looks, the oak. */
    private List<WoodDrawn.Planted> close(final Kinds kinds, final Vec3 middle, final Optional<Stage> held) {
        final double[][] stand = this == PAIR ? new double[][] {{-60, -260, 40, 1}, {80, 260, 200, 1}}
                : new double[][] {{0, 0, 0, 1}, {330, 160, 75, 0.9}, {-300, 240, 150, 1.08}, {130, -330, 230, 0.86},
                    {-260, -250, 310, 0.95}};
        final List<WoodDrawn.Planted> planted = new ArrayList<>();
        final Random chance = new Random(CHANCE);
        for (final double[] one : stand) {
            final int which = this == CLUMP ? kinds.any(chance) : planted.isEmpty() ? Kinds.BIRCH.first()
                    : Kinds.OAK.first();
            planted.add(new WoodDrawn.Planted(which, new Mat4(middle.plus(new Vec3(one[0], 0, one[1]))).times(
                    new Turned(new Vec3(0, 1, 0), one[2]).matrix()).times(new Sized(one[3]).matrix()), one[3], held));
        }
        return planted;
    }
}
