package melons.innocent.building.scenes;

import com.example.fxsuite.building.Structure;
import com.example.fxsuite.taxonomy.Concrete;
import com.example.fxsuite.vulkan.bench.Walk;
import melons.innocent.building.bench.Explorer;
import melons.innocent.building.bench.Offered;
import melons.innocent.building.scene.BuildingInScene;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.doors.swing.Design;
import melons.innocent.doors.swing.Fittings;
import melons.innocent.doors.swing.Wood;
import melons.innocent.testkit.umbrella.Subject;
import melons.innocent.testkit.umbrella.UmbrellaBench;
import melons.innocent.testkit.umbrella.Worn;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Whatever is built on a bench gone about by the core engine, on the bench for umbrella objects: made one by the one
 * adapter for all buildings, a door hung in each of its doorways and lifts put in its wells, drawn
 * in its materials; walked and flown about by the bot or the robot dog, in at its doors, up its stairs and over its
 * roof.
 */
public record Explored() implements Explorer {

    @Override
    public String called() {
        return "Explore in Vulkan";
    }

    /** {@code built}, a {@code thing}, as a subject for that bench, called {@code name}, with {@code put} in it. */
    public Subject subject(final String name, final Concrete thing, final Structure built,
                           final List<Subject.Put> put) {
        final Doorways doors = new Doorways(thing, new Design.Solid(new Wood.Varnished(), Fittings.STEEL, 2, 3), built);
        final Umbrella umbrella = new BuildingInScene(built, doors).umbrella();
        final Installed lifts = new Installed(built.wells());
        final List<Subject.Put> all = new ArrayList<>(put);
        all.addAll(lifts.put(name));
        final Map<Path, List<Worn>> worn = new HashMap<>(new InMaterials(name, built, umbrella, doors).worn());
        worn.putAll(lifts.worn());
        return new Subject(name, umbrella, all, worn,
                built.waysIn().stream().mapToDouble(Structure.WayIn::across).findFirst(), new Suiting(thing).site(),
                lifts.motions());
    }

    @Override
    public Walk about(final Offered offered, final Structure structure) {
        return new UmbrellaBench(offered.name() + ", explored", List.of(subject(offered.name(),
                offered.thing(), structure, List.of()))).walk().beside();
    }
}
