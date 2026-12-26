package melons.innocent.extended.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a land vehicle runs on, by kind: nothing wrong with the tree, every node with its meaning; 70 kinds; and all
 * that carries weight as a spring does found together.
 */
class VehiclePartsTest {

    private final Taxonomy tree = new VehicleParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), tree.problems());
        assertEquals(186, tree.leaves().size());
        assertEquals(220, tree.nodes().size(), "the root, the groups and their kinds");
    }

    @Test
    void whatIsSaidOfAGroupIsSaidOfEveryKindInIt() {
        assertEquals(List.of(new AxleParts.CoilSpring(), new AxleParts.AirSpring(),
                new AxleParts.AirSpringPiston(), new AxleParts.LeafSpring(),
                new AxleParts.SpringClamps(), new AxleParts.SpringShackle(), new AxleParts.SpringLever(),
                new AxleParts.CoilSeat()), tree.under(new AxleParts.Springs()));
        assertEquals(List.of(new DriveParts.PropellerShaft(), new DriveParts.HalfShaft(),
                new DriveParts.AxleShaft(), new DriveParts.UniversalJoint(), new DriveParts.StubShaft(),
                new DriveParts.HubLock(), new DriveParts.ThroughShaft(), new DriveParts.MidshipShaft(),
                new DriveParts.MidshipBearing(), new DriveParts.BearingCushion(), new DriveParts.BearingHanger()),
                tree.under(new DriveParts.Shafts()));
    }
}
