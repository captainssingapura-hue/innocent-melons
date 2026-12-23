package melons.innocent.houses.walk;

import com.example.fxsuite.texture.materials.FiredTile;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.Floors;
import melons.innocent.houses.core.Framed;
import melons.innocent.houses.core.House;
import melons.innocent.houses.core.Tiled;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Village houses gone about with no window and with nothing written for them: by the bot and by the robot dog, in at
 * the way in, about the room, up the stair where there is one and out again; stopped by a wall, a window and a post;
 * and set down on the roof, where they stand on its deck. The usual house fronts the most along, its way in 3.25 m
 * from its middle.
 */
class HousesWalkedTest {

    private final House house = new House();
    private final GoneAbout timber = new GoneAbout(house, Map.of());
    private final GoneAbout high = new GoneAbout(house, Map.of(house.floors(), new Floors(2, 300)));

    @Test
    void everyHouseIsInOneSceneAndHoldsToTheLawsOfAnyUmbrellaObject() {
        final Variations houses = new Variations();
        final Stand stand = new Stand(houses.house(), new Matrix(new Tower(), houses.stood()));
        final Scene scene = stand.scene();
        assertEquals(19, scene.roots().size());
        assertEquals(15, new Roofs(stand, houses.house()).all().size(), "all are tiled but the two bare frames and the"
                + " two with no roof yet");
        assertEquals(List.of(), new Laws(timber.scene().umbrella(new Path(GoneAbout.CALLED)), 30).problems());
    }

    @Test
    void aRoofsMeshHasEveryTileOfASlopeInACellOfItsOwnTheTwoSlopesAlikeAndAFewTrianglesToEach() {
        final Tiled tiles = new Roofs(timber.stand(), house).all().getFirst().tiles();
        final Mesh mesh = new TilesFormed(tiles).formed();
        final double cell = new FiredTile().cell();
        final long cells = mesh.ons().stream().map(on -> List.of(Math.floor(on.x() / cell), Math.floor(on.y() / cell),
                Math.floor(on.z() / cell))).distinct().count();
        assertEquals(tiles.slope() + tiles.along().count(), cells, "one slope's and the ridge's");
        assertEquals(mesh.triangles(), new TilesFormed(tiles).edges().triangles() + new TilesFormed(tiles).field()
                .triangles(), "its outline and its field are all of it");
        System.out.println("HOUSE the usual one has " + tiles.count() + " tiles in " + mesh.triangles()
                + " triangles, " + mesh.points().size() + " points");
        assertTrue(mesh.triangles() < 32L * tiles.count(), "few to each");
    }

    @Test
    void aSpotInTheRoomIsInTheHouseAndOneInTheYardIsNot() {
        final Scene scene = high.scene();
        assertEquals(Optional.of(new Path(GoneAbout.CALLED, "room 1 of storey 1")), scene.space(new Spot(200, 150,
                100)));
        assertEquals(Optional.of(new Path(GoneAbout.CALLED, "room 1 of storey 2")), scene.space(new Spot(200, 450,
                100)));
        assertEquals(Optional.empty(), scene.space(new Spot(200, 150, 500)));
    }

    @Test
    void theBotWalksInAtTheWayInAboutTheRoomAndOutAgain() {
        // in to the middle, turned to its right hand and to the side bay past the post, back, and out
        final GoneAbout.Went went = timber.went(false, "0,6,180,0.5",
                "CONTROL:0.4;SHIFT+W:2.1;@90:0.5;SHIFT+W:1;@180:0.8;SHIFT+W:1;@-90:0.5;SHIFT+W:2.4;:0.5", "in, about"
                        + " and out, one storey of timber");
        assertTrue(went.feet().stream().anyMatch(at -> at.along() < 60 && Math.abs(at.across()) < 60), "in the"
                + " middle of the room");
        assertTrue(went.feet().stream().anyMatch(at -> at.across() < -200 && at.along() < 200), "and in a side bay");
        assertTrue(went.last().along() > 380, "and out: " + went.last());
        assertTrue(went.mean() < 0.5, "a step took " + went.mean());
    }

