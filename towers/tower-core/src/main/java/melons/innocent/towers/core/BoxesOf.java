package melons.innocent.towers.core;

import hue.captains.singapura.tao.ontology.ValueObject;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Derivation;
import melons.innocent.core.attributes.Own;
import melons.innocent.core.attributes.Stage;
import melons.innocent.core.attributes.Told;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Boxes;

import java.util.ArrayList;
import java.util.List;

/**
 * The boxes a tower is inside: one round it as far up as it is closed in, and over that, where nothing closes it in, one
 * round each piece of its frame, so that whatever is small enough goes between its floors and its columns. From its
 * skeleton and how much is built alone: nothing of its faces is made for it.
 */
public record BoxesOf(Attribute skeleton, Attribute built) implements Derivation {

    /** How far anything of an envelope stands out from the lines of the columns, at most. */
    private static final double OUT = 60;

    @Override
    public String name() {
        return "the boxes of a tower";
    }

    @Override
    public List<Stage> stages() {
        return List.of(new Own(List.of(skeleton, built)));
    }

    @Override
    public ValueObject computed(final Told told) {
        final List<ValueObject> given = told.all(0, ValueObject.class);
        final Skeleton frame = (Skeleton) given.get(0);
        final Progress progress = new Progress(frame, (Built) given.get(1));
        final Made made = new Made();
        final double closed = frame.levels().get(progress.closed());
        final List<Bounds> boxes = new ArrayList<>();
        if (progress.closed() > 0) {
            boxes.add(made.box(-frame.wide() - OUT, frame.wide() + OUT, -Skeleton.SLAB, closed, -frame.deep() - OUT,
                    frame.deep() + OUT));
        }
        for (final Panel piece : new Frame(frame, progress).panels()) {
            final Bounds box = piece.box();
            final boolean beside = box.most().across() > frame.wide() + OUT;
            if (progress.closed() == 0 || beside) {
                boxes.add(box);
            } else if (box.most().up() > closed) {
                boxes.add(made.box(box.least().across(), box.most().across(),
                        Math.max(box.least().up(), closed), box.most().up(), box.least().along(),
                        box.most().along()));
            }
        }
        return new Boxes(boxes);
    }
}
