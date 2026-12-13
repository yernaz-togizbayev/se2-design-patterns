package search;

import employee.Employee;

/**
 * Finds the employee with a given ID.
 */
public class SearchById implements SearchStrategy {
    private final int id;

    /**
     * @param id The ID to search for.
     */
    public SearchById(int id) {
        this.id = id;
    }

    @Override
    public boolean matches(Employee employee) {
        return employee.getId() == id;
    }
}
