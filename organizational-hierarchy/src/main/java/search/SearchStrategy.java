package search;

import java.util.function.Predicate;

import employee.Employee;

/**
 * Strategy interface for searching employees.
 *
 * It extends Java's predefined {@link Predicate}, so every strategy can be used
 * directly in streams ({@code filter(strategy)}) and combined with
 * {@code and}, {@code or} and {@code negate}. A lambda is also a valid strategy.
 */
@FunctionalInterface
public interface SearchStrategy extends Predicate<Employee> {
    /**
     * Checks whether an employee matches the search criteria.
     * @param employee The employee to check.
     * @return true if the employee matches.
     */
    boolean matches(Employee employee);

    @Override
    default boolean test(Employee employee) {
        return matches(employee);
    }
}
