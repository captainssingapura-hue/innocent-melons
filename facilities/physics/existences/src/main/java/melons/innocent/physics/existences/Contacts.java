package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * Contacts: what of a mover touches the surface it goes over, told apart by how well it holds there. How well that is
 * depends as much on what is touched and on the state that is in, so it is no fact of these alone.
 *
 * <p>Each node is a record, its parent in its type; what each means is beside this class, in {@code Contacts.md}.
 */
public record Contacts() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("contacts", new Contact(), List.of(new RoadTyre(), new OffRoadTyre(), new WinterTyre(),
                new Shoe(), new Paw(), new MetalFoot(), new RubberTrack(), new SteelTrack(), new Ski(),
                new Bodywork()), Meanings.INSTANCE.beside(Contacts.class));
    }

    /** The root: what of a mover touches the surface it goes over. */
    public record Contact() implements L0 {
    }

    // Tyres: rubber with air in it, which rolls
    public record Tyre() implements L1<Contact> { public Contact parent() { return new Contact(); } }
    public record RoadTyre() implements Leaf<Tyre> { public Tyre parent() { return new Tyre(); } }
    public record OffRoadTyre() implements Leaf<Tyre> { public Tyre parent() { return new Tyre(); } }
    public record WinterTyre() implements Leaf<Tyre> { public Tyre parent() { return new Tyre(); } }

    // Feet: set down and lifted
    public record Foot() implements L1<Contact> { public Contact parent() { return new Contact(); } }
    public record Shoe() implements Leaf<Foot> { public Foot parent() { return new Foot(); } }
    public record Paw() implements Leaf<Foot> { public Foot parent() { return new Foot(); } }
    public record MetalFoot() implements Leaf<Foot> { public Foot parent() { return new Foot(); } }

    // Tracks: laid down before the wheels and taken up behind them
    public record Track() implements L1<Contact> { public Contact parent() { return new Contact(); } }
    public record RubberTrack() implements Leaf<Track> { public Track parent() { return new Track(); } }
    public record SteelTrack() implements Leaf<Track> { public Track parent() { return new Track(); } }

    // What only slides
    public record Slider() implements L1<Contact> { public Contact parent() { return new Contact(); } }
    public record Ski() implements Leaf<Slider> { public Slider parent() { return new Slider(); } }
    public record Bodywork() implements Leaf<Slider> { public Slider parent() { return new Slider(); } }
}
