package com.example.fxsuite.vulkan.bench.subject;

/**
 * How each of a figure's soles is laid on its ground, turned at the ankle. A sole that is laid lies as its ground
 * does, whatever its shin leans: pitched, its toe up where the ground rises ahead of it, and rolled, its right
 * edge up where the ground rises to the right. One that is not laid goes with its shin, as a foot in the air
 * does; and between the two, by its share. In degrees, and shares of one. Nothing of it, for a figure whose feet
 * go as its legs take them.
 *
 * @param leftPitch  how far the ground under the left sole rises ahead
 * @param leftRoll   how far it rises to the right
 * @param leftLaid   how much the left sole is laid on it, of one
 * @param rightPitch how far the ground under the right sole rises ahead
 * @param rightRoll  how far it rises to the right
 * @param rightLaid  how much the right sole is laid on it
 */
public record Soles(double leftPitch, double leftRoll, double leftLaid, double rightPitch, double rightRoll,
                    double rightLaid) {

    /** Neither sole laid: each goes as its leg takes it. */
    public Soles() {
        this(0, 0, 0, 0, 0, 0);
    }

    /** Whether neither sole is laid at all. */
    public boolean level() {
        return leftLaid <= 0 && rightLaid <= 0;
    }
}
