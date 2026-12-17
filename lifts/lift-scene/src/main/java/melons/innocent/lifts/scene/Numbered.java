package melons.innocent.lifts.scene;

/**
 * One of a bank's lifts, by its number.
 *
 * @param at which it is from the left, from nothing
 */
record Numbered(int at) {

    /** What it is called in its bank. */
    String called() {
        return "lift " + (at + 1);
    }
}
