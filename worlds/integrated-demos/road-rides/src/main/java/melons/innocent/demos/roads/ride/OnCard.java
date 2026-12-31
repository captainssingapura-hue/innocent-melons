package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.render.Overlay;
import java.util.HashMap;
import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.glm.bench.OnShow;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import melons.innocent.vehicles.mocks.Cargo;

/**
 * The vehicles of a drive on the card, each put there when it is first driven and kept there, so that one gone back to
 * is there at once. All on the card's thread.
 */
final class OnCard implements AutoCloseable {

    private final Map<OnItsWheels, RoughSeen> seen = new IdentityHashMap<>();
    private final Map<Cargo, LoadSeen> loads = new EnumMap<>(Cargo.class);
    private final Map<DashboardSheet, DashSeen> dashes = new HashMap<>();
    private final Card card;
    private final Laid laid;

    OnCard(final Card card, final Laid laid) {
        this.card = card;
        this.laid = laid;
    }

    /** {@code car} put there and what it draws, if it is not there yet: never while a picture is drawn. */
    void ready(final Driveable car) {
        put(car);
        car.trailing().ifPresent(behind -> put(behind.it()));
        car.dashboard().ifPresent(sheet -> dashes.computeIfAbsent(sheet, one -> new DashSeen(one, card, laid)));
        if (car.hooks() && loads.isEmpty()) {
            List.of(Cargo.values()).forEach(cargo -> loads.put(cargo, new LoadSeen(cargo, new Loaded(cargo).load()
                    .ring(), card, laid)));
        }
    }

    private void put(final OnItsWheels car) {
        if (!seen.containsKey(car)) {
            seen.put(car, new RoughSeen(car, card, laid));
        }
    }

    /** {@code car} drawn by {@code pass} as {@code camera} sees it, from where {@code view} is. */
    void drawn(final Driveable car, final Pass pass, final Camera camera, final RoughShown it, final View view) {
        final OnShow in = view.within() ? car.within() : car.shown();
        solid(car, pass, camera, it, in);
        seenThrough(car, pass, camera, it, in);
    }

    /** What of it is not seen through, seen in {@code in}, with what hangs from it and what it draws. */
    void solid(final Driveable car, final Pass pass, final Camera camera, final RoughShown it, final OnShow in) {
        it.slung().ifPresent(slung -> Optional.ofNullable(loads.get(slung.cargo())).ifPresent(one -> one.drawn(pass,
                camera, slung)));
        Optional.ofNullable(seen.get(car)).ifPresent(one -> one.drawn(pass, camera, it, in));
        car.trailing().map(Trailing::it).ifPresent(behind -> it.behind().ifPresent(its -> Optional.ofNullable(seen.get(
                behind)).ifPresent(one -> one.drawn(pass, camera, its, behind.shown()))));
    }

    /** What of it is, after all that is not. */
    void seenThrough(final Driveable car, final Pass pass, final Camera camera, final RoughShown it,
                     final OnShow in) {
        Optional.ofNullable(seen.get(car)).ifPresent(one -> one.seenThrough(pass, camera, it, in));
        car.trailing().map(Trailing::it).ifPresent(behind -> it.behind().ifPresent(its -> Optional.ofNullable(seen.get(
                behind)).ifPresent(one -> one.seenThrough(pass, camera, its, behind.shown()))));
    }

    /** The dashboard before whoever drives, over the picture. */
    void dash(final Dash.Shown shown, final Pass pass, final Overlay.Over over) {
        Optional.ofNullable(dashes.get(shown.sheet())).ifPresent(one -> one.drawn(pass, over, shown));
    }

    @Override
    public void close() {
        dashes.values().forEach(DashSeen::close);
        dashes.clear();
        seen.values().forEach(RoughSeen::close);
        seen.clear();
        loads.values().forEach(LoadSeen::close);
        loads.clear();
    }
}
