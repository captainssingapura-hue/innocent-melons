package melons.innocent.demos.resort;

import melons.innocent.road.runs.Area;

import java.util.List;
import java.util.Optional;

/**
 * The areas of the resort's ski area that are marked on the Earth. The first is the platform on the main peak, the
 * ground of the design's joint there, where three lifts arrive and the summit building stands: its outline was drawn
 * by hand round it on a picture from above and put on the ground by three spots of that picture whose places were read
 * beside it. Each more is added here as it is marked.
 */
public record ResortAreas() {

    /** The areas. */
    public List<Area> areas() {
        return List.of(new Area("the summit platform", Optional.of("主峰"), List.of(
                new Area.Corner(42.09854, 127.48828), new Area.Corner(42.09875, 127.48858),
                new Area.Corner(42.09881, 127.48890), new Area.Corner(42.09887, 127.48909),
                new Area.Corner(42.09888, 127.48929), new Area.Corner(42.09890, 127.48953),
                new Area.Corner(42.09890, 127.48996), new Area.Corner(42.09863, 127.49014),
                new Area.Corner(42.09832, 127.49017), new Area.Corner(42.09823, 127.48966),
                new Area.Corner(42.09821, 127.48942), new Area.Corner(42.09820, 127.48924),
                new Area.Corner(42.09817, 127.48905), new Area.Corner(42.09817, 127.48879),
                new Area.Corner(42.09827, 127.48844))));
    }
}
