package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bake.Gallery;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Surface;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Another thing standing in for far trees than the draped sheet, tried beside it: written as a form and named, nothing
 * else of how woods are drawn is touched; and going from one to the other lets go of all that was made for the first.
 */
@Tag("slow")
class WoodFormsOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";
    @TempDir
    private Path kept;
    private String before;

    /** A flat lid over a cell, all one green: hardly a wood, but a form. */
    private record Lid() implements WoodForm {

        @Override
        public List<Fact> facts() {
            return List.of(Fact.COLOUR);
        }

        @Override
        public int layers() {
            return 1;
        }

        @Override
        public Layers picture(final Bake bake) {
            return bake.worn();
        }

        @Override
        public Surface surface() {
            return new Surface(new Colour(0.1, 0.3, 0.1), List.of(), new Colour(0, 0, 0), 1);
        }

        @Override
        public Layers afar() {
            return new Layers(1, List.of(new int[] {0xff103010}));
        }

        @Override
        public Raised raised(final WoodBake asked, final TreesFormed formed, final Bake had, final int across) {
            final Forming forming = new Forming(new Vec3(0, -1e9, 0));
            final double half = WoodCell.SIZE / 2;
            final Vec3 up = new Vec3(0, 1, 0);
            final int first = forming.point(new Vec3(-half, 2_000, -half), up);
            final int second = forming.point(new Vec3(half, 2_000, -half), up);
            final int third = forming.point(new Vec3(half, 2_000, half), up);
            final int fourth = forming.point(new Vec3(-half, 2_000, half), up);
            forming.faced(first, second, third);
            forming.faced(first, third, fourth);
            return new Raised(forming.formed(), asked.view().middle());
        }
    }

    @BeforeEach
    void bakesAreKeptApart() {
        before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
    }

    @AfterEach
    void andAsTheyWereAfter() {
        if (before == null) {
            System.clearProperty(BAKED_DIR);
        } else {
            System.setProperty(BAKED_DIR, before);
        }
    }

    @Test
    void oneFormGivesWayToAnotherAndLeavesNothingOfItself() {
        final Relief land = new Relief(new Copse(), 200_000, 200_000, 100_000, 2_500);
        try (Card card = new Card(); Gallery gallery = new Gallery(card)) {
            final Laid laid = new Laid().asking(card.rays());
            try (WoodsDrawn woods = new WoodsDrawn(card, laid, land, new Copse().grown(land::high), gallery,
                    new Reach(), how -> how == WoodsShown.NEAR ? Optional.of(new Lid()) : how.form())) {
                woods.dials().getLast().set(0);
                final Vec3 eye = new Vec3(-90_000, 6_500, -90_000);
                final double bare = card.memory().carded();
                final double[] held = new double[2];
                for (int round = 0; round < 4; round++) {
                    final WoodsShown how = round % 2 == 0 ? WoodsShown.BAKED : WoodsShown.NEAR;
                    woods.dials().getFirst().set(how.ordinal());
                    woods.readied(eye);
                    while (!woods.settled()) {
                        woods.readied(eye);
                    }
                    final double now = card.memory().carded();
                    assertTrue(now > bare, "its sheets are on the card");
                    assertTrue(woods.said().contains(" 0 cells every tree"), woods.said());
                    // the first time, what bakes holds a little of its own; after, the bakes are found kept
                    assertTrue(round < 2 || now <= held[round % 2] + 0.01, how + " again holds " + now + ", and held "
                            + held[round % 2]);
                    held[round % 2] = now;
                }
                assertTrue(held[1] < held[0], "a lid holds less than a sheet: " + held[1] + ", " + held[0]);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
