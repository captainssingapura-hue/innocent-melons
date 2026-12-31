package com.example.fxsuite.vulkan.render;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Sent;
import com.example.fxsuite.vulkan.device.Working;
import com.example.fxsuite.vulkan.layout.Layout;
import com.example.fxsuite.vulkan.shade.Posing;
import com.example.fxsuite.vulkan.space.Mat4;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

/**
 * Meshes bent on the card: the rule that bends them, for meshes whose points are laid out one way. A form made to be
 * bent by it ({@code new Shaped(card, bending, bender)}) is never posed in Java; many are posed in one go here, each
 * told only its pose, and their triangles for rays fitted again to them. Never while a frame is drawn.
 */
public final class Bender implements AutoCloseable {

    private final Layout points;
    private final Working rule;

    /** The rule for meshes whose points are laid out as {@code points}, on {@code card}. */
    public Bender(final Card card, final Layout points) {
        this.points = points;
        this.rule = card.working(new Posing(points).rule());
    }

    /** How the points of what it bends are laid out. */
    Layout points() {
        return points;
    }

    Working rule() {
        return rule;
    }

    /** Each of {@code forms} bent as the pose in its place among {@code poses} holds it: all done as this returns. */
    public void bent(final List<Shaped> forms, final List<List<Mat4>> poses) {
        if (forms.size() != poses.size()) {
            throw new IllegalArgumentException(forms.size() + " forms are not posed by " + poses.size());
        }
        final List<Sent> meshes = new ArrayList<>();
        final List<ByteBuffer> told = new ArrayList<>();
        for (int which = 0; which < forms.size(); which++) {
            meshes.add(forms.get(which).sent());
            told.add(forms.get(which).told(poses.get(which)));
        }
        rule.done(meshes, told);
    }

    @Override
    public void close() {
        rule.close();
    }
}
