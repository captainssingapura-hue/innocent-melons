package melons.innocent.extended.coupling;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A fifth wheel on its two brackets, as parts and how they are joined: what draws a semitrailer by the pin under its
 * nose and bears that nose, letting it turn, and rock over a hump; and shuts by itself round the pin as it comes in.
 *
 * @param at    the middle of its top, where the trailer's pin comes to
 * @param size  how big it is
 * @param floor how high what its brackets stand on is
 * @param holds the pin it is for
 */
public record FifthWheelCoupling(Vec3 at, FifthWheelSize size, double floor, TrailerPin holds) {

    /** What it is called. */
    public static final String NAME = "fifth wheel";
    /** What the place on it is called where the trailer's pin comes to. */
    public static final String PIN = "trailer's pin";
    private static final String PIVOT = "pivot";
    private static final String JAW = "jaw";
    private static final String SHAFT = "yoke shaft";
    private static final String LEVER = "lever";
    private static final String HOOK = "handle";
    private static final String FOOT = "foot";

    public FifthWheelCoupling {
        if (at.y() - floor < size.pivot() + 5) {
            throw new IllegalArgumentException("a fifth wheel's pins at least 5 cm over what it stands on: "
                    + (at.y() - floor));
        }
    }

    /** The most sold one, for the two-inch pin. */
    public FifthWheelCoupling(final Vec3 at, final double floor) {
        this(at, new FifthWheelSize(), floor, new TrailerPin());
    }

    /** Where its right bracket stands; its left is its mirror. */
    public Vec3 stands() {
        return rocker().stands();
    }

    /** How it is joined, its right bracket on {@code carrier} at the point {@code named}, its left one likewise. */
    public List<Connection> on(final Part carrier, final String named) {
        final Part bracket = bracket();
        final Part pin = pin();
        final Part wheel = wheel();
        final Part yoke = yoke();
        final Part lever = lever();
        return List.of(joined(carrier, named, bracket, FOOT, Joining.BOLTED),
                joined(bracket, PIVOT, pin, PIVOT, Joining.SEATED),
                joined(pin, PIVOT, wheel, PIVOT + ", right", Joining.HINGE),
                joined(wheel, JAW + ", right", jaw(), JAW, Joining.HINGE),
                joined(wheel, SHAFT, yoke, SHAFT, Joining.SLIDING), joined(yoke, SHAFT, spring(), SHAFT,
                        Joining.SEATED), joined(wheel, LEVER, lever, LEVER, Joining.HINGE),
                joined(lever, HOOK, handle(), HOOK, Joining.HINGE));
    }

    /** Its casting. */
    public Part wheel() {
        final Vec3 pin = rocker().turns();
        final Vec3 jaw = jaws().turns();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(PIVOT + ", right", pin);
        named.put(PIVOT + ", left", other(pin));
        named.put(JAW + ", right", jaw);
        named.put(JAW + ", left", other(jaw));
        named.put(SHAFT, lock().through());
        named.put(LEVER, lock().turns());
        named.put(PIN, at);
        return part(NAME, false, false, named, new FifthWheel(at, size).meshes(), new ServiceParts.FifthWheel());
    }

    /** One of the brackets it stands on, and one of the pins it rocks on. */
    Part bracket() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(FOOT, rocker().stands());
        named.put(PIVOT, rocker().turns());
        return part(NAME + " bracket", true, false, named, rocker().bracket(), new ServiceParts.FifthWheelBracket());
    }

    Part pin() {
        return part(NAME + " rocking pin", true, true, Collections.singletonMap(PIVOT, rocker().turns()),
                List.of(rocker().pin()), new ServiceParts.FifthWheelPin());
    }

    /** One of its jaws, and what shuts and opens them. */
    Part jaw() {
        return part(NAME + " jaw", true, true, Collections.singletonMap(JAW, jaws().turns()), jaws().meshes(),
                new ServiceParts.LockJaw());
    }

    Part yoke() {
        return part(NAME + " yoke", false, true, Collections.singletonMap(SHAFT, lock().through()), lock().yoke(),
                new ServiceParts.JawYoke());
    }

    Part spring() {
        return part(NAME + " spring", false, true, Collections.singletonMap(SHAFT, lock().through()),
                List.of(lock().spring()), new ServiceParts.JawSpring());
    }

    Part lever() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(LEVER, lock().turns());
        named.put(HOOK, lock().hooked());
        return part(NAME + " lever", false, true, named, lock().lever(), new ServiceParts.JawLever());
    }

    Part handle() {
        return part(NAME + " handle", false, false, Collections.singletonMap(HOOK, lock().hooked()),
                List.of(lock().handle()), new ServiceParts.JawHandle());
    }

    private Part part(final String name, final boolean paired, final boolean bare, final Map<String, Vec3> named,
                      final List<Mesh> made, final Leaf<?> kind) {
        return new Making(new Made(Material.STEEL, bare)).part(name, Group.COUPLING, paired, named,
                new Shapes(8).joined(made)).as(kind);
    }

    private Connection joined(final Part carrier, final String at, final Part carried, final String to,
                              final Joining how) {
        return new Connection(carried.name() + " on the " + carrier.name(), carrier, at, carried, to, how);
    }

    private Rocker rocker() {
        return new Rocker(at, size, floor);
    }

    private LockJaw jaws() {
        return new LockJaw(at, holds);
    }

    private JawLock lock() {
        return new JawLock(at, size);
    }

    private Vec3 other(final Vec3 place) {
        return new Vec3(2 * at.x() - place.x(), place.y(), place.z());
    }
}
