package melons.innocent.bodyshop.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.bodyshop.spec.CabInside;
import melons.innocent.glm.core.Mirrored;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * What is inside a truck's cab, as pieces and how they are joined: two seats, one on each side; and on the left what
 * the driver steers and drives by; and in a sleeper its bed.
 *
 * @param inside its figures
 */
record InsideMade(CabInside inside) {

    List<Piece> pieces() {
        final List<Piece> all = new ArrayList<>(new SeatMade(inside).pieces());
        Stream.concat(new SteeringMade(inside).pieces().stream(), new PedalsMade(inside).pieces().stream())
                .map(this::left).forEach(all::add);
        if (sleeps()) {
            all.addAll(new BunkMade(inside).pieces());
        }
        return all;
    }

    List<Joint> joints() {
        final List<Joint> all = new ArrayList<>(new SeatMade(inside).joints());
        Stream.concat(new SteeringMade(inside).joints().stream(), new PedalsMade(inside).joints().stream())
                .map(this::left).forEach(all::add);
        if (sleeps()) {
            all.addAll(new BunkMade(inside).joints());
        }
        return all;
    }

    private boolean sleeps() {
        return inside.cell().sleeper().isPresent();
    }

    private Piece left(final Piece right) {
        return new Piece(right.name(), right.group(), right.kind(), false, right.of(), new Mirrored(right.form())
                .mesh());
    }

    private Joint left(final Joint right) {
        final Vec3 at = right.at();
        return new Joint(right.carrier(), right.carried(), new Vec3(-at.x(), at.y(), at.z()), right.joining());
    }
}
