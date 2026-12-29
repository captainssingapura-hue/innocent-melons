package melons.innocent.vehicles.mocks;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.vehicles.Sheet;

import java.util.Optional;

/** Trailers, which nothing drives and nobody sits in: none of them made yet, and each its sheet and its mock. */
public enum Drawn {

    /** For an American road tractor. */
    AMERICAN_TRAILER("American semi-trailer", "53 ft of box on two axles far back, for a tractor's fifth wheel.") {
        @Override
        public Sheet sheet() {
            return new Haulers().americanTrailer();
        }
    },
    /** For a European one. */
    EUROPEAN_TRAILER("European semi-trailer", "13.6 m of load behind curtains, on three axles with a wide tyre each.") {
        @Override
        public Sheet sheet() {
            return new Haulers().europeanTrailer();
        }
    },
    /** For whatever has a hook. */
    DECK_TRAILER("Deck trailer", "A flat deck on two axles, a crate on it, drawn by its bar.") {
        @Override
        public Sheet sheet() {
            return new Haulers().deckTrailer();
        }
    };

    private final String title;
    private final String about;

    Drawn(final String title, final String about) {
        this.title = title;
        this.about = about;
    }

    /** What it is called. */
    public String title() {
        return title;
    }

    /** What it is, in a line. */
    public String about() {
        return about;
    }

    public Leaf<?> kind() {
        return new Vehicles.Trailer();
    }

    /** All an engine goes by of it. */
    public abstract Sheet sheet();

    /** What it is seen as. */
    public Mock mock() {
        return new Mock(kind(), sheet(), Optional.empty());
    }
}
