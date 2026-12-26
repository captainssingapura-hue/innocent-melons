package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Emptied;
import melons.innocent.grounds.pictures.Joined;
import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.pictures.Opened;
import melons.innocent.grounds.pictures.Picture;
import melons.innocent.grounds.pictures.Pin;
import melons.innocent.grounds.pictures.Read;
import melons.innocent.grounds.pictures.Seen;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.views.Covering;
import melons.innocent.grounds.views.MapView;
import melons.innocent.grounds.views.Views;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The resort's open ground, as the few large views it is covered by show it: every tile of the oblong its runs lie
 * in, open or under trees, in metres east and north of the place's middle. The views are read from where they are
 * kept and never fetched here; where one is missing there is nothing to read.
 *
 * @param place    the resort's place
 * @param covering the views the resort is covered by
 */
public record ResortOpen(Place place, Covering covering) {

    /** How many points along a view's left edge and along its foot show nothing of the ground. */
    private static final int LEFT = 76;
    private static final int FOOT = 34;

    /** The resort's own: its runs' oblong and a hundred metres, at zoom 18. */
    public ResortOpen() {
        this(new ResortBase().place(), new Covering(42.0900, 127.4793, 42.1121, 127.5110, 18));
    }

    /** Whether every view of the covering is kept. */
    public boolean had() {
        final Views views = new Views();
        return covering.views().stream().allMatch(view -> views.had(view, covering.wide(), covering.high()));
    }

    /** The ground as the views show it, each lying where its address says. */
    public Seen seen() throws IOException {
        final Views views = new Views();
        final List<Emptied.Lying> lying = new ArrayList<>();
        for (final MapView view : covering.views()) {
            final Picture picture = new Read(views.file(view, covering.wide(), covering.high())).picture();
            final double metres = view.metres();
            lying.add(new Emptied.Lying(picture, new Pin(picture.wide() / 2.0 - east(view.east()) / metres,
                    picture.high() / 2.0 + north(view.north()) / metres, metres, metres)));
        }
        return new Joined(lying, LEFT, FOOT);
    }

    /** The open ground of the whole oblong. */
    public Open open() throws IOException {
        return new Opened(seen()).over(east(covering.west()), north(covering.south()), east(covering.east()),
                north(covering.north()));
    }

    /** How far east of the place's middle so many degrees east is, in metres. */
    public double east(final double degrees) {
        return (degrees - place.east()) * place.eastward();
    }

    /** How far north. */
    public double north(final double degrees) {
        return (degrees - place.north()) * place.northward();
    }
}
