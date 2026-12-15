package melons.innocent.core.moves;

import melons.innocent.core.subworld.Pacing;

/**
 * What a figure manages of itself on a surface, all by its own size: how high a rise it steps, the highest thing it
 * climbs, the widest gap it strides across and the steepest slope it goes up. A gap its body does not fit into it
 * cannot fall into, so it strides across one as wide as itself.
 *
 * @param figure how big it is, and how high it steps
 * @param climbs the highest it climbs, in centimetres
 * @param gap    the widest gap it strides across
 * @param steep  the steepest it goes up, a rise for a run
 * @param stance how its feet may be set down beside the line it goes along
 */
public record Limits(Pacing.Figure figure, double climbs, double gap, double steep, Stance stance) {

    private static final double STEPS = 0.16;
    private static final double CLIMBS = 1.1;
    private static final double FOOT = 0.064;
    private static final double REACH = 0.16;

    /** What a figure so wide and so tall manages. */
    public Limits(final double wide, final double tall) {
        this(new Pacing.Figure(wide, tall, tall * STEPS), tall * CLIMBS, wide, 1,
                new Stance(tall * FOOT, tall * REACH));
    }

    /** How high a rise it steps up or down. */
    public double steps() {
        return figure.steps();
    }
}
