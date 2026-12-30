package com.example.fxsuite.vulkan.device;

import com.example.fxsuite.vulkan.layout.Filling;
import org.lwjgl.vulkan.VkCommandBuffer;

import java.util.List;
import java.util.Optional;

import static org.lwjgl.vulkan.VK13.*;

/**
 * A wide picture worked over once its scene is drawn and before anything is made of it: so many looks in turn, each
 * covering the whole picture and reading two, the scene's colours as the look before left them and the scene's
 * depths as numbers, and writing wide colours. The looks draw by turns on a second picture and on the scene's own,
 * so they come two at a time and what the last leaves is the scene. What any of them does with what it reads is
 * theirs: the kit knows nothing of it.
 *
 * <p>And a frame parted while it is drawn, for looks that read what is behind them: the second picture then holds
 * what was drawn before them, and the depths are read by them as they are here.
 *
 * <p>The depths are read as they were drawn, a pixel at a time and never blended with a neighbour's: one for the
 * nearest there is down to nothing for the furthest.
 */
final class Reworked {

    private final Kept<Of.Sampler> nearest;
    private List<Covering> with = List.of();
    private List<Filling> told = List.of();
    /** Whether the frame being drawn was parted, its depths left ready to be read. */
    private boolean parted;

    Reworked(final Reach reach) {
        this.nearest = new Sampling(reach).nearest("the reading of a wide picture's depths");
    }

    /** The looks it is worked over by from the next frame on, in turn, and what each is told; none, not at all. */
    void asked(final List<Covering> looks, final List<Filling> each) {
        if (looks.size() % 2 != 0 || looks.size() != each.size()) {
            throw new IllegalArgumentException("a wide picture is worked over by looks two at a time, each told its "
                    + "own: not by " + looks.size() + " told " + each.size());
        }
        for (int step = 0; step < looks.size(); step++) {
            final Covering look = looks.get(step);
            if (look.onto() != Covering.Onto.WIDE || look.covered().pictures() != 2
                    || !each.get(step).layout().equals(look.covered().told())) {
                throw new IllegalArgumentException("a look a wide picture is worked over by reads two pictures, its "
                        + "colours and its depths, writes wide colours, and is told what it reads as its own");
            }
        }
        this.with = List.copyOf(looks);
        this.told = List.copyOf(each);
    }

    /** A frame begun: not parted yet. */
    void begun() {
        parted = false;
    }

    /**
     * The frame being drawn on {@code at} parted where it has come to, drawing on it having ended: what is drawn so
     * far copied onto the second picture, and its depths made ready to be read as numbers while they are still
     * tested against, for the looks drawn from now on that read what is behind them.
     */
    void parted(final Strokes strokes, final Levels at) {
        strokes.moved(at.scene().image(), Move.TO_BE_READ);
        strokes.moved(at.other().image(), Move.TO_BE_FILLED_FIRST);
        strokes.copied(at.scene().image(), at.other().image(), at.wide(0), at.tall(0));
        strokes.moved(at.other().image(), Move.FILLED_TO_BE_SAMPLED);
        strokes.moved(at.scene().image(), Move.COPIED_TO_BE_DRAWN_ON);
        strokes.moved(at.depths().image(), Move.TO_BE_LOOKED_UP_AND_AGAINST);
        parted = true;
    }

    /** Whether it is worked over at all. */
    boolean any() {
        return !with.isEmpty();
    }

    /** How depths are read. */
    Kept<Of.Sampler> nearest() {
        return nearest;
    }

    /**
     * The scene in {@code at}, just drawn and made ready to be read, worked over by {@code commands}: its depths made
     * ready to be read, each look drawn, and the depths made ready to be drawn against again.
     */
    void done(final Wide wide, final VkCommandBuffer commands, final Strokes strokes, final Levels at) {
        if (with.isEmpty() && !parted) {
            return;
        }
        if (!parted) {
            strokes.moved(at.depths().image(), Move.TO_BE_LOOKED_UP);
        }
        for (int step = 0; step < with.size(); step++) {
            final Sheet onto = step % 2 == 0 ? at.other() : at.scene();
            strokes.moved(onto.image(), Move.TO_BE_DRAWN_ON);
            wide.covered(commands, onto.view(), at.wide(0), at.tall(0), with.get(step), at.reworking(step % 2),
                    told.get(step), Optional.empty());
            strokes.moved(onto.image(), Move.TO_BE_SAMPLED);
        }
        strokes.moved(at.depths().image(), Move.LOOKED_UP_TO_BE_DRAWN_AGAINST);
    }

    void close() {
        nearest.close();
    }
}
