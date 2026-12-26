package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * One square of land at its two levels, with no card: slid all the way back, the fine mesh lies on the plainer level's
 * flat triangles, everywhere and not only at its points; slid all the way out, it is the land as it is made; both cover
 * the same ground, each spot of it once, in the same kinds of ground; and where two squares meet their points are the
 * very same.
 */
class ChunkTest {

    private static final int SIZE = 32;
    private static final double FOOT = -2_000;

    private final Relief land = new Bumpy().land();
    private final Grid grid = new Grid(land);

    private Chunk chunk(final int column, final int row, final int times) {
        return new Chunk(grid, column, row, SIZE, times, FOOT, 0);
    }

    /** How far the middle and the corners of each upward triangle of {@code mesh} are off {@code level}, at most. */
    private double off(final Mesh mesh, final Relief level) {
        double most = 0;
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            if (mesh.crossed(triangle).unit().y() > 0.05) {
                Vec3 middle = new Vec3(0, 0, 0);
                for (int corner = 0; corner < 3; corner++) {
                    final Vec3 at = mesh.corner(triangle, corner);
                    most = Math.max(most, Math.abs(at.y() - level.made(at.x(), at.z())));
                    middle = middle.plus(at.times(1.0 / 3));
                }
                most = Math.max(most, Math.abs(middle.y() - level.made(middle.x(), middle.z())));
            }
        }
        return most;
    }

    /** The meshes of the ground itself, without the land's cut face. */
    private List<Levelled> ground(final Map<Skin, Levelled> all) {
        return all.entrySet().stream().filter(one -> one.getKey().finest()).map(Map.Entry::getValue).toList();
    }

    @Test
    void slidAllTheWayBackTheFineLandLiesOnThePlainerLevelsTrianglesAndAllTheWayOutOnItsOwn() {
        for (final int times : List.of(2, 4, 8, 16)) {
            final Relief plainer = land.blocks(times);
            for (final Levelled fine : ground(chunk(32, 0, times).fine())) {
                assertEquals(0, off(fine.slid(from -> 0), plainer), 1e-9, times + " times plainer");
                assertEquals(0, off(fine.slid(from -> 1), land), 1e-9);
                assertTrue(off(fine.mesh(), plainer) > 0.5, "which are not the same land");
            }
            for (final Levelled plain : ground(chunk(32, 0, times).plainAsFine())) {
                assertEquals(0, off(plain.mesh(), plainer), 1e-9);
                assertEquals(plain.mesh().points().stream().map(Vec3::y).toList(), plain.lies(), "and never slides");
            }
        }
    }

    @Test
    void bothLevelsCoverTheSameGroundOnceInTheSameKindsAndThePlainerInFarFewerTriangles() {
        final Chunk one = chunk(32, 0, 8);
        final Map<Skin, Levelled> fine = one.fine();
        final Map<Skin, Levelled> plain = one.plainAsFine();
        assertEquals(fine.keySet(), plain.keySet());
        assertTrue(fine.size() >= 3, "grass, soil and rock: " + fine.keySet());
        double whole = 0;
        for (final Skin skin : fine.keySet()) {
            final double had = level(fine.get(skin).mesh());
            assertEquals(had, level(plain.get(skin).mesh()), 1e-3, skin.toString());
            whole += had;
        }
        assertEquals(3_200.0 * 3_200, whole, 1e-3);
        assertTrue(triangles(plain) < triangles(fine) / 2, triangles(plain) + " of " + triangles(fine));
        assertEquals(3_200.0 * 3_200, one.plain().values().stream().mapToDouble(each -> level(each.mesh())).sum(),
                1e-3, "and as a land's own coarser blocks have it");
    }

    /** How much level ground is under the triangles of {@code mesh} that face up. */
    private double level(final Mesh mesh) {
        double all = 0;
        for (int triangle = 0; triangle < mesh.triangles(); triangle++) {
            final Vec3 crossed = mesh.crossed(triangle);
            assertTrue(crossed.y() > -1e-9, "no face of the land looks down");
            all += crossed.y() / 2;
        }
        return all;
    }

    private int triangles(final Map<Skin, Levelled> of) {
        return of.values().stream().mapToInt(one -> one.mesh().triangles()).sum();
    }

    @Test
    void whereTwoSquaresMeetTheirPointsAreTheVerySameAtEitherEndSoNoHoleOpens() {
        final double seam = grid.x(32);
        final Set<List<Double>> left = edge(chunk(0, 32, 4), seam);
        final Set<List<Double>> right = edge(chunk(32, 32, 4), seam);
        assertEquals(SIZE + 1, left.size());
        assertEquals(left, right);
    }

    private Set<List<Double>> edge(final Chunk chunk, final double across) {
        final Set<List<Double>> all = new HashSet<>();
        chunk.fine().forEach((skin, mesh) -> {
            for (int at = 0; at < mesh.lies().size() && skin.finest(); at++) {
                final Vec3 point = mesh.mesh().points().get(at);
                if (point.x() == across) {
                    all.add(List.of(point.z(), point.y(), mesh.lies().get(at)));
                }
            }
        });
        return all;
    }

    @Test
    void aSquareAtTheLandsEdgeIsClosedDownToItsFootAndASquareIsAWholeNumberOfThePlainerPatches() {
        final Mesh rock = chunk(0, 0, 4).fine().get(new Skin(Ground.ROCK, false)).mesh();
        assertEquals(FOOT, rock.points().stream().mapToDouble(Vec3::y).min().orElseThrow(), 0);
        for (int triangle = 0; triangle < rock.triangles(); triangle++) {
            assertTrue(rock.crossed(triangle).dot(rock.facing(triangle, 0)) > 0, "seen from outside");
        }
        assertTrue(chunk(32, 32, 4).fine().keySet().stream().filter(skin -> !skin.finest()).count() == 1);
        assertThrows(IllegalArgumentException.class, () -> new Chunk(grid, 0, 0, SIZE, 5, FOOT, 0));
    }

    @Test
    void landThatChangesAtOnceHangsASkirtFromEveryEdgeThatIsNotTheLandsOwnAndNoneStandsOverIt() {
        final Chunk hung = new Chunk(grid, 32, 0, SIZE, 8, FOOT, 300);
        for (final Map<Skin, Levelled> level : List.of(hung.fine(), hung.plainAsFine(), hung.plain())) {
            for (final Levelled mesh : level.values()) {
                for (final Vec3 point : mesh.mesh().points()) {
                    assertTrue(point.y() <= land.high(point.x(), point.z()) + 60);
                }
            }
        }
        assertTrue(triangles(hung.fine()) == triangles(chunk(32, 0, 8).fine()) + 2 * 2 * SIZE, "two of its edges are the"
                + " land's own, and two are not");
        assertEquals(3_200.0 * 3_200, hung.fine().values().stream().mapToDouble(each -> level(each.mesh())).sum(), 1e-3);
    }

    @Test
    void thePictureOfHowItFacesSaysAtEachPointWhatTheLandDoes() {
        final Layers picture = grid.facings();
        final int points = grid.patches() + 1;
        for (final int at : List.of(0, 7, 40, 64)) {
            final double[] read = picture.at(0, (at + 0.5) / points, (13 + 0.5) / points);
            final Vec3 faces = grid.faces(at, 13);
            assertEquals(faces.x(), 2 * read[0] - 1, 1.0 / 255);
            assertEquals(faces.y(), 2 * read[1] - 1, 1.0 / 255);
            assertEquals(faces.z(), 2 * read[2] - 1, 1.0 / 255);
        }
    }
}
