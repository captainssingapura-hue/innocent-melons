package melons.innocent.earth.studies;

import java.util.List;

/** Every study there is of the Earth: one more is one more here. */
public record Studies() {

    /** All of them. */
    public List<Study> all() {
        return List.of(new China().study(), new Korea().study(), new Japan().study(),
                new MainlandSoutheastAsia().study(), new SundaIslands().study(), new Philippines().study(),
                new Australia().study(), new NewZealand().study(), new NewGuinea().study(),
                new PacificIslands().study(), new Mongolia().study(), new CentralAsia().study());
    }
}
