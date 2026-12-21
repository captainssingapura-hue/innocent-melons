package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.posture.Biped;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.Upright;

/**
 * A figure a walk on the core's walker may be handed for its own, in place of its bot: one that draws itself,
 * holding the posture the core says, its arms as the hands say and going on foot as the way of going does, where
 * it stands. It says how big it is, which the walker is described from, so it is walked as big as it is, and how
 * high its eyes are; and where its palms are, for what is in its hands to be drawn there. It is put on the card
 * once, before the first picture, and taken off it at the end; it is drawn by every pass of a picture, so it casts
 * its shadow, and drawn without its head where the view is from its own eyes.
 *
 * <p>What a walk draws as boxes, the walks' bot, needs nothing of this: a walk handed no such figure is as it was.
 */
public interface OwnFigure {

    /** How big it is. */
    Biped sizes();

    /** Whatever it draws itself with, put on {@code card}, its layouts as {@code laid} says. */
    void carded(Card card, Laid laid);

    /**
     * It drawn by {@code pass} as {@code camera} sees it, standing as {@code stands} puts its own frame in the
     * world, holding {@code posture} with its arms as {@code hands} say, going on foot as {@code going} does; its
     * head left out where {@code headless}.
     */
    void drawn(Pass pass, Camera camera, Mat4 stands, Upright posture, Hands hands, Leaf<?> going,
               boolean headless);

    /** Where the palm of its {@code side} hand is, in its own frame, holding so: across, up, ahead. */
    Vec3 palm(Upright posture, Hands hands, Leaf<?> going, Leg side);

    /** What it put on the card, taken off it. */
    void uncarded();
}
