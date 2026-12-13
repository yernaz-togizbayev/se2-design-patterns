package search;

import java.util.Locale;

import employee.Employee;

/**
 * Finds employees whose position contains a string, ignoring case.
 */
public class SearchByPosition implements SearchStrategy {
    private final String part;

    /**
     * @param part The text the position has to contain.
     * @throws IllegalArgumentException if the text is null or blank.
     */
    public SearchByPosition(String part) {
        if (part == null || part.isBlank()) {
            throw new IllegalArgumentException("Search text for position cannot be null or empty");
        }
        this.part = part.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(Employee employee) {
        return employee.getPosition().toLowerCase(Locale.ROOT).contains(part);
    }
}
