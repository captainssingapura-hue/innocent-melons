package melons.innocent.extended.controls;

import java.util.List;

/**
 * What is under a steering wheel said as figures, in centimetres down the shaft from the middle of the rim.
 *
 * @param shaft  how far round the shaft is, and how far down it ends
 * @param tube   the column round that
 * @param shroud the case round the column
 * @param stalks the levers out of that
 */
public record ColumnLines(WheelLines.Rod shaft, Tube tube, Tube shroud, List<Stalk> stalks) {

    public ColumnLines {
        stalks = List.copyOf(stalks);
    }

    /**
     * Something round the shaft.
     *
     * @param round how far off that its outside is
     * @param from  how far down it begins
     * @param to    and ends
     */
    public record Tube(double round, double from, double to) {
    }

    /**
     * A lever.
     *
     * @param name  what it is called
     * @param outer whether it is on the side the door is, or on the other
     * @param round how far round it is
     * @param to    how far out it ends
     * @param down  how far down it comes out of the case
     */
    public record Stalk(String name, boolean outer, double round, double to, double down) {

        /** 1 on the side the door is, -1 on the other. */
        public int side() {
            return outer ? 1 : -1;
        }
    }
}
