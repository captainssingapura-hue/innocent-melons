package melons.innocent.extended.exhaust;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.engine.BandJoint;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A short straight pipe folded all round, over and over, that gives as an engine rocks on its mounts and as all of it
 * grows hot, so that what is fixed to the frame behind it is not shaken.
 *
 * @param name   what it is called
 * @param from   where it begins, and which way it runs
 * @param length how long it is
 * @param out    how far round its ends are outside
 * @param wall   how thick its wall is
 * @param folds  its folds
 * @param joint  what it is held by at both ends
 */
public record ExhaustBellows(String name, Flange from, double length, double out, double wall, Folds folds,
                             BandJoint joint) {

    private static final int ROUND = 48;

    /**
     * Its folds.
     *
     * @param count how many
     * @param out   how far round it is over them
     * @param plain how much of each end has none
     */
    public record Folds(int count, double out, double plain) {
    }

    /** Where it ends, and which way what is joined on there runs. */
    public Flange to() {
        return new Flange(from.at().plus(from.way().times(length)), from.way());
    }

    /** It. Its points: "from" and "to", its ends. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(ExhaustPipe.FROM, from.at());
        named.put(ExhaustPipe.TO, to().at());
        final List<Vec3> path = new ArrayList<>(List.of(from.at()));
        final List<Double> rounds = new ArrayList<>(List.of(out));
        final double each = (length - 2 * folds.plain()) / (2 * folds.count());
        for (int k = 0; k <= 2 * folds.count(); k++) {
            path.add(from.at().plus(from.way().times(folds.plain() + k * each)));
            rounds.add(k % 2 == 0 ? out : folds.out());
        }
        path.add(to().at());
        rounds.add(out);
        return new Making(new Made(Material.STEEL, true)).part(name, Group.EXHAUST, false, named,
                new Shapes(ROUND).joined(List.of(new BentPipe(new Course(path, 1), rounds, wall, ROUND).mesh(),
                        joint.rim(from.at(), from.way(), out), joint.rim(to().at(), from.way().times(-1), out))))
                .as(new ServiceParts.ExhaustBellows());
    }
}
