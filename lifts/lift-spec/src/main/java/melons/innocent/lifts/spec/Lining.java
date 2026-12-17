package melons.innocent.lifts.spec;

import java.util.List;
import java.util.Optional;

/**
 * What a lift is lined with, said as a tunnel's panels are said of a section of road: optional, and apart from how the
 * lift is built. It is drawn and no more; neither a car's size nor what is walked into goes by it.
 *
 * @param name     what it is called
 * @param walls    the car's walls
 * @param floor    what its floor is covered with
 * @param overhead its ceiling and the light in it
 * @param bars     the bars along its walls, if it has any
 * @param mirror   what is set in the middle of its back wall, if anything is
 * @param fronts   its doors and its landings' doorways
 */
public record Lining(String name, Walls walls, Finish floor, Overhead overhead, Optional<Bars> bars,
                     Optional<Finish> mirror, Fronts fronts) {

    /**
     * A band of the walls, over the one before it.
     *
     * @param top how high over the floor it reaches, in centimetres; the last reaches the ceiling, whatever it says
     * @param of  what its panels are
     */
    public record Course(double top, Finish of) {
    }

    /**
     * Walls, in panels with some of what is behind them showing between.
     *
     * @param behind  what shows between the panels
     * @param panel   about how wide a panel is, in centimetres
     * @param between how much shows between two
     * @param courses the bands, the lowest first
     */
    public record Walls(Finish behind, double panel, double between, List<Course> courses) {

        public Walls {
            courses = List.copyOf(courses);
            if (courses.isEmpty() || between < 0 || panel <= between) {
                throw new IllegalArgumentException("walls have a course, of panels wider than what is between");
            }
            for (int at = 1; at < courses.size(); at++) {
                if (courses.get(at).top() <= courses.get(at - 1).top()) {
                    throw new IllegalArgumentException("the courses from the lowest up: " + courses.get(at));
                }
            }
        }
    }

    /**
     * The ceiling, and lamps in it, so many each way.
     *
     * @param of     what it is
     * @param lamp   what the lamps are
     * @param across how many from side to side
     * @param along  how many from back to front
     * @param wide   how much of its share of the ceiling's width a lamp fills, of one
     * @param deep   how much of its share of the ceiling's depth
     */
    public record Overhead(Finish of, Finish lamp, int across, int along, double wide, double deep) {
    }

    /**
     * Bars along the two sides and the back.
     *
     * @param high  how high over the floor the middle of each is, in centimetres
     * @param broad how broad a bar is from its foot to its top
     * @param of    what they are
     */
    public record Bars(List<Double> high, double broad, Finish of) {

        public Bars {
            high = List.copyOf(high);
        }
    }

    /**
     * What is seen of it from a landing, and of its doors from within.
     *
     * @param inside   the car's doors
     * @param landing  each landing's doors, most of what is seen while waiting
     * @param surround what is round each landing's doorway
     * @param broad    how broad that is, in centimetres
     */
    public record Fronts(Finish inside, Finish landing, Finish surround, double broad) {
    }
}