    @Test
    void theBotIsStoppedByAWallAWindowAndAPost() {
        final KeptOut kept = new KeptOut(new InScene(timber.scene()));
        // at the window in the front's right bay, and beside it
        assertEquals(360, kept.allowed(new Vec3(320, 30, 360), new Vec3(320, 30, 320)).z(), 1e-6, "by a window");
        final GoneAbout.Went wall = timber.went(false, "7.5,1,-90,0.5", "CONTROL:0.4;SHIFT+W:2;:0.3",
                "at the end wall");
        assertTrue(wall.last().across() > 495 && wall.last().across() < 560, "before the wall: " + wall.last());
        final GoneAbout.Went window = timber.went(false, "3.2,6,180,0.5", "CONTROL:0.4;SHIFT+W:2;:0.3", "at a window");
        assertTrue(window.last().along() > 325 && window.last().along() < 390, "before the window: "
                + window.last());
        // from inside, along the ridge's line at one of the posts within
        final GoneAbout.Went post = timber.went(false, "0,0,90,0.2", "CONTROL:0.3;SHIFT+W:1.5;:0.3",
                "at a post within");
        assertTrue(post.last().across() > 100 && post.last().across() < 160, "before the post: " + post.last());
    }

    @Test
    void eitherFigureClimbsTheStairOfAHouseOfTwoStoreysAndTheBotComesDownAgain() {
        for (final boolean dog : new boolean[] {false, true}) {
            final GoneAbout.Went went = high.went(dog, "0,-2.7,-90,0.2", dog
                    ? "F;:0.8;SHIFT+W:5;@90:1;SHIFT+W:7;@90:1;SHIFT+W:1.5;:0.5"
                    : "CONTROL:0.3;SHIFT+W:1.45;@90:0.5;SHIFT+W:1.9;@90:0.5;SHIFT+W:1;:0.5", "up the stair of timber");
            assertEquals(300, went.last().up(), 2, "on the upper floor: " + went.last());
        }
        final GoneAbout.Went down = high.went(false, "0,-2.7,-90,0.2", "CONTROL:0.3;SHIFT+W:1.45;@90:0.5;SHIFT+W:2;"
                + ":0.3;@180:0.9;SHIFT+W:2.2;:0.5", "up the stair and down");
        assertTrue(down.feet().stream().anyMatch(at -> at.up() > 299), "it was up");
        assertEquals(0, down.last().up(), 1, "and is down: " + down.last());
    }

    @Test
    void theDogGoesInAndAboutAHouseOfConcrete() {
        final GoneAbout.Went went = new GoneAbout(house, Map.of(house.frame(), new Framed.Concrete())).went(true,
                "0,6,180,0.5", "F;:0.8;SHIFT+W:6;@90:1;SHIFT+W:3;:0.5", "in and about, one storey of concrete");
        assertTrue(went.last().along() < 250 && went.last().across() < -80, "in and to the side: " + went.last());
    }

    @Test
    void setDownOnTheRoofEitherStandsOnItsSlopeAndGoesUpItAndDown() {
        for (final boolean dog : new boolean[] {false, true}) {
            final GoneAbout.Went stood = timber.went(dog, "2,2,180,7", (dog ? "F;:1.5" : "CONTROL:1.5") + ";:3",
                    "set down on the roof and left");
            final double deck = 473.4 - 200 * Math.tan(Math.toRadians(28)) + 6 / Math.cos(Math.toRadians(28));
            System.out.println("HOUSE the deck there is about " + deck + " up");
            final Spot first = stood.feet().get(stood.feet().size() - 5);
            assertTrue(stood.last().minus(first).length() < 2, "it stays: " + first + ", " + stood.last());
            assertTrue(stood.last().up() > 300 && stood.last().up() < 460, "on the slope: " + stood.last());
            final GoneAbout.Went went = timber.went(dog, "2,2,180,7", (dog ? "F;:1.5" : "CONTROL:1.5")
                    + ";SHIFT+W:1;:0.5", "walking up the roof");
            assertTrue(went.last().up() > stood.last().up() + 30, "up it: " + went.last());
        }
    }

    @Test
    void aStepInsideATimberHouseIsTimed() {
        // round and round the middle bay, turning: what costs the walk most
        final GoneAbout.Went went = timber.went(false, "0,2,180,0.2", "CONTROL:0.3;SHIFT+W+@720:8;SHIFT+W+@-720:8",
                "going round inside, one storey of timber");
        final GoneAbout.Went upstairs = high.went(false, "1,0,180,3.3", "CONTROL:0.4;SHIFT+W+@720:8;SHIFT+W+@-720:8",
                "going round upstairs, of timber");
        final GoneAbout.Went dog = timber.went(true, "0,2,180,0.2", "F;:0.8;SHIFT+W+@360:8;SHIFT+W+@-360:8",
                "going round inside, one storey of timber");
        final GoneAbout.Went beside = timber.went(false, "0,5,90,0.2", "CONTROL:0.3;SHIFT+W:4;:1", "along its front");
        assertTrue(went.mean() < 1 && upstairs.mean() < 1 && beside.mean() < 1, "inside " + went.mean()
                + ", upstairs " + upstairs.mean() + ", beside " + beside.mean());
        assertTrue(dog.feet().size() > 10);
    }
}
