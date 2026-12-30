package melons.innocent.demos.roads.ride;

import java.util.stream.Stream;
import java.util.Set;
import java.util.Locale;
import java.util.Comparator;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.shade.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.works.BaseWalk;
import melons.innocent.grounds.works.Opened;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * What a walk goes about in driven over instead, in the car the run asks for ({@link CarAsked}), moved by the off-road
 * engine, with no road needed: set down on the nearest spot to where the walk begins that can be driven on from, or
 * just where {@code -Dride.start=} says, across and along in metres and which way it heads in degrees, as
 * {@code 120,-40,90}.
 *
 * @param walk    the walk
 * @param placing what puts it on the card, where that is not as usual
 * @param strips  what there is there for aeroplanes to take off from and land on
 */
public record OpenDrive(BaseWalk walk, Optional<Function<Opened, BiFunction<Card, Laid, Place>>> placing,
                        List<Airstrip> strips) {

    private static final double CM = 100;

    /** Of one put on the card as usual. */
    public OpenDrive(final BaseWalk walk) {
        this(walk, Optional.empty());
    }

    /** With no strips there. */
    public OpenDrive(final BaseWalk walk, final Optional<Function<Opened, BiFunction<Card, Laid, Place>>> placing) {
        this(walk, placing, List.of());
    }

    /** The run, in a window, until it is closed or ends of itself. */
    public void driven() throws IOException {
        outing().run();
    }

    /** It made ready to go. */
    public Outing outing() {
        final Optional<String> said = Optional.ofNullable(System.getProperty("ride.start"));
        return new Outing(new OverBase(walk, placing, new Garage(new CarAsked(), new Strips(strips)), now -> {
                }).walk(from(said.orElse(walk .base().start())), said.isPresent() ? OverBase.Begins.STOOD :
                        OverBase.Begins.NEAR));
    }

    /** With a figure on foot, and those {@code machines} standing by for it to get into, one at least. */
    public Outing afoot(final Set<Machine> machines) {
        final Strips there = new Strips(strips);
        // where aeroplanes have a strip one of them stands on it, and so is the first
        final List<Fleet.Called> cars = Stream.of(Machine.values()).filter(machines::contains).parallel().map(one ->
                called(one, there)).sorted(Comparator.comparing(one -> one.car().lines(new Spot(0, 0, 0)).isEmpty()))
                .toList();
        return new Outing(new OverBase(walk, placing, new Garage(there), now -> {
        }).afoot(from(Optional.ofNullable(System.getProperty("ride.start")).orElse(walk.base().start())), cars));
    }

    private Fleet.Called called(final Machine machine, final Strips there) {
        final Driveable made = new CarAsked().offRoad(machine.asked().orElseThrow());
        final String title = machine.called().substring(machine.called().indexOf(' ') + 1);
        return new Fleet.Called("THE " + (title.indexOf(',') < 0 ? title : title.substring(0,
                title.indexOf(','))).toUpperCase(Locale.ROOT), made instanceof Aircraft craft ?
                        craft.among(there).standing() : made);
    }

    /** Where {@code start} says; what it says after its heading, as how high a walk looks from, is no matter here. */
    Frame from(final String start) {
        final StringTokenizer said = new StringTokenizer(start, ",");
        if (said.countTokens() < 3) {
            throw new IllegalArgumentException("a start is across,along,heading, not " + start);
        }
        final double across = Double.parseDouble(said.nextToken().trim());
        final double along = Double.parseDouble(said.nextToken().trim());
        final double heading = Math.toRadians(Double.parseDouble(said.nextToken().trim()));
        final double up = walk.base().natural().high(across * CM, along * CM);
        return new Frame(new Spot(across * CM, up, along * CM), new Turn(new Spot(0, 1, 0), heading));
    }
}
