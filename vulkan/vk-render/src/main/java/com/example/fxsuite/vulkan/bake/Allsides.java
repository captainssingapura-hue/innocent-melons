package com.example.fxsuite.vulkan.bake;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.layout.Filling;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Allround;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.view.Plane;
import com.example.fxsuite.vulkan.view.Skyways;

import java.util.ArrayList;
import java.util.List;

/**
 * A thing pictured from every way there is over level, on one sheet, for a card turned to the eye to stand for it: how
 * the sheet is laid out, what is asked of the baker for it, and what the card is. One sheet does for every copy of the
 * thing, however it is turned and whatever its size.
 *
 * <p>The baker is asked one picture and no more: of as many copies of the thing as there are ways, side by side in a
 * grid, each turned so that its own way looks out of the plane. They are too near each other for what each would hide
 * of the sky, so every other one stands further back, as a chequer's squares go by turns.
 *
 * @param ways   the ways it is pictured from
 * @param points how many points the sheet has along each side: each picture's own share of them need be no whole number
 * @param margin how much further than the thing reaches each picture goes, of that: what keeps the next picture out of
 *               this one where the sheet is read coarsely
 */
public record Allsides(Skyways ways, int points, double margin) {

    /** How much further back every other copy stands, of how far the thing reaches. */
    private static final double SET = 2.5;
    /** How far what stands about a point may hide sky from it, of the same. */
    private static final double REACH = 1;
    /** Counted up whenever the same thing is no longer laid out the same. */
    private static final int LAID = 1;

    public Allsides {
        if (points < 8 * ways.across() || !(margin >= 0 && margin < 1)) {
            throw new IllegalArgumentException("each picture is some points across, and a little of it margin: "
                    + points + ", " + margin);
        }
    }

    /** What a thing says of itself: its colour, which way it faces, its shape, and how high it stands round a point. */
    private List<Fact> facts() {
        return List.of(Fact.COLOUR, Fact.FACING, Fact.RELIEF, Fact.HORIZON);
    }

    /** What whoever reads the sheet goes by. */
    public Allround.Sheet sheet() {
        return new Allround.Sheet(facts(), ways, margin, 1 + SET, 1, SET);
    }

    /**
     * What is asked of the baker, of the thing that {@code described} says all of, reaching {@code reaches} centimetres
     * from its middle, as seen from every one of the ways.
     */
    public Order order(final String described, final double reaches) {
        final double wide = 2 * reaches * (1 + margin) * ways.across();
        return new Order("from all sides, laid out as " + LAID + "\n" + ways + "\n" + margin + "\n" + described,
                new Plane(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), wide, wide, reaches,
                        reaches * (1 + SET)), points, facts(), REACH * reaches, false);
    }

    /** {@code pieces}, a thing about {@code middle} reaching so far from it, as the baker is to have it. */
    public List<Stood> pieces(final List<Stood> pieces, final Vec3 middle, final double reaches) {
        final double each = 2 * reaches * (1 + margin);
        final double half = ways.across() / 2.0;
        final List<Mat4> copies = new ArrayList<>();
        for (int row = 0; row < ways.across(); row++) {
            for (int column = 0; column < ways.across(); column++) {
                copies.add(new Mat4(new Vec3((column + 0.5 - half) * each, (half - row - 0.5) * each,
                        (column + row) % 2 * SET * reaches)).times(ways.turned(column, row))
                        .times(new Mat4(middle.times(-1))));
            }
        }
        return pieces.stream().map(piece -> new Stood(piece.surface(), piece.tint(), piece.mesh(), new Mat4(), piece
                .shown(), copies.stream().map(copy -> copy.times(piece.stands())).toList())).toList();
    }

    /** The card itself: a flat square about its own middle, two across, for looks that turn it to the eye. */
    public Mesh card() {
        return new Plane(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), 2, 2, 1, 1).sheet(0);
    }

    /**
     * A copy of the card for a thing about {@code middle} that reaches so far, standing as {@code placed} says and
     * wearing the sheet whose place in the card's list is {@code wears}.
     */
    public Filling copied(final Laid laid, final Mat4 placed, final Vec3 middle, final double reaches,
                          final int wears) {
        return laid.copied(placed.times(new Mat4(middle)).times(new Sized(reaches).matrix()), wears);
    }
}
