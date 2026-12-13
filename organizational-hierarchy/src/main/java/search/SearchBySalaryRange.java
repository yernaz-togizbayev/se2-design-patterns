package search;

import employee.Employee;

/**
 * Finds employees whose salary lies in a range, both bounds included.
 */
public class SearchBySalaryRange implements SearchStrategy {
    private final double minSalary;
    private final double maxSalary;

    /**
     * @param minSalary The lowest salary that matches.
     * @param maxSalary The highest salary that matches.
     * @throws IllegalArgumentException if a bound is negative or min is greater than max.
     */
    public SearchBySalaryRange(double minSalary, double maxSalary) {
        if (minSalary < 0 || maxSalary < 0) {
            throw new IllegalArgumentException("Salary values cannot be negative");
        }
        if (minSalary > maxSalary) {
            throw new IllegalArgumentException(
                    "Min salary '" + minSalary + "' cannot be greater than max salary '" + maxSalary + "'");
        }
        this.minSalary = minSalary;
        this.maxSalary = maxSalary;
    }

    @Override
    public boolean matches(Employee employee) {
        return employee.getSalary() >= minSalary && employee.getSalary() <= maxSalary;
    }
}
