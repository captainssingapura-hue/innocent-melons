package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.Optional;

/**
 * One piece of a mock, in centimetres.
 *
 * @param sort  what sort of part it is, which has a colour
 * @param name  what it is called, as no other of the mock's is
 * @param mesh  its form, its middle at its own frame's
 * @param at    where that is in the vehicle's
 * @param turns how it turns as the vehicle goes, if it does
 * @param spins what it flies by that it is, if it is any of that
 */
public record Shape(Sort sort, String name, Mesh mesh, Vec3 at, Optional<Turns> turns, Optional<Spins> spins) {

    /** A sort of part, and the one plain colour of all of it. */
    public enum Sort {
        BODY("Body", "#7f97ad"),
        CABIN("Cabin", "#3f5870"),
        UNDER("Underneath", "#5b5f64"),
        LOAD("Load", "#b99a63"),
        RIDER("Rider", "#d9a32b"),
        HEAD("Rider's head", "#d9a32b"),
        EYES("Rider's eyes", "#f3ecd2"),
        LIMB("Rider's limbs", "#9b9da1"),
        WING("Wing", "#97a7a1"),
        GLASS("Windows", "#26333d"),
        /** Round where it is flown from: seen through, to whoever flies it. */
        SCREEN("Windscreen", "#c3d2d8"),
        LAMP("Lamps", "#f3ecd2"),
        TAIL("Tail lamps", "#b3261e"),
        SEAT("Seats", "#4a3a31"),
        METAL("Bare metal", "#d8d8d2"),
        SPRING("Springs", "#b3261e"),
        DECK("Deck and cabin", "#b99a63"),
        TYRE("Tyres", "#232528"),
        WHEEL("Wheels", "#d8d8d2"),
        TRACK("Tracks", "#36332f"),
        ROTOR("Rotors", "#d2a33c"),
        HITCH("Hitch", "#b8432f");

        private final String title;
        private final String colour;

        Sort(final String title, final String colour) {
            this.title = title;
            this.colour = colour;
        }

        /** What such parts are called together. */
        public String title() {
            return title;
        }

        /** Its colour, as a page says one. */
        public String colour() {
            return colour;
        }
    }

    /**
     * How a wheel turns.
     *
     * @param radius how far it is round, in centimetres
     * @param steers whether it is steered
     */
    public record Turns(double radius, boolean steers) {
    }

    /** What turns whether the vehicle goes or not, about its own frame's middle. */
    public enum Spins {
        /** About the way up, leant as it is flown. */
        ROTOR,
        /** About the way along. */
        PROPELLER,
        /** About the way up, as one of several rotors made fast to it. */
        FAN,
        /** About the way it faces itself, as a rotor whose shaft leans or lies does. */
        SHAFT
    }

    /** One that goes with a wheel, or stays where it is. */
    Shape(final Sort sort, final String name, final Mesh mesh, final Vec3 at, final Optional<Turns> turns) {
        this(sort, name, mesh, at, turns, Optional.empty());
    }

    /** One that does not turn. */
    Shape(final Sort sort, final String name, final Mesh mesh, final Vec3 at) {
        this(sort, name, mesh, at, Optional.empty());
    }
}
