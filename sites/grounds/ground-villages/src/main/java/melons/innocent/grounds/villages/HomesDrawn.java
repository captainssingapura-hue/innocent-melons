package melons.innocent.grounds.villages;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Copies;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.render.Whole;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Panel;
import melons.innocent.grounds.works.Within;
import melons.innocent.towers.walk.Meshing;
import melons.innocent.towers.walk.StoodAt;

import java.util.ArrayList;
import java.util.List;

/**
 * A village's houses on the card, all of them but their tiles: each kind of house once, its frame, what closes it in
 * and its plinth one mesh, and every house of the kind a copy of it where it stands.
 */
final class HomesDrawn extends Within {

    private record Drawn(int kind, Whole whole, Copies copies) {
    }

    private final HouseKinds kinds;
    private final List<Drawn> all = new ArrayList<>();
    private Looks looks;

    HomesDrawn(final Card card, final Laid laid, final Place around, final HouseKinds kinds, final List<Home> homes) {
        super(around);
        this.kinds = kinds;
        try {
            looks = new Looks(card, laid);
            final Meshing meshing = new Meshing(looks, new Surfaced());
            kinds.stand().fits(meshing.needs());
            for (int kind = 0; kind < kinds.count(); kind++) {
                final int one = kind;
                final List<Home> its = homes.stream().filter(home -> home.kind() == one).toList();
                if (!its.isEmpty()) {
                    final List<Whole.Piece> pieces = new ArrayList<>(meshing.pieces(kinds.stand().faces(kinds.stood(
                            kind))));
                    pieces.addAll(meshing.pieces(new Faces(kinds.plinth(kind).blocks().stream().map(block -> new Panel(
                            block, kinds.plinth(one).cover())).toList(), List.of())));
                    all.add(new Drawn(kind, new Whole(card, laid, pieces), card.copies(laid, its.size()).filled(its
                            .stream().map(home -> laid.copied(new StoodAt(home.stands()).matrix())).toList())));
                }
            }
        } catch (final RuntimeException refused) {
            // what is round it is whoever's that handed it over
            gone();
            throw refused;
        }
    }

    /** How many triangles they are drawn in, each house counted, and in how many draws. */
    long triangles() {
        return all.stream().mapToLong(one -> (long) one.whole().triangles() * one.copies().count()).sum();
    }

    @Override
    public String said() {
        final StringBuilder lines = new StringBuilder(String.format("%d houses in %d triangles and %d draws:", all
                .stream().mapToInt(one -> one.copies().count()).sum(), triangles(), all.stream().mapToInt(one -> one
                        .whole().draws()).sum()));
        all.forEach(one -> lines.append(String.format(" %d %s;", one.copies().count(), kinds.said(one.kind()))));
        return lines + "\n" + super.said();
    }

    @Override
    public void drawn(final Pass pass, final Camera camera) {
        super.drawn(pass, camera);
        all.forEach(one -> one.whole().drawn(pass, camera, one.copies()));
    }

    @Override
    public void seenThrough(final Pass pass, final Camera camera) {
        super.seenThrough(pass, camera);
        all.forEach(one -> one.whole().seenThrough(pass, camera, one.copies()));
    }

    private void gone() {
        all.forEach(one -> {
            one.whole().close();
            one.copies().close();
        });
        all.clear();
        if (looks != null) {
            looks.close();
            looks = null;
        }
    }

    @Override
    public void close() {
        gone();
        super.close();
    }
}
