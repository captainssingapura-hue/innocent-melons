package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Side;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSet;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * A test rack, made of its parts as it is set for a vehicle: the floor at nought, the vehicle's middle and its front
 * axle at nought across and along. The vehicle's own ground is {@link RackFigures#ground} over the floor.
 *
 * @param set how it is set
 */
public record Rack(RackSet set) {

    /** One post or stand: its saddle, what stands on that, which of its parts move, and how far on each side. */
    private record Standing(Bolted saddle, Function<Part, List<Connection>> stood, List<String> moving,
                            List<Spinning> spinning, double left, double right) {
    }

    public Rack {
        final List<String> wrong = set.problems();
        if (!wrong.isEmpty()) {
            throw new IllegalArgumentException(set.stance().name() + " on the rack: " + String.join("; ", wrong));
        }
    }

    /** Its parts and how they are joined, every ram half way and every stand holding. */
    public Platform platform() {
        final List<Standing> all = standing();
        final Map<String, Vec3> points = new LinkedHashMap<>();
        all.forEach(s -> points.putAll(s.saddle().points()));
        final Part bed = new BedPart(set.rack().bed(), set.stance().middle()).part(points);
        final List<Connection> joined = new ArrayList<>();
        for (final Standing one : all) {
            final List<Connection> footing = one.saddle().joined(bed);
            joined.addAll(footing);
            joined.addAll(one.stood().apply(footing.getFirst().carried()));
        }
        return new Platform("The test rack", bed, joined);
    }

    /** It put together, its posts as high as they are set and its stands holding or let down. */
    public Assembled assembled() {
        return moved(new Assembly(platform()).assembled());
    }

    /** Where its rams, its pans and its jaws are, against it with every post level and every stand holding. */
    public Posture posture() {
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        for (final Standing one : standing()) {
            for (final String name : one.moving()) {
                all.put("left " + name, up(one.left()));
                all.put("right " + name, up(one.right()));
            }
        }
        return new Posture(all);
    }

    /** What turns under its wheels, as {@link #posture} has it before any of it is moved. */
    public List<Spinning> spinning() {
        return standing().stream().flatMap(s -> s.spinning().stream()).toList();
    }

    private Posture.Placed up(final double by) {
        return new Posture.Placed(new Moved(p -> p.plus(new Vec3(0, by, 0))));
    }

    /** {@code vehicle}, put together with its own ground at nought, where it stands with every ram half way. */
    public Assembled carrying(final Assembled vehicle) {
        final Vec3 up = new Vec3(0, set.rack().ground(), 0);
        final Assembled own = assembled();
        final Map<PartAt, Vec3> placed = new HashMap<>(own.placed());
        vehicle.placed().forEach((part, at) -> placed.put(part, at.plus(up)));
        final List<Assembled.Gap> gaps = new ArrayList<>(own.gaps());
        gaps.addAll(vehicle.gaps());
        return new Assembled(placed, gaps, vehicle.unreached());
    }

    /** {@code made}, its rams and what is on them as high as they are set, its jaws let down unless they hold. */
    private Assembled moved(final Assembled made) {
        final Map<String, Standing> moving = new HashMap<>();
        standing().forEach(s -> s.moving().forEach(name -> moving.put(name, s)));
        final Map<PartAt, Vec3> placed = new HashMap<>();
        made.placed().forEach((part, at) -> {
            final Standing one = moving.get(part.part().name());
            final double up = one == null ? 0 : part.side() == Side.LEFT ? one.left() : one.right();
            placed.put(part, at.plus(new Vec3(0, up, 0)));
        });
        return new Assembled(placed, made.gaps(), made.unreached());
    }

    /** Its posts, from the front, and then its stands. */
    private List<Standing> standing() {
        final RackFigures rack = set.rack();
        final List<Standing> all = new ArrayList<>();
        for (int k = 0; k < set.stance().feet().size(); k++) {
            final Foot foot = set.stance().feet().get(k);
            final Bolted saddle = new Bolted(foot.name() + " post", rack.bed(), rack.post().saddle(), foot.out(),
                    foot.along());
            final PostParts post = new PostParts(saddle.name(), rack.post(), saddle.top());
            all.add(new Standing(saddle, post::joined, post.moving(),
                    post.belt().map(b -> b.spinning(foot.name())).orElse(List.of()), set.heights().left().get(k),
                    set.heights().right().get(k)));
        }
        for (final Hold hold : set.stance().holds()) {
            final Bolted saddle = new Bolted(hold.name() + " stand", rack.bed(), rack.stand().saddle(), hold.out(),
                    hold.along());
            final StandParts stand = new StandParts(saddle.name(), rack.stand(), hold, saddle.top(), rack.ground());
            final double down = set.held() ? 0 : -rack.stand().down(hold.up());
            all.add(new Standing(saddle, stand::joined, stand.moving(), List.of(), down, down));
        }
        return all;
    }
}
