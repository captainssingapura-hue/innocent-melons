package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.interaction.Hands;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.AtHand;
import melons.innocent.core.working.Operated;
import melons.innocent.core.working.Working;
import melons.innocent.towers.core.Nothing;
import melons.innocent.towers.core.PanelInScene;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The towers as one scene, and a panel crushed in play by the hands that work anything: with no window. The whole tower
 * in the first envelope stands 150 m to the left and 75 m ahead, its near face 60 m ahead.
 */
class PanelsCrushedTest {

    private static final double FACE = 7_500 - 1_500;
    private static final String TOWER = "envelopes 1";

    private final Stand stand = new Stand();
    private final Working working = new Working(new Handled().bindings());
    private final Hands hands = new Hands(new Spot(-15_000 + 250, 150, FACE - 80), 0);

    /** How far along a figure gets, walking at the face from two metres before it. */
    private double reached(final Scene scene) {
        final KeptOut kept = new KeptOut(new InScene(scene));
        Vec3 now = new Vec3(-15_000 + 250, 150, FACE - 200);
        for (int step = 0; step < 60; step++) {
            now = kept.allowed(now, now.plus(new Vec3(0, 0, 10)));
        }
        return now.z();
    }

    @Test
    void theWholeMatrixIsOneSceneWithNothingInItChangedAndEveryPanelAPartOfItsTower() {
        final Scene scene = stand.scene();
        assertEquals(17, scene.roots().size());
        assertEquals(List.of(), scene.stated(), "what is set beforehand is the design, and no state of the scene's");
        assertTrue(scene.umbrella(new Path(TOWER, "pane back 0 3")) instanceof PanelInScene);
        assertTrue(!(scene.umbrella(new Path(TOWER, "back 0 3")) instanceof Operated), "a wall is not worked");
        assertTrue(scene.umbrella(new Path("being built 1", "pane back 0 3")) instanceof PanelInScene none
                && none.faces().isEmpty(), "a panel not yet put in is there, and has nothing to it");
    }

    @Test
    void aPanelAtHandIsOfferedToBeCrushedAndCrushedItIsAStateOfTheScenesAndNoLongerInTheWay() {
        final Scene before = stand.scene();
        final AtHand hand = working.atHand(before, hands).orElseThrow();
        assertEquals(new Path(TOWER, "pane back 0 3"), hand.path());
        assertEquals(Action.CRUSH, hand.offered().getFirst().action());
        assertTrue(reached(before) < FACE, "whole, it stops whoever walks at it: " + reached(before));

        final Scene after = working.worked(before, hand.path(), Action.CRUSH);
        assertEquals(List.of(hand.path()), after.stated(), "the one thing the scene keeps");
        assertEquals(Optional.of(new Nothing()), after.state(hand.path()));
        assertTrue(((PanelInScene) after.umbrella(hand.path())).faces().isEmpty());
        assertTrue(!((PanelInScene) after.umbrella(new Path(TOWER, "pane back 0 2"))).faces().isEmpty(),
                "its neighbour is whole");
        assertTrue(reached(after) > FACE + 100, "gone, it lets in whoever flies at it: " + reached(after));
        assertEquals(after, working.worked(after, new Path(TOWER, "back 0 3"), Action.CRUSH),
                "and the wall under it is crushed by nobody");
        assertEquals(stand.faces(stand.matrix().stood().get(5), before).panels().size() - 1,
                stand.faces(stand.matrix().stood().get(5), after).panels().size(), "and one piece fewer is drawn");
    }

    @Test
    void whereAPanelWasSetNotThereBeforehandThereIsNothingAtHandAndNothingToKeep() {
        final Scene scene = stand.scene();
        final Hands empty = new Hands(new Spot(-15_000 + 250, 150, -1_500 - 80), 0);
        assertEquals(Optional.empty(), working.atHand(scene, empty), "the tower a tenth built has no panels in");
        final Path path = new Path("being built 1", "pane back 0 3");
        assertEquals(List.of(), working.worked(scene, path, Action.CRUSH).stated(),
                "crushed, it is as it was set, which the scene does not keep");
    }
}
