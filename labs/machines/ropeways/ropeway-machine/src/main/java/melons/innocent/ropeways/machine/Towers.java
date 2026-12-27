package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.aspects.Contracts;
import melons.innocent.core.aspects.Offers;
import melons.innocent.core.attributes.Attribute;
import melons.innocent.core.attributes.Existence;
import melons.innocent.core.attributes.Id;
import melons.innocent.core.attributes.Kind;
import melons.innocent.core.attributes.Slot;
import melons.innocent.core.attributes.Source;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Massed;
import melons.innocent.physics.existences.Aspects;
import melons.innocent.ropeways.existences.Ropeways;

import java.util.HashMap;
import java.util.Map;

/**
 * A tower of a ropeway's line as a kind of existence, asked for by itself. It is given which line it is of and which of
 * that line's towers it is; where it stands is had from the line, and its size from that. Its boxes, its solid shape
 * and what it is drawn as go by its size alone, so that towers of one size share them.
 */
public record Towers() {

    /** What it is called among kinds. */
    public Kind kind() {
        return new Kind("ropeway towers");
    }

    /** The line it is of. */
    public Attribute line() {
        return its("line");
    }

    /** Which of the line's towers it is. */
    public Attribute number() {
        return its("number");
    }

    /** Where it stands and how high it holds the rope. */
    public Attribute stands() {
        return its("stands");
    }

    /** What its own shape goes by. */
    public Attribute size() {
        return its("size");
    }

    /** The boxes it is in. */
    public Attribute boxes() {
        return its("boxes");
    }

    /** Its shape, as it is met. */
    public Attribute solid() {
        return its("solid");
    }

    /** What it is drawn as. */
    public Attribute drawn() {
        return its("drawn");
    }

    private Attribute its(final String name) {
        return new Attribute(kind(), name);
    }

    /** The tower of {@code line} numbered so, the first of them being nothing. */
    public Existence one(final Id line, final int number) {
        return new Existence(new Id(kind(), line.address() + ", tower " + (number + 1)), Map.of(line(), line, number(),
                new Number(number)));
    }

    /** Every attribute it has, and where each comes from, {@code lines} being the kind of what it is of. */
    public Map<Attribute, Slot> slots(final Lines lines) {
        final Map<Attribute, Slot> slots = new HashMap<>();
        slots.put(line(), new Slot(Id.class, new Source.Given()));
        slots.put(number(), new Slot(Number.class, new Source.Given()));
        slots.put(stands(), new Slot(Tower.class, new Source.Derived(new TowerStands(line(), number(), lines.held()))));
        slots.put(size(), new Slot(Size.class, new Source.Derived(new TowerSize(line(), stands(), lines.lift()))));
        slots.put(boxes(), new Slot(Boxes.class, shape(TowerShapeOf.Which.BOXES)));
        slots.put(solid(), new Slot(Massed.class, shape(TowerShapeOf.Which.SOLID)));
        slots.put(drawn(), new Slot(Meshed.class, shape(TowerShapeOf.Which.DRAWN)));
        return slots;
    }

    private Source shape(final TowerShapeOf.Which which) {
        return new Source.Derived(new TowerShapeOf(which, size()));
    }

    /** What it offers whoever asks for an aspect of it. */
    public Offers offers() {
        return new Offers(new Ropeways.LineTower(), Map.of(new Aspects.BoxModel(), boxes(), new Aspects.SolidShape(),
                solid()));
    }

    /** What the answers to those are. */
    public Contracts contracts() {
        return new Contracts().and(new Aspects.BoxModel(), Boxes.class).and(new Aspects.SolidShape(), Massed.class);
    }

    /** Which of a line's towers, the first being nothing. */
    public record Number(int at) implements Scalar {
    }
}
