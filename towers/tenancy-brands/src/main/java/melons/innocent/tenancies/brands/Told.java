package melons.innocent.tenancies.brands;

import java.util.Map;

/**
 * One line of an override file as it was read: whether it names a brand or an address, which, and what it tells,
 * each field's name to its value, both stripped.
 *
 * @param brand   whether it names a brand, else an address
 * @param name    the brand's name or the tenancy's address
 * @param fields  what it tells
 * @param number  which line of the file it is, from one
 */
public record Told(boolean brand, String name, Map<String, String> fields, int number) {

    public Told {
        fields = Map.copyOf(fields);
    }
}
