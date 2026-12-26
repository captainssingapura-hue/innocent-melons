package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.physics.existences.Movements;

import java.util.List;
import java.util.Locale;

/**
 * The figures a walk can be tried with, told apart by what their hands have to do with a movement of the legs:
 * empty hands, one hand taken, both taken, and no hands at all.
 */
public enum Kind {

    /** A bot with nothing in its hands. */
    BARE,

    /** A bot holding a sword in one hand. */
    SWORD,

    /** A bot carrying a melon in both hands. */
    MELON,

    /** Two legs carrying a Gatling gun, with no arms. */
    GUN;

    /** What its hands keep hold of, as kinds of hold. */
    public List<Leaf<?>> holds() {
        return switch (this) {
            case SWORD -> List.of(new Movements.GenericOneHanded());
            case MELON -> List.of(new Movements.GenericCarry());
            case BARE, GUN -> List.of();
        };
    }

    /** What it is called beside the walk's own figure. */
    public String called() {
        return switch (this) {
            case BARE -> "a bare-handed bot";
            case SWORD -> "a bot with a sword";
            case MELON -> "a bot with a melon";
            case GUN -> "legs with a gun";
        };
    }

    /** The kind a walk's option calls {@code word}: bare, sword, melon or gun. */
    public Kind said(final String word) {
        return switch (word.trim().toLowerCase(Locale.ROOT)) {
            case "bare" -> BARE;
            case "sword" -> SWORD;
            case "melon" -> MELON;
            case "gun" -> GUN;
            default -> throw new IllegalArgumentException("a figure is bare, sword, melon or gun, not " + word);
        };
    }
}
