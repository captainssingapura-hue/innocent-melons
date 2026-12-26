package melons.innocent.grounds.views;

import java.util.ArrayList;
import java.util.List;

/**
 * Words with commas between them, as a setting or an address is written.
 *
 * @param said the whole of it
 */
public record Commas(String said) {

    /** Each part between two commas, in turn, an empty one too; but for those empty at the end, which are left out. */
    public List<String> parts() {
        final List<String> parts = new ArrayList<>();
        int from = 0;
        for (int comma = said.indexOf(','); comma >= 0; comma = said.indexOf(',', from)) {
            parts.add(said.substring(from, comma));
            from = comma + 1;
        }
        parts.add(said.substring(from));
        while (parts.size() > 1 && parts.getLast().isEmpty()) {
            parts.removeLast();
        }
        return List.copyOf(parts);
    }
}
