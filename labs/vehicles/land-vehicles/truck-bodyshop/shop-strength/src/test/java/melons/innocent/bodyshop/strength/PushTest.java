package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.BoxSection;
import melons.innocent.bodyshop.spec.Place;
import melons.innocent.parts.core.Material;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The frame calculation against what is known by heart: a post built in at its foot, and two posts and a beam. */
class PushTest {

    private static final double STIFF = 7e6;
    private static final double STRONG = 22_000;
    private final Walls walls = new Walls(new BoxSection(8, 6, 0.5), 0.4);

    /** Two posts built in at their feet, by struts to nodes that are held, and a beam across. */
    private Skeleton portal() {
        final Place way = new Place(1, 0, 0);
        final Optional<Walls> its = Optional.of(walls);
        return new Skeleton(List.of(new Place(0, 0, 0), new Place(0, 100, 0), new Place(200, 100, 0),
                new Place(200, 0, 0), new Place(0, -3, 0), new Place(3, -3, 0), new Place(0, -3, 3),
                new Place(200, -3, 0), new Place(203, -3, 0), new Place(200, -3, 3)), List.of(
                new Member("post", 0, 1, way, its), new Member("beam", 1, 2, new Place(0, 1, 0), its),
                new Member("post", 3, 2, way, its), joint(0, 4), joint(4, 5), joint(4, 6), joint(3, 7), joint(7, 8),
                joint(7, 9)), Set.of(), List.of());
    }

    private Member joint(final int a, final int b) {
        return new Member("joint", a, b, new Place(0.3, 0.5, 0.8), Optional.empty());
    }

    private Push push(final Skeleton skeleton) {
        return new Push(skeleton, Material.ALUMINIUM, 1, List.of(4, 5, 6, 7, 8, 9));
    }

    @Test
    void aPostBentAsABuiltInOneIs() {
        final Skeleton whole = portal();
        final Skeleton post = new Skeleton(List.of(whole.nodes().get(0), whole.nodes().get(1), whole.nodes().get(4),
                whole.nodes().get(5), whole.nodes().get(6)), List.of(whole.members().getFirst(), joint(0, 2),
                joint(2, 3), joint(2, 4)), Set.of(), List.of());
        final Pushed pushed = new Push(post, Material.ALUMINIUM, 1, List.of(2, 3, 4)).until(Map.of(1, 1.0),
                new Place(1, 0, 0), 5);
        final double bears = STRONG * walls.givingWide() / 100;
        assertEquals(bears, pushed.first(), bears * 0.001, "until its foot gives");
        assertEquals(bears * 1e6 / 3 / STIFF / walls.acrossWide(), pushed.steps().get(1).moved(), 0.03);
    }

    /** Four ends of posts give: the push by its height is four times what one bears; the beam as strong as they. */
    @Test
    void twoPostsAndABeamGiveAtFourEnds() {
        final Pushed pushed = push(portal()).until(Map.of(1, 0.5, 2, 0.5), new Place(1, 0, 0), 12);
        final double all = 4 * STRONG * walls.givingWide() / 100;
        assertEquals(all, pushed.newtons(9), all * 0.12);
        assertEquals(5, pushed.steps().stream().filter(s -> !s.gave().isEmpty()).count(), 1);
    }

    @Test
    void theWorkDoneAddsUp() {
        final Pushed pushed = new Pushed(List.of(new Pushed.Step(0, 0, ""), new Pushed.Step(2, 1000, "post"),
                new Pushed.Step(12, 1000, "")));
        assertEquals(1000, pushed.first());
        assertEquals(500, pushed.newtons(1), 1e-9);
        assertEquals(1, pushed.moved(2.5), 1e-9);
        assertEquals(7, pushed.moved(60), 1e-9);
        assertEquals(Double.POSITIVE_INFINITY, pushed.moved(200));
    }
}
