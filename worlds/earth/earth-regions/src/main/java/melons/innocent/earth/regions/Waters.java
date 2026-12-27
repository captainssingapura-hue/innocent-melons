package melons.innocent.earth.regions;

/**
 * Where rain that falls on the ground runs: down to the sea or off its edge, out of every hollow at its lowest lip.
 *
 * @param ground the ground
 */
record Waters(Ground ground) {

    /** From how many square kilometres the water of each cell comes. */
    float[] drained() {
        final int cells = ground.cells();
        final int[] to = new int[cells];
        final int[] order = new int[cells];
        final boolean[] met = new boolean[cells];
        final Lowest next = new Lowest();
        for (int cell = 0; cell < cells; cell++) {
            if (ground.edge(cell) || ground.metres()[cell] < 0) {
                to[cell] = -1;
                met[cell] = true;
                next.add(ground.metres()[cell], cell);
            }
        }
        int many = 0;
        // from the lowest up: what is first come to from a cell runs down to it
        while (!next.isEmpty()) {
            final double level = next.number();
            final int cell = next.next();
            order[many++] = cell;
            for (int one = 0; one < 9; one++) {
                final int beside = ground.beside(cell, one / 3 - 1, one % 3 - 1);
                if (beside >= 0 && !met[beside]) {
                    met[beside] = true;
                    to[beside] = cell;
                    next.add(Math.max(level, ground.metres()[beside]), beside);
                }
            }
        }
        return summed(order, to);
    }

    private float[] summed(final int[] order, final int[] to) {
        final float[] drained = new float[order.length];
        for (int one = order.length - 1; one >= 0; one--) {
            final int cell = order[one];
            drained[cell] += (float) (Ground.KM * Ground.KM * ground.narrow(cell));
            if (to[cell] >= 0 && ground.metres()[to[cell]] >= 0) {
                drained[to[cell]] += drained[cell];
            }
        }
        return drained;
    }
}
