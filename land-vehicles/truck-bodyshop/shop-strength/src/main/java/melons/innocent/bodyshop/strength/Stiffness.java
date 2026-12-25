package melons.innocent.bodyshop.strength;

import melons.innocent.bodyshop.spec.Place;

/**
 * How a member resists its ends being moved and turned: twelve ways, three moves and three turns at each end, in its
 * own frame and in the cell's. An end that has given turns nearly freely.
 *
 * @param member the member
 * @param from   where its one end is
 * @param to     and the other
 * @param stiff  how stiff its metal is, in newtons a square centimetre
 */
record Stiffness(Member member, Place from, Place to, double stiff) {

    /** What is left of an end's hold once it has given: a little, as metal hardens. */
    private static final double LEFT = 0.01;
    /** A joint is held as by a solid block so wide. */
    private static final double BLOCK = 12;
    private static final double SHEAR = 2.6;

    /** Its three ways: along it, the way its width runs, and the way its depth does. */
    Place[] ways() {
        final Place way = to.minus(from).unit();
        final Place wide = member.facing().minus(way.times(member.facing().dot(way))).unit();
        final Place deep = new Place(way.up() * wide.along() - way.along() * wide.up(),
                way.along() * wide.across() - way.across() * wide.along(),
                way.across() * wide.up() - way.up() * wide.across());
        return new Place[] {way, wide, deep};
    }

    /** In its own frame, {@code gone} saying which end has given. */
    double[][] own(final boolean[] gone) {
        final double[][] k = new double[12][12];
        final double length = to.minus(from).length();
        final double solid = Math.pow(BLOCK, 4) / 12;
        final double pull = stiff * member.walls().map(Walls::area).orElse(BLOCK * BLOCK) / length;
        final double twist = stiff / SHEAR * member.walls().map(Walls::twisting).orElse(2 * solid) / length;
        pair(k, 0, pull);
        pair(k, 3, twist);
        final double one = gone[0] ? LEFT : 1;
        final double other = gone[1] ? LEFT : 1;
        bent(k, stiff * member.walls().map(Walls::acrossWide).orElse(solid), length, one, other, new int[] {1, 5}, 1);
        bent(k, stiff * member.walls().map(Walls::acrossDeep).orElse(solid), length, one, other, new int[] {2, 4}, -1);
        return k;
    }

    private void pair(final double[][] k, final int way, final double much) {
        k[way][way] += much;
        k[way + 6][way + 6] += much;
        k[way][way + 6] -= much;
        k[way + 6][way] -= much;
    }

    /** Bent in one plane, moved the way {@code at[0]} and turned about {@code at[1]}; each end holding so much. */
    private void bent(final double[][] k, final double much, final double length, final double one,
                      final double other, final int[] at, final int turn) {
        final double by = 4 - one * other;
        final int[] all = {at[0], at[1], at[0] + 6, at[1] + 6};
        final double shear = 12 * (one + other + one * other) / by / Math.pow(length, 3);
        final double first = 6 * one * (2 + other) / by / (length * length) * turn;
        final double second = 6 * other * (2 + one) / by / (length * length) * turn;
        final double both = 6 * one * other / by / length;
        final double[][] four = {
                {shear, first, -shear, second},
                {first, 12 * one / by / length, -first, both},
                {-shear, -first, shear, -second},
                {second, both, -second, 12 * other / by / length}};
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                k[all[i]][all[j]] += much * four[i][j];
            }
        }
    }

    /** {@code moves}, twelve in the cell's frame, in its own. */
    double[] turned(final double[] moves) {
        final Place[] ways = ways();
        final double[] own = new double[12];
        for (int k = 0; k < 12; k += 3) {
            final Place move = new Place(moves[k], moves[k + 1], moves[k + 2]);
            for (int i = 0; i < 3; i++) {
                own[k + i] = ways[i].dot(move);
            }
        }
        return own;
    }

    /** {@link #own} in the cell's frame. */
    double[][] placed(final boolean[] gone) {
        final double[][] own = own(gone);
        final Place[] ways = ways();
        final double[][] turn = new double[3][3];
        for (int i = 0; i < 3; i++) {
            turn[i] = new double[] {ways[i].across(), ways[i].up(), ways[i].along()};
        }
        final double[][] half = new double[12][12];
        final double[][] all = new double[12][12];
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                for (int m = 0; m < 3; m++) {
                    half[i][j] += own[i][j / 3 * 3 + m] * turn[m][j % 3];
                }
            }
        }
        for (int i = 0; i < 12; i++) {
            for (int j = 0; j < 12; j++) {
                for (int m = 0; m < 3; m++) {
                    all[i][j] += turn[m][i % 3] * half[i / 3 * 3 + m][j];
                }
            }
        }
        return all;
    }
}
