package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.grounds.pieces.Cutting;
import melons.innocent.grounds.pieces.Piece;
import melons.innocent.grounds.real.LandCover;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.Valley;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A piece's land at two levels on the card, seen by whoever strolls across it, with no window: where all of it has slid
 * out it is the land as fine as it is made, where none has it is the plainer level drawn by itself, and going from the
 * one to the other as the eye goes changes far less from picture to picture than changing at once. Passed over where
 * the data is not in the cache.
 */
@Tag("slow")
class LevelsOnTheCardTest {

    @BeforeEach
    void theDataIsThere() {
        final Place valley = new Valley().place();
        Assumptions.assumeTrue(new MappedWaters(valley).had() && new LandCover().had(valley.north(), valley.east()),
                "the valley's data is not in the cache");
    }

    private Asked light() {
        final Asked asked = new Asked(1, true, new Asked.Sun(48, 232));
        asked.brightness(new Asked.Brightness(true, true, 0, 0.02));
        // rays meet the land as it was sent and not as it has slid; the sun's own picture has it as it is drawn
        asked.shadowing(Shadowing.PICTURE);
        return asked;
    }

    @Test
    void slidOutItIsTheFinestLandSlidBackThePlainerOneAloneAndItGoesFromOneToTheOtherWithNoLeap() throws IOException {
        final Setting setting = new Setting(8, new Round(), new Band(40, 60, true), Setting.Rays.DRAWN);
        try (Card card = new Card()) {
            try (Strolled strolled = new Strolled(card, new Piece(Cutting.HILL, 250, Set.of()), setting, light());
                 Canvas canvas = card.canvas(960, 720)) {
                final Stroll stroll = new Stroll(strolled.land(), Cutting.HILL.facing(), Stroll.WALKING);
                final Camera seen = stroll.camera(10);
                final int open = strolled.viewing().open(canvas);
                final Picture finest = strolled.taken(canvas, Change.NEVER, seen);
                setting.dials().get(2).set(300);
                setting.dials().get(3).set(300);
                assertEquals(0, new Difference(finest, strolled.taken(canvas, Change.BLENDED, seen), open).apart()
                        .most(), "all of it has slid out");
                setting.dials().get(2).set(0);
                setting.dials().get(3).set(0);
                final Picture plain = strolled.taken(canvas, Change.AT_ONCE_LIT, seen);
                final Difference.Apart apart = new Difference(plain, strolled.taken(canvas, Change.BLENDED, seen), open)
                        .apart();
                System.out.println("LEVELS none slid out, against the plainer alone: " + apart.said());
                assertTrue(apart.mean() < 0.05, apart.said());
                assertTrue(new Difference(finest, plain, open).apart().mean() > 1, "which are two different lands");
                setting.dials().get(2).set(40);
                setting.dials().get(3).set(60);
                for (final Change change : Change.values()) {
                    written(strolled.taken(canvas, change, seen), "levels-" + change.title());
                }
                final Strolled.Came blended = strolled.strolled(canvas, Change.BLENDED, stroll::camera, 5, 10, 15);
                final Strolled.Came once = strolled.strolled(canvas, Change.AT_ONCE, stroll::camera, 5, 10, 15);
                System.out.println("LEVELS sliding: " + blended.said() + "\nLEVELS at once: " + once.said());
                assertTrue(blended.worst() < once.worst() / 4, blended.said() + "; at once " + once.said());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private void written(final Picture picture, final String name) throws IOException {
        final Path to = Path.of("target", "card", name + ".png");
        Files.createDirectories(to.getParent());
        ImageIO.write(picture.image(), "png", to.toFile());
    }
}
