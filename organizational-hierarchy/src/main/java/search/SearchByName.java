package search;

import java.util.Locale;

import employee.Employee;

/**
 * Finds employees whose name contains a string, ignoring case.
 */
public class SearchByName implements SearchStrategy {
    private final String part;

    /**
     * @param part The text the name has to contain.
     * @throws IllegalArgumentException if the text is null or blank.
     */
    public SearchByName(String part) {
        if (part == null || part.isBlank()) {
            throw new IllegalArgumentException("Search text for name cannot be null or empty");
        }
        this.part = part.toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean matches(Employee employee) {
        return employee.getName().toLowerCase(Locale.ROOT).contains(part);
    }
}
