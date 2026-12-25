package melons.innocent.grounds.pictures;

import java.util.List;

/**
 * A strip of open ground along a line, as it was found place by place: its middle and its width at each.
 *
 * @param along the places, in the line's order
 */
public record Strip(List<Centred.Across> along) {

    /** How much of the line open ground was found for, of one. */
    public double found() {
        return along.isEmpty() ? 0 : (double) along.stream().filter(one -> one.wide() > 0).count() / along.size();
    }

    /** Its widths where both its edges were found, the least first. */
    private double[] widths() {
        return along.stream().filter(one -> one.wide() > 0 && one.ended()).mapToDouble(Centred.Across::wide).sorted()
                .toArray();
    }

    /** How wide it usually is: the middle one of its widths; nothing if none was found. */
    public double typical() {
        final double[] widths = widths();
        return widths.length == 0 ? 0 : widths[widths.length / 2];
    }

    /** How wide it is where it is narrowest, the narrowest tenth left out as likely mistaken. */
    public double narrowest() {
        final double[] widths = widths();
        return widths.length == 0 ? 0 : widths[widths.length / 10];
    }

    /** How much of it opens out into ground wider than was looked across, of one. */
    public double open() {
        return along.isEmpty() ? 0 : (double) along.stream().filter(one -> one.wide() > 0 && !one.ended()).count()
                / along.size();
    }
}
