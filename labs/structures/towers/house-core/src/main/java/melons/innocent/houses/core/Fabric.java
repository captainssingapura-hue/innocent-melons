package melons.innocent.houses.core;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Massed;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Seat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a house's frame, or anything attached to it, is made of, in its own frame: boxes, and lengths that lean; and
 * its trim, which is drawn and met by nobody. Its solid shape is itself; its boxes and its faces are read off it.
 */
public record Fabric(List<Panel> boxes, List<Prism> leaning, List<Panel> trim, List<Prism> lining) implements Massed {

    public Fabric {
        boxes = List.copyOf(boxes);
        leaning = List.copyOf(leaning);
        trim = List.copyOf(trim);
        lining = List.copyOf(lining);
    }

    /** With no trim. */
    public Fabric(final List<Panel> boxes, final List<Prism> leaning) {
        this(boxes, leaning, List.of(), List.of());
    }

    @Override
    public List<Umbrella> solids() {
        final List<Umbrella> all = new ArrayList<>();
        boxes.forEach(piece -> all.add(new Plain(piece.box())));
        leaning.forEach(length -> all.add(length.solid()));
        return all;
    }

    /** The same, said in the frame of what it is attached to, where {@code seat} seats it. */
    Fabric seated(final Seat seat) {
        return new Fabric(boxes.stream().map(piece -> new Panel(seat.out(piece.box()), piece.cover())).toList(),
                leaning.stream().map(length -> length.seated(seat)).toList(), trim.stream().map(piece -> new Panel(
                        seat.out(piece.box()), piece.cover())).toList(), lining.stream().map(length -> length
                                .seated(seat)).toList());
    }

    /** The boxes that all of it is inside, one to each piece, its trim's among them. */
    public Boxes round() {
        final List<Umbrella> pieces = new ArrayList<>(solids());
        trim.forEach(piece -> pieces.add(new Plain(piece.box())));
        lining.forEach(length -> pieces.add(length.solid()));
        return new Boxes(pieces.stream().map(Umbrella::bounds).toList());
    }

    /** How all its faces are laid out, its trim's with them, the lengths of one cover in one sheet. */
    public Faces faces() {
        final List<Panel> panels = new ArrayList<>(boxes);
        panels.addAll(trim);
        final Map<Cover, List<Patch>> sheets = new LinkedHashMap<>();
        for (final List<Prism> some : List.of(leaning, lining)) {
            some.forEach(length -> sheets.computeIfAbsent(length.cover(), any -> new ArrayList<>()).addAll(
                    length.patches()));
        }
        return new Faces(panels, sheets.entrySet().stream().map(one -> new Sheet(one.getValue(), one.getKey()))
                .toList());
    }
}
