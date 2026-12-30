package com.example.fxsuite.vulkan.flight;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * A figure a flight may be handed in place of its bot of boxes, one that draws itself as a flight has it
 * ({@link Flier}): on its feet, in the air or on its jets. It is put on the card once, before the first picture,
 * and taken off at the end; it is drawn by every pass of a picture, so it casts its shadow; and drawn without its
 * head for the view from its own eyes, which are where it says. A flight handed none draws its bot as it always did.
 */
public interface SelfDrawn {

    /** Whatever it draws itself with, put on {@code card}, its layouts as {@code laid} says. */
    void carded(Card card, Laid laid);

    /**
     * Whatever it must do on the card before a picture of it as {@code flier} has it, outside any pass: a mesh that
     * bends is bent here, since nothing may be put on the card while a picture is drawn. Nothing, unless it says so.
     */
    default void readied(final Flier flier) {
    }

    /** It drawn by {@code pass} as {@code camera} sees it, as {@code flier} has it. */
    void drawn(Pass pass, Camera camera, Flier flier);

    /** Where its eyes are in the world, as {@code flier} has it, held still where it is: its own view's eye. */
    Vec3 eyes(Flier flier);

    /** How high over its feet its head is, at its full size: what the camera behind it looks at. */
    double head();

    /** What it put on the card, taken off it. */
    void uncarded();

    /**
     * Whether it is drawing just now: where it is not, the flight's own figure is drawn as if there were none such.
     * It always is, unless it says otherwise.
     */
    default boolean draws() {
        return true;
    }
}
