package melons.innocent.demos.roads.ride;

import melons.innocent.parts.panels.DashboardSheet;
import melons.innocent.vehicles.mocks.PanelMade;

import java.util.stream.Stream;

/**
 * What dashboard an aircraft is fitted with.
 *
 * @param wings whether it flies on its wings, or stands in the air
 * @param ramp  whether something of it is let down behind
 * @param hook  whether something can hang under it
 * @param jets  how many jets push it, if it is set to come in and to go off by levers; nought, if none do
 */
record Fitted(boolean wings, boolean ramp, boolean hook, int jets) {

    DashboardSheet sheet() {
        if (jets > 0) {
            return row(Stream.of(PanelMade.FLIGHT, jets > 2 ? PanelMade.FOUR_JETS :
                    PanelMade.JETS)).over(row(Stream.of(PanelMade.AUTOPILOT, PanelMade .SETTING)));
        }
        if (wings) {
            return row(Stream.concat(Stream.of(PanelMade.AUTOPILOT, PanelMade.FLIGHT, PanelMade.ENGINES), Stream.of(
                    PanelMade.RAMP).filter(one -> ramp)));
        }
        return row(Stream.concat(Stream.of(PanelMade.FLIGHT, PanelMade.ENGINES), Stream.of(PanelMade.HOOK).filter(
                one -> hook))).over(row(Stream.of(PanelMade.BY_ITSELF, PanelMade.HELP)));
    }

    private DashboardSheet row(final Stream<PanelMade> panels) {
        final DashboardSheet.Row row = new DashboardSheet.Row();
        panels.forEach(one -> row.with(one.sheet()));
        return row.made();
    }
}
