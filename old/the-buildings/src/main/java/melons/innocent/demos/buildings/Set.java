package melons.innocent.demos.buildings;

import com.example.fxsuite.avatar.build.Church;
import com.example.fxsuite.avatar.build.EarthHouse;
import com.example.fxsuite.avatar.build.Pavilion;
import com.example.fxsuite.avatar.build.Temple;
import com.example.fxsuite.avatar.build.WallTower;
import com.example.fxsuite.building.Spec;
import com.example.fxsuite.existence.Buildings;
import com.example.fxsuite.historian.Civilization;
import com.example.fxsuite.historian.CommonEras;
import com.example.fxsuite.taxonomy.Leaf;

/**
 * What can be set of each older building: its own sizes, where it has them, and its own checks of them. The bench reads
 * and makes them field by field, so they are there for anyone.
 */
public final class Set {

    private Set() {
    }

    /** Nothing: it is as it was made. */
    public record AsMade<T extends Leaf<?>>() implements Spec<T, Civilization, CommonEras.Contemporary> {
    }

    /** A church's sizes, in centimetres. */
    public record OfChurch(Church.Size size) implements Spec<Buildings.Church, Civilization, CommonEras.Contemporary> {
    }

    /** A temple hall's. */
    public record OfTemple(Temple.Size size) implements Spec<Buildings.Temple, Civilization, CommonEras.Contemporary> {
    }

    /** A pavilion's shape, sizes and materials. */
    public record OfPavilion(Pavilion.Spec pavilion)
            implements Spec<Buildings.Pavilion, Civilization, CommonEras.Contemporary> {
    }

    /** An earth house's sizes. */
    public record OfEarthHouse(EarthHouse.Size size)
            implements Spec<Buildings.House, Civilization, CommonEras.Contemporary> {
    }

    /** The sizes of a tower borne by its walls. */
    public record OfWallTower(WallTower.Size size)
            implements Spec<Buildings.HotelTower, Civilization, CommonEras.Contemporary> {
    }

    /**
     * An office tower's figures, in centimetres: its floors, two of their corners cut and one notched; its lobby and
     * the storeys over it; its lifts, in zones of so many cars, the fastest going so far in a second.
     */
    public record OfOffices(double wide, double deep, double cut, double notch, double lobby, int floors, double storey,
                     int zones, int cars, double fastest)
            implements Spec<Buildings.OfficeTower, Civilization, CommonEras.Contemporary> {

        public OfOffices {
            if (floors < 1 || floors > 120 || zones < 1 || zones > floors || cars < 1) {
                throw new IllegalArgumentException("from 1 to 120 floors, in zones of a floor at least,"
                        + " each with a car");
            }
        }
    }
}
