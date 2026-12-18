package melons.innocent.physics.existences;

import com.example.fxsuite.taxonomy.L0;
import com.example.fxsuite.taxonomy.L1;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Meanings;
import com.example.fxsuite.taxonomy.Taxonomy;

import java.util.List;

/**
 * The aspects of a thing: what an engine may want to be told of it, each a contract that the thing fulfils or does
 * not. An engine says which it needs and a kind of thing which it offers, by these leaves, so a mismatch is known
 * before anything runs. The set grows: a new aspect is a leaf here, and nothing that was there is touched.
 */
public record Aspects() {

    /** The tree, read from its leaves, each node with its meaning. */
    public Taxonomy tree() {
        return new Taxonomy("aspects", new Aspect(), List.of(new BoxModel(), new SolidShape(), new WalkableSurfaces(),
                new SurfaceLayout()), Meanings.INSTANCE.beside(Aspects.class));
    }

    /** The root: something an engine may ask of a thing. */
    public record Aspect() implements L0 {
    }

    // Spatial: where a thing is and is not

    public record Spatial() implements L1<Aspect> { public Aspect parent() { return new Aspect(); } }
    public record BoxModel() implements Leaf<Spatial> { public Spatial parent() { return new Spatial(); } }
    public record SolidShape() implements Leaf<Spatial> { public Spatial parent() { return new Spatial(); } }
    public record WalkableSurfaces() implements Leaf<Spatial> { public Spatial parent() { return new Spatial(); } }

    // Visible: what a thing looks like

    public record Visible() implements L1<Aspect> { public Aspect parent() { return new Aspect(); } }
    public record SurfaceLayout() implements Leaf<Visible> { public Visible parent() { return new Visible(); } }
}
