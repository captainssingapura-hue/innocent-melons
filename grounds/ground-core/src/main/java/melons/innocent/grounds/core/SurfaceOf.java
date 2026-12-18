package melons.innocent.grounds.core;

import com.example.fxsuite.math.graph.Directed;
import com.example.fxsuite.math.graph.Graph;
import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/** The surface of a pitch, from its pieces: the four corners of its box's top, and the lines round them. */
public record SurfaceOf(Attribute pieces) implements Derivation {

    @Override
    public String name() {
        return "the surface of a pitch";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(pieces)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final Bounds box = told.one(0, Pieces.class).box();
        final double top = box.most().up();
        final List<Corner> corners = List.of(
                new Corner("near left", new Spot(box.least().across(), top, box.least().along())),
                new Corner("near right", new Spot(box.most().across(), top, box.least().along())),
                new Corner("far right", new Spot(box.most().across(), top, box.most().along())),
                new Corner("far left", new Spot(box.least().across(), top, box.most().along())));
        final List<Directed<Corner, Straight>> lines = new ArrayList<>();
        for (int at = 0; at < corners.size(); at++) {
            lines.add(new Directed<>(corners.get(at), corners.get((at + 1) % corners.size()), new Straight()));
        }
        return new Surface(new Graph<>(corners, lines));
    }
}
