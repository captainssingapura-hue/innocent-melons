package melons.innocent.grounds.roofs;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Garden;
import melons.innocent.grounds.core.Holding;
import melons.innocent.grounds.core.Pitch;
import melons.innocent.grounds.core.PitchSize;
import melons.innocent.grounds.walk.Laid;
import melons.innocent.towers.core.Corners;
import melons.innocent.towers.core.CoreSize;
import melons.innocent.towers.core.Envelope;
import melons.innocent.towers.core.Footprint;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Storeys;
import melons.innocent.towers.core.Top;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.List;
import java.util.Map;

/**
 * Two towers and what is installed on their roofs, with no card: a tall one of brick with a garden on it, and a low
 * broad one with a football pitch of the game's full size on it. The towers are towers as any are, and the garden and
 * the pitch are the fixtures that stand anywhere; each tower offers its roof as a clear room, each fixture is a box,
 * and the two meet in the scene and nowhere else.
 */
public record Roofs(Stand towers, Laid fixtures) {

    static final String GARDEN = "the roof garden";
    static final String PITCH = "the roof pitch";

    /** How far in from a roof's edge its clear room begins, and how high the room is. */
    private static final double EDGE = 60;
    private static final double HEADROOM = 3_000;

    public Roofs() {
        this(new Tower(), new Pitch(), new Garden());
    }

    private Roofs(final Tower tower, final Pitch pitch, final Garden garden) {
        this(new Stand(tower, new Matrix(tower, List.of(
                new Matrix.Stood(tower.existence("the garden tower", Map.of(tower.footprint(), new Footprint(9, 13,
                        500), tower.storeys(), new Storeys(12, 450, 390), tower.envelope(), new Envelope.Punched(),
                        tower.top(), new Top.Cornice(), tower.corners(), new Corners.Stones())), "roofs",
                        "of brick, a garden on its roof", -6_000, 9_000),
                new Matrix.Stood(tower.existence("the pitch tower", Map.of(tower.footprint(), new Footprint(16, 24,
                        500), tower.storeys(), new Storeys(4, 450, 390), tower.core(), new CoreSize(2_000, 3_000),
                        tower.envelope(), new Envelope.Banded())), "roofs", "low and broad, a full pitch on its roof",
                        6_000, 9_000)))),
                new Laid(List.of(new Laid.Stood(garden, garden.existence(GARDEN, Map.of()), "installed on a roof",
                                new Spot(0, 0, 0)),
                        new Laid.Stood(pitch, pitch.existence(PITCH, Map.of(pitch.size(), new PitchSize(10_500, 6_800,
                                400), pitch.holding(), new Holding.Enclosed(20, 25, 0))), "installed on a roof",
                                new Spot(0, 0, 0)))));
    }

    /** The clear room the tower {@code one} offers on its roof, in its own frame. */
    public Bounds roof(final Matrix.Stood one) {
        final Skeleton skeleton = towers.skeleton(one);
        final double top = skeleton.levels().getLast();
        return new Bounds(new Spot(-skeleton.wide() + EDGE, top, -skeleton.deep() + EDGE), new Spot(skeleton.wide()
                - EDGE, top + HEADROOM, skeleton.deep() - EDGE));
    }

    /** The installing of the {@code which}th fixture on the roof of the {@code on}th tower. */
    public Install install(final int which, final int on) {
        final Laid.Stood fixture = fixtures.stood().get(which);
        final Matrix.Stood tower = towers.matrix().stood().get(on);
        return new Install(fixture.existence().id().address(), fixtures.umbrella(fixture), fixtures.box(fixture),
                new Path(towers.name(tower)), roof(tower));
    }

    /** Both towers in one scene, the garden installed on the first's roof and the pitch on the second's. */
    public Scene scene() {
        fixtures.fits(fixtures.moves());
        return install(1, 1).into(install(0, 0).into(towers.scene(), 0, 0), 0, 0);
    }
}
