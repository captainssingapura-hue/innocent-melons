package melons.innocent.grounds.tenancies;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.grounds.walk.OnTheRide;
import melons.innocent.tenancies.brands.Brands;
import melons.innocent.tenancies.core.FastFood;
import melons.innocent.tenancies.core.Restaurant;
import melons.innocent.tenancies.core.Tenancy;
import melons.innocent.tenancies.lettings.Let;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.List;

/**
 * The first bench scenario of a tenancy: a hypothetical two-storey fast-food restaurant on the ride. There is no
 * building; the bench plays the host, a plain shell made of the very boxes it hands the restaurant as what that may
 * not touch, and the shell is set on the turntable. The restaurant, a top-level existence of its own, is set in the
 * shell as a map's set-up says where each tenancy is, and only once it is proved by geometry to keep within its room
 * and off what it may not touch. Neither knows anything of the ride, nor the restaurant of the shell.
 *
 * @param restaurant what is let, and what it is let
 * @param stand      the restaurant as whoever draws and walks a thing that stands has it
 * @param shell      the host the bench plays
 * @param ride       the ride with both on it
 */
public record RestaurantRide(Restaurant restaurant, Stand stand, Shell shell, OnTheRide ride) {

    /** What the two are called in the scene: the restaurant by its own address, which says nothing of its host. */
    static final String SHELL = "the shell";
    static final String TENANCY = "the restaurant";
    /** How far out the turntable reaches beyond the shell's farthest corner, for room to stand round it. */
    private static final double ROOM = 270;

    /** The restaurant trading as the invented McDaniels. */
    public RestaurantRide() {
        this(new Restaurant(new Tenancy(), new FastFood(new Brands().named("McDaniels").orElseThrow().design()
                .signage())));
    }

    private RestaurantRide(final Restaurant restaurant) {
        this(restaurant, new Stand(restaurant.kind(), new Matrix(new Tower(), List.of(new Matrix.Stood(
                restaurant.existence(TENANCY), "tenancies", "a two-storey restaurant", 0, 0)))),
                new Shell(restaurant.kept()));
    }

    private RestaurantRide(final Restaurant restaurant, final Stand stand, final Shell shell) {
        this(restaurant, stand, shell, new OnTheRide(shell.reach() + ROOM, (changes, table, top) -> changes
                .set(SHELL, shell.umbrella(), table, new Frame(new Spot(0, top + shell.footing(), 0)))
                .set(TENANCY, new Let(restaurant.room(), stand, stand.matrix().stood().getFirst()).umbrella(),
                        new Path(SHELL), new Frame()),
                List.of(new OnTheRide.Shown(new Path(SHELL), shell.faces()), new OnTheRide.Shown(new Path(TENANCY),
                        stand.faces(stand.matrix().stood().getFirst()))),
                "a hypothetical two-storey restaurant, let in a plain shell"));
    }

    public RestaurantRide {
        final List<String> problems = restaurant.renovation(restaurant.stair()).problems();
        if (!problems.isEmpty()) {
            throw new IllegalStateException("the restaurant cannot be let so: " + String.join("; ", problems));
        }
        stand.fits(stand.moves());
    }
}
