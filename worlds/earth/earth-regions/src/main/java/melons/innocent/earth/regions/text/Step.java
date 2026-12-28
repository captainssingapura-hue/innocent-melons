package melons.innocent.earth.regions.text;

/**
 * So many cells one way.
 *
 * @param way which way
 * @param far how many cells
 */
record Step(Way way, int far) {

    Step {
        if (far < 1) {
            throw new IllegalArgumentException("a step goes somewhere: " + far);
        }
    }
}
