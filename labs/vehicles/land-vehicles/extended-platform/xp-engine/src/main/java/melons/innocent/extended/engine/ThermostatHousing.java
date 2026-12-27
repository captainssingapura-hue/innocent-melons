package melons.innocent.extended.engine;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * What an engine's thermostat is in, that keeps its water from the radiator until it is warm: a box on the front end of
 * what gathers the water, and low on its front the neck for the radiator's hose. The thermostat itself, the way through
 * its back, and the pipe that takes the water past the radiator while that is shut are not drawn.
 *
 * @param inside its box seen from over it: how deep it is, ahead, and how wide
 * @param over   how far over the middle of what it is on its top is
 * @param under  how far under that its bottom is
 * @param wall   how thick it is
 * @param flange how thick what it is bolted on by is
 * @param neck   its neck
 * @param round  how many points round it is drawn in
 * @param made   what it is made of
 */
public record ThermostatHousing(Section inside, double over, double under, double wall, double flange, Neck neck,
                                int round, Made made) {

    /** Its points: where it is bolted on, and the end of its neck. */
    public static final String ON = "on";
    public static final String OUT = "out";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);

    /**
     * Where the hose goes on.
     *
     * @param under how far under the middle of what it is on it is
     * @param round how far round it is outside
     * @param reach how far it reaches ahead of the box
     */
    public record Neck(double under, double round, double reach) {
    }

    /** It, called {@code name}, on what has its open front end at {@code at} and is {@code foot} outside. */
    public Part part(final String name, final Vec3 at, final Section foot) {
        final double back = flange + wall;
        final Vec3 line = at.plus(AHEAD.times(back + inside.wide() / 2));
        final Vec3 front = at.plus(new Vec3(0, -neck.under(), back + inside.wide() + wall));
        final Vec3 out = front.plus(AHEAD.times(neck.reach()));
        final List<Mesh> forms = new ArrayList<>(List.of(
                new Plate(foot.outline(round, 0), List.of(), at.plus(AHEAD.times(flange / 2)), ACROSS, UP, flange)
                        .mesh(),
                new Duct(List.of(station(line, -under + wall), station(line, over - wall)), round).mesh(),
                new BentPipe(new Course(List.of(front.minus(AHEAD.times(wall / 2)), out), 1), neck.round(), wall, round)
                        .mesh()));
        for (final double end : List.of(-under + wall / 2, over - wall / 2)) {
            forms.add(new Plate(inside.outline(round, wall), List.of(), line.plus(UP.times(end)), AHEAD, ACROSS, wall)
                    .mesh());
        }
        return new Part(name, Group.ENGINE, false, List.of(new Point(ON, at), new Point(OUT, out)),
                new Shapes(round).joined(forms), made).as(new EngineParts.ThermostatHousing());
    }

    private Duct.Station station(final Vec3 line, final double up) {
        return new Duct.Station(line.plus(UP.times(up)), AHEAD, ACROSS, inside, wall);
    }
}
