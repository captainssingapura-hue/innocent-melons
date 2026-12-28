package melons.innocent.frame.truck.spec;

import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.spec.Thicknesses;

/** The steel a truck's frame is made of: how thick each kind of part is, in centimetres. All chosen, as any frame's. */
record TruckSteel() {

    private static final double OTHERWISE = 0.8;

    /** Each kind's. */
    Thicknesses thick() {
        return new Thicknesses(OTHERWISE)
                .with(new FrameParts.ChannelRail(), 1.1)
                .with(new FrameParts.FrontHorn(), 1.2)
                .with(new FrameParts.SpringHanger(), 1.2)
                .with(new FrameParts.DamperBracket(), 1.2)
                .with(new FrameParts.SpringSeat(), 1.2)
                .with(new FrameParts.PanhardBracket(), 1.2)
                .with(new FrameParts.ExhaustFluidTankBracket(), 0.5)
                .with(new FrameParts.BatteryBearer(), 0.4)
                .with(new FrameParts.BatteryTray(), 0.5)
                .with(new FrameParts.CabMount(), 1)
                .with(new FrameParts.CouplingAngle(), 0.97)
                .with(new FrameParts.CouplingPlate(), 0.95);
    }
}
